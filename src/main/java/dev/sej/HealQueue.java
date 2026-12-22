package dev.sej;

import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

/**
 * Food heals slowly instead of all at once. Eating adds the food's healing (FoodHealConfig) to a
 * queue, which is paid out a little at a time. The queue never holds more than the player is
 * missing, and food can't be eaten once health plus the queue reaches full.
 * Taking damage empties the queue, so food only heals you while you're left alone.
 * The queue lives on the player (HealQueuePlayerMixin) and is saved with them. Dying empties it.
 * The client is told the health the queue heals up to, not how much is left: that number stays the
 * same while the queue pays out, so the client never sees the queue shrink before its health rises
 * (which made the faint hearts flicker). Call {@link #register()} from onInitialize.
 */
public final class HealQueue {
	/** Ticks between heals (20 = 1 second). */
	public static final int TICKS_PER_STEP = 10;
	/** Health per heal (2 = 1 heart). With the values above: 1 heart a second. */
	public static final float HEALTH_PER_STEP = 1.0F;

	public static final Identifier SYNC = new Identifier("sej", "heal_queue");

	/**
	 * The last value sent to each player; anyone missing gets sent the current value next tick.
	 * Entries are removed by hand (respawn, dimension change, leaving) rather than relying on
	 * new player objects being new keys.
	 */
	private static final Map<ServerPlayerEntity, Float> SENT = new HashMap<>();

	/**
	 * Added to PlayerEntity by HealQueuePlayerMixin. On the server this holds the healing still to
	 * come; on the client it holds the health the queue heals up to (0 when there's no queue).
	 */
	public interface Holder {
		float sej$getPendingHeal();
		void sej$setPendingHeal(float amount);
	}

	private HealQueue() {}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
				tick(player);
			}
		});
		// The client makes a new player object on respawn and changing dimension, so send the value again.
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
			SENT.remove(oldPlayer);
			SENT.remove(newPlayer);
		});
		ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> SENT.remove(player));
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> SENT.remove(handler.getPlayer()));

		// Getting hurt cancels whatever food healing is still to come. This fires once a hit has
		// got past the "can't be hurt" checks (creative mode, fire resistance against fire...).
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
			if (amount > 0 && entity instanceof ServerPlayerEntity player) {
				((Holder) player).sej$setPendingHeal(0);
			}
			return true; // never stops the damage itself
		});
	}

	/** Health still waiting to be healed. Works on both client and server. */
	public static float pendingOf(PlayerEntity player) {
		float stored = ((Holder) player).sej$getPendingHeal();
		if (player.getWorld().isClient) return Math.max(0, stored - player.getHealth());
		return stored;
	}

	/** False once health plus the queue reaches full. Checked on both client and server. */
	public static boolean canEat(PlayerEntity player) {
		return player.getHealth() + pendingOf(player) < player.getMaxHealth();
	}

	/** Queues a food's healing, cut down to what the player is still missing. */
	public static void add(ServerPlayerEntity player, float amount) {
		float room = player.getMaxHealth() - player.getHealth();
		((Holder) player).sej$setPendingHeal(Math.min(pendingOf(player) + amount, room));
	}

	private static void tick(ServerPlayerEntity player) {
		float pending = pendingOf(player);

		if (pending > 0) {
			if (player.isDead()) {
				pending = 0;
			} else {
				// Healed some other way meanwhile (a potion, say): drop what would now overfill.
				pending = Math.min(pending, player.getMaxHealth() - player.getHealth());

				if (pending > 0 && player.server.getTicks() % TICKS_PER_STEP == 0) {
					float step = Math.min(HEALTH_PER_STEP, pending);
					player.heal(step);
					pending -= step;
				}
				// Leftover crumbs from float maths count as nothing.
				if (pending < 0.01F) pending = 0;
			}
			((Holder) player).sej$setPendingHeal(pending);
		}

		syncIfChanged(player, pending);
	}

	private static void syncIfChanged(ServerPlayerEntity player, float pending) {
		float health = player.getHealth();
		float target = pending > 0 ? health + pending : 0;

		Float last = SENT.get(player);
		// The queue has just finished: keep the old target while it still matches health. Sending 0
		// now would reach the client a tick before its health catches up, and the last half heart blinks.
		if (target == 0 && last != null && Math.abs(last - health) < 0.01F) target = last;
		if (last != null && Math.abs(last - target) < 0.01F) return;

		SENT.put(player, target);
		PacketByteBuf buf = PacketByteBufs.create();
		buf.writeFloat(target);
		ServerPlayNetworking.send(player, SYNC, buf);
	}
}
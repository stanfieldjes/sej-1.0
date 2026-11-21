package dev.sej;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/**
 * Receives the health the player's food queue heals up to (see HealQueue).
 * Call {@link #register()} from onInitializeClient.
 */
public final class HealQueueClient {
	private HealQueueClient() {}

	public static void register() {
		ClientPlayNetworking.registerGlobalReceiver(HealQueue.SYNC, (client, handler, buf, responseSender) -> {
			float target = buf.readFloat();
			client.execute(() -> {
				if (client.player != null) {
					((HealQueue.Holder) client.player).sej$setPendingHeal(target);
				}
			});
		});
	}
}
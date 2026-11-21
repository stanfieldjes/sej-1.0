package dev.sej.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.sej.FoodHealConfig;
import dev.sej.HealQueue;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Faint hearts in the empty part of the health bar, up to where your health will end up: healing
 * still queued from food you've eaten (see HealQueue), plus what the food in your hand would add
 * if you can eat it. Never past full health.
 */
@Mixin(InGameHud.class)
public abstract class FaintHeartsMixin {
	@Unique private static final Identifier ICONS = new Identifier("textures/gui/icons.png");
	/** Where the full red heart sits in icons.png. */
	@Unique private static final int HEART_U = 52;
	@Unique private static final int HARDCORE_V = 45;
	/** Vanilla's half heart is the left 5 pixels of the 9-pixel heart. */
	@Unique private static final int LEFT_WIDTH = 5;

	@Unique private static final float FAINT_ALPHA = 0.4F;

	@Shadow private int ticks;

	@Inject(method = "renderHealthBar", at = @At("TAIL"))
	private void sej$renderFaintHearts(DrawContext context, PlayerEntity player, int x, int y, int lines,
									   int regeneratingHeartIndex, float maxHealth, int lastHealth, int health,
									   int absorption, boolean blinking, CallbackInfo ci) {
		// In health points (2 per heart), counted from the left of the bar. Health plus the queue is
		// the queue's target, which stays put while the queue pays out, so this end doesn't jitter.
		float target = player.getHealth() + HealQueue.pendingOf(player);

		Float food = FoodHealConfig.healthOf(player.getMainHandStack().getItem());
		if (food != null && HealQueue.canEat(player)) target += food;

		int full = MathHelper.ceil(maxHealth);
		int end = Math.min(full, Math.round(target));
		if (end <= health) return;

		int hearts = MathHelper.ceil(maxHealth / 2.0);
		int absorptionHearts = MathHelper.ceil(absorption / 2.0);
		int v = player.getWorld().getLevelProperties().isHardcore() ? HARDCORE_V : 0;

		// Hearts shake at low health. To shake ours the same way, replay vanilla's loop with the
		// same random numbers: InGameHud seeds its random with this just before the health bar.
		Random random = Random.create(this.ticks * 312871L);

		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, FAINT_ALPHA);
		for (int i = hearts + absorptionHearts - 1; i >= 0; i--) {
			int heartX = x + (i % 10) * 8;
			int heartY = y - (i / 10) * lines;
			if (lastHealth + absorption <= 4) heartY += random.nextInt(2);
			if (i < hearts && i == regeneratingHeartIndex) heartY -= 2;
			if (i >= hearts) continue; // absorption hearts are never empty

			// Each heart is two health points: its left half, then its right half.
			int leftPoint = 2 * i + 1;
			int rightPoint = 2 * i + 2;
			if (leftPoint > health && leftPoint <= end) {
				context.drawTexture(ICONS, heartX, heartY, HEART_U, v, LEFT_WIDTH, 9);
			}
			if (rightPoint > health && rightPoint <= end) {
				context.drawTexture(ICONS, heartX + LEFT_WIDTH, heartY, HEART_U + LEFT_WIDTH, v, 9 - LEFT_WIDTH, 9);
			}
		}
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
	}
}
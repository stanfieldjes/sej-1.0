package dev.sej.mixin;

import dev.sej.Brewing;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffects;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Healing and harming always do a fixed amount (Brewing.HEALING_AMOUNT / HARMING_AMOUNT):
 * - anyone a splash reaches gets the full amount, however far from the middle they are
 *   (vanilla scales it down with distance);
 * - undead mobs aren't swapped round (vanilla heals them with harming and hurts them with healing);
 * - there are no stronger levels, so the amplifier is ignored.
 * applyInstantEffect is what splashes use; applyUpdateEffect covers the effect given any other way
 * (/effect, say), so it behaves the same everywhere.
 */
@Mixin(StatusEffect.class)
public abstract class InstantEffectsMixin {

	@Inject(method = "applyInstantEffect", at = @At("HEAD"), cancellable = true)
	private void sej$fixedSplash(@Nullable Entity source, @Nullable Entity attacker, LivingEntity target,
								 int amplifier, double proximity, CallbackInfo ci) {
		if (this.sej$apply(target, source, attacker)) ci.cancel();
	}

	@Inject(method = "applyUpdateEffect", at = @At("HEAD"), cancellable = true)
	private void sej$fixedOther(LivingEntity entity, int amplifier, CallbackInfo ci) {
		if (this.sej$apply(entity, null, null)) ci.cancel();
	}

	/** Returns false for every other effect, which then runs as normal. */
	@Unique
	private boolean sej$apply(LivingEntity target, @Nullable Entity source, @Nullable Entity attacker) {
		StatusEffect self = (StatusEffect) (Object) this;

		if (self == StatusEffects.INSTANT_HEALTH) {
			target.heal(Brewing.HEALING_AMOUNT);
			return true;
		}
		if (self == StatusEffects.INSTANT_DAMAGE) {
			// Same damage types as vanilla, so a kill still counts for whoever threw it.
			DamageSource damage = source == null
					? target.getDamageSources().magic()
					: target.getDamageSources().indirectMagic(source, attacker);
			target.damage(damage, Brewing.HARMING_AMOUNT);
			return true;
		}
		return false;
	}
}
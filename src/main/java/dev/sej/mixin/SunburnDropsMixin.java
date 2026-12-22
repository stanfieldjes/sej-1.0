package dev.sej.mixin;

import dev.sej.SunburnDrops;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class SunburnDropsMixin {

	@Shadow
	protected abstract void dropXp();

	@Inject(method = "drop", at = @At("HEAD"), cancellable = true)
	private void sej$noSunburnDrops(DamageSource source, CallbackInfo ci) {
		if (SunburnDrops.diedToSun((LivingEntity) (Object) this, source)) {
			this.dropXp();
			ci.cancel();
		}
	}
}

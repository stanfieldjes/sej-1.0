package dev.sej.mixin;

import dev.sej.SunburnDrops;
import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobEntity.class)
public abstract class MobSunlightMixin {

	@Inject(method = "isAffectedByDaylight", at = @At("RETURN"))
	private void sej$noteSunlight(CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ()) {
			SunburnDrops.markSunlit((MobEntity) (Object) this);
		}
	}
}

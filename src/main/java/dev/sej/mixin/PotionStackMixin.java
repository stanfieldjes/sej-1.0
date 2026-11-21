package dev.sej.mixin;

import dev.sej.Brewing;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Potion bottles and empty glass bottles stack up to Brewing.BOTTLE_STACK. Only identical potion
 * bottles stack together, so healing, harming and water bottles each keep their own stacks.
 */
@Mixin(Item.class)
public abstract class PotionStackMixin {

	@Inject(method = "getMaxCount", at = @At("HEAD"), cancellable = true)
	private void sej$bottleStacks(CallbackInfoReturnable<Integer> cir) {
		Object self = this;
		if (self == Items.POTION || self == Items.GLASS_BOTTLE) {
			cir.setReturnValue(Brewing.BOTTLE_STACK);
		}
	}
}
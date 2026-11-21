package dev.sej.mixin;

import dev.sej.ThrowableBottles;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.PotionItem;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Potion bottles are thrown instead of drunk (see ThrowableBottles), and water bottles no longer
 * turn dirt into mud. (Potions already have no enchantment glint in 1.20.1.)
 * Splash and lingering potions have their own throwing code, so "use" here only changes the
 * ordinary bottle. The mud change applies to all of them.
 */
@Mixin(PotionItem.class)
public abstract class PotionItemMixin {

	@Inject(method = "use", at = @At("HEAD"), cancellable = true)
	private void sej$throwInstead(World world, PlayerEntity user, Hand hand,
								  CallbackInfoReturnable<TypedActionResult<ItemStack>> cir) {
		cir.setReturnValue(ThrowableBottles.throwFromHand(world, user, hand));
	}

	/** Passing here lets the click carry on to "use", so clicking a block throws the bottle too. */
	@Inject(method = "useOnBlock", at = @At("HEAD"), cancellable = true)
	private void sej$noMud(ItemUsageContext context, CallbackInfoReturnable<ActionResult> cir) {
		cir.setReturnValue(ActionResult.PASS);
	}
}
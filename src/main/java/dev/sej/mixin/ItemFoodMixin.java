package dev.sej.mixin;

import dev.sej.FoodHealConfig;
import dev.sej.HealQueue;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public abstract class ItemFoodMixin {

    /** Can't eat once health plus the healing already queued reaches full. */
    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void sej$preventOvereating(World world, PlayerEntity user, Hand hand,
                                       CallbackInfoReturnable<TypedActionResult<ItemStack>> cir) {
        ItemStack stack = user.getStackInHand(hand);

        if (FoodHealConfig.isFood(stack.getItem()) && !HealQueue.canEat(user)) {
            cir.setReturnValue(TypedActionResult.fail(stack));
        }
    }
}
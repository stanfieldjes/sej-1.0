package dev.sej.mixin;

import dev.sej.FoodHealConfig;
import dev.sej.HealQueue;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityEatMixin {

    /** Food's healing joins the player's heal queue, which pays it out over time (see HealQueue). */
    @Inject(method = "eatFood", at = @At("HEAD"))
    private void sej$queueFoodHealing(World world, ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        if (world.isClient) return;
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof ServerPlayerEntity player)) return;

        Float health = FoodHealConfig.healthOf(stack.getItem());
        if (health != null) {
            HealQueue.add(player, health);
        }
    }
}
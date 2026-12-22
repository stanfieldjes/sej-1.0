package dev.sej.mixin;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsage;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemUsage.class)
public abstract class BottleExchangeMixin {

    @Inject(method = "exchangeStack(Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/item/ItemStack;Z)Lnet/minecraft/item/ItemStack;",
            at = @At("HEAD"), cancellable = true)
    private static void sej$stackBottles(ItemStack inputStack, PlayerEntity player, ItemStack outputStack,
                                         boolean creativeOverride, CallbackInfoReturnable<ItemStack> cir) {
        if (!outputStack.isOf(Items.POTION)) return;

        PlayerInventory inventory = player.getInventory();
        if (!(creativeOverride && player.getAbilities().creativeMode)) {
            inputStack.decrement(1);
        }

        // Last glass bottle, and nowhere to stack the new one: it takes the bottle's place in your hand.
        if (inputStack.isEmpty() && inventory.getOccupiedSlotWithRoomForStack(outputStack) == -1) {
            cir.setReturnValue(outputStack);
            return;
        }

        if (!inventory.insertStack(outputStack)) {
            player.dropItem(outputStack, false);
        }
        cir.setReturnValue(inputStack);
    }
}
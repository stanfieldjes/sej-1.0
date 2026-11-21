package dev.sej.mixin;

import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionUtil;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Potion tooltips show just the name ("Potion of Healing"), without the effect lines underneath
 * ("Instant Health", "No Effects" on water bottles, and so on). This is where potion items add them.
 */
@Mixin(PotionUtil.class)
public abstract class PotionTooltipMixin {

    @Inject(method = "buildTooltip(Lnet/minecraft/item/ItemStack;Ljava/util/List;F)V",
            at = @At("HEAD"), cancellable = true)
    private static void sej$noEffectLines(ItemStack stack, List<Text> list, float durationMultiplier, CallbackInfo ci) {
        ci.cancel();
    }
}
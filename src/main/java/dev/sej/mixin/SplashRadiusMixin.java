package dev.sej.mixin;

import dev.sej.Brewing;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.thrown.PotionEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PotionEntity.class)
public abstract class SplashRadiusMixin {

    @Redirect(method = {"applySplashPotion", "applyWater"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/Box;expand(DDD)Lnet/minecraft/util/math/Box;"))
    private Box sej$smallerArea(Box box, double x, double y, double z) {
        double radius = Brewing.SPLASH_RADIUS;
        return box.expand(radius, Math.min(y, radius), radius);
    }

    @Redirect(method = {"applySplashPotion", "applyWater"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/projectile/thrown/PotionEntity;squaredDistanceTo(Lnet/minecraft/entity/Entity;)D"))
    private double sej$distanceToBody(PotionEntity potion, Entity target) {
        Box body = target.getBoundingBox();
        double dx = MathHelper.clamp(potion.getX(), body.minX, body.maxX) - potion.getX();
        double dy = MathHelper.clamp(potion.getY(), body.minY, body.maxY) - potion.getY();
        double dz = MathHelper.clamp(potion.getZ(), body.minZ, body.maxZ) - potion.getZ();
        return dx * dx + dy * dy + dz * dz;
    }

    @ModifyConstant(method = {"applySplashPotion", "applyWater"}, constant = @Constant(doubleValue = 16.0))
    private double sej$smallerReach(double vanillaReachSquared) {
        return Brewing.SPLASH_RADIUS * Brewing.SPLASH_RADIUS;
    }
}
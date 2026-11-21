package dev.sej.mixin;

import dev.sej.Brewing;
import net.minecraft.block.BlockState;
import net.minecraft.block.LeveledCauldronBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Dropped items inside a water cauldron get a chance to brew (see Brewing). */
@Mixin(LeveledCauldronBlock.class)
public abstract class CauldronBrewingMixin {

	@Inject(method = "onEntityCollision", at = @At("HEAD"))
	private void sej$brew(BlockState state, World world, BlockPos pos, Entity entity, CallbackInfo ci) {
		if (world instanceof ServerWorld serverWorld && entity instanceof ItemEntity) {
			Brewing.tryBrew(state, serverWorld, pos);
		}
	}
}

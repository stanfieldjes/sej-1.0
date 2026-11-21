package dev.sej.mixin;

import dev.sej.Brewing;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeveledCauldronBlock;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Heated water and potion cauldrons bubble, so you can see they're ready to brew. Client-side only. */
@Mixin(Block.class)
public abstract class CauldronBubblesMixin {

	@Inject(method = "randomDisplayTick", at = @At("HEAD"))
	private void sej$bubble(BlockState state, World world, BlockPos pos, Random random, CallbackInfo ci) {
		if (!(state.getBlock() instanceof LeveledCauldronBlock) || state.isOf(Blocks.POWDER_SNOW_CAULDRON)) return;
		if (!Brewing.isHeated(world, pos)) return;

		// Liquid surface: same height vanilla gives the cauldron's contents.
		double y = pos.getY() + (6.0 + 3.0 * state.get(LeveledCauldronBlock.LEVEL)) / 16.0;
		for (int i = 0; i < 2; i++) {
			world.addParticle(ParticleTypes.BUBBLE_POP,
					pos.getX() + 0.2 + random.nextDouble() * 0.6, y, pos.getZ() + 0.2 + random.nextDouble() * 0.6,
					0.0, 0.02, 0.0);
		}
	}
}

package dev.sej;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.AbstractFurnaceBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeveledCauldronBlock;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.potion.Potion;
import net.minecraft.potion.Potions;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.List;

/**
 * Cauldron brewing.
 *
 * Put a water cauldron over heat (lava, fire, or a lit furnace directly below) and throw in both
 * ingredients of a recipe. One of each is used up and the water turns into that potion, at the same
 * level. Glass bottles then take it out (PotionCauldronBlock): a full cauldron makes 3 bottles.
 *
 * The bottles are ordinary potion bottles, coloured like the mushroom that made them, stacking to 3
 * (so do empty glass bottles), with just their name as the tooltip (PotionTooltipMixin). Every potion
 * bottle (water too) is thrown rather than drunk (ThrowableBottles). Healing and harming do a fixed
 * amount to anyone in range, undead or not (InstantEffectsMixin).
 *
 * The cauldron liquid has its own models and texture (assets/sej/...): a plain light liquid that the
 * potion colour tints, so resource packs that change water don't hide the colour.
 *
 * Call {@link #register()} from onInitialize.
 */
public final class Brewing {
	/** Potion colours, used for the cauldron liquid, the bottle and the splash. Red and brown mushroom. */
	public static final int HEALING_COLOR = 0xC62F2B;
	public static final int HARMING_COLOR = 0x8B6543;

	/** How far a splash reaches from where the bottle lands, in blocks (SplashRadiusMixin). Vanilla: 4. */
	public static final double SPLASH_RADIUS = 2.0;

	/**
	 * Health healed or taken by anyone a splash reaches (2 = 1 heart), whatever the distance and
	 * undead or not (InstantEffectsMixin).
	 */
	public static final float HEALING_AMOUNT = 6.0F;
	public static final float HARMING_AMOUNT = 6.0F;

	/** How many potion bottles, or empty glass bottles, fit in one slot (PotionStackMixin). */
	public static final int BOTTLE_STACK = 3;

	public static final PotionCauldronBlock HEALING_CAULDRON = cauldron("healing_cauldron", Potions.HEALING, HEALING_COLOR);
	public static final PotionCauldronBlock HARMING_CAULDRON = cauldron("harming_cauldron", Potions.HARMING, HARMING_COLOR);

	private record Recipe(Item first, Item second, Block result) {}

	private static final List<Recipe> RECIPES = List.of(
			new Recipe(Items.FERN, Items.RED_MUSHROOM, HEALING_CAULDRON),
			new Recipe(Items.DEAD_BUSH, Items.BROWN_MUSHROOM, HARMING_CAULDRON));

	private Brewing() {}

	/** Loading this class registers the cauldrons; this also sets up dispensers throwing bottles. */
	public static void register() {
		ThrowableBottles.register();
	}

	private static PotionCauldronBlock cauldron(String name, Potion potion, int color) {
		PotionCauldronBlock block = new PotionCauldronBlock(
				AbstractBlock.Settings.copy(Blocks.CAULDRON).dropsLike(Blocks.CAULDRON), potion, color);
		return Registry.register(Registries.BLOCK, new Identifier("sej", name), block);
	}

	/** Lava, fire, or a lit furnace directly below. */
	public static boolean isHeated(World world, BlockPos pos) {
		BlockState below = world.getBlockState(pos.down());
		if (below.isIn(BlockTags.FIRE)) return true;
		if (below.getFluidState().isIn(FluidTags.LAVA)) return true;
		return below.getBlock() instanceof AbstractFurnaceBlock && below.get(AbstractFurnaceBlock.LIT);
	}

	/** Called by CauldronBrewingMixin whenever a dropped item is inside a cauldron. */
	public static void tryBrew(BlockState state, ServerWorld world, BlockPos pos) {
		if (!state.isOf(Blocks.WATER_CAULDRON) || !isHeated(world, pos)) return;

		List<ItemEntity> items = world.getEntitiesByClass(ItemEntity.class, new Box(pos), ItemEntity::isAlive);
		for (Recipe recipe : RECIPES) {
			ItemEntity first = find(items, recipe.first());
			ItemEntity second = find(items, recipe.second());
			if (first == null || second == null) continue;

			useOne(first);
			useOne(second);
			int level = state.get(LeveledCauldronBlock.LEVEL);
			world.setBlockState(pos, recipe.result().getDefaultState().with(LeveledCauldronBlock.LEVEL, level));

			world.playSound(null, pos, SoundEvents.BLOCK_BREWING_STAND_BREW, SoundCategory.BLOCKS, 1.0F, 1.0F);
			world.spawnParticles(ParticleTypes.SPLASH,
					pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 12, 0.25, 0.05, 0.25, 0.0);
			return;
		}
	}

	private static ItemEntity find(List<ItemEntity> items, Item item) {
		for (ItemEntity entity : items) {
			if (entity.isAlive() && entity.getStack().isOf(item)) return entity;
		}
		return null;
	}

	/** Takes one item off a dropped stack; set back as a copy so the change syncs to players. */
	private static void useOne(ItemEntity entity) {
		ItemStack stack = entity.getStack().copy();
		stack.decrement(1);
		if (stack.isEmpty()) {
			entity.discard();
		} else {
			entity.setStack(stack);
		}
	}
}
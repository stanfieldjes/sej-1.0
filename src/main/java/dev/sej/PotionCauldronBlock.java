package dev.sej;

import net.minecraft.block.LeveledCauldronBlock;
import net.minecraft.block.cauldron.CauldronBehavior;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsage;
import net.minecraft.item.Items;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionUtil;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.ActionResult;
import net.minecraft.world.event.GameEvent;

import java.util.Map;

/**
 * A cauldron full of a brewed potion (see Brewing). Same levels as a water cauldron: each glass
 * bottle takes out one potion and lowers it a level, and the last one leaves an empty cauldron.
 * Rain and dripping water don't top it up. Breaking it drops a plain cauldron.
 */
public class PotionCauldronBlock extends LeveledCauldronBlock {
	private final Potion potion;
	private final int color;

	public PotionCauldronBlock(Settings settings, Potion potion, int color) {
		super(settings, precipitation -> false, bottleBehavior(potion, color));
		this.potion = potion;
		this.color = color;
	}

	public Potion getPotion() {
		return this.potion;
	}

	/** Colour of the liquid (BrewingClient) and of the bottles that come out. */
	public int getColor() {
		return this.color;
	}

	/**
	 * Glass bottle: like taking water out of a water cauldron, but you get the potion.
	 * Where the potion goes (onto a matching stack first) is BottleExchangeMixin, same as water bottles.
	 */
	private static Map<Item, CauldronBehavior> bottleBehavior(Potion potion, int color) {
		Map<Item, CauldronBehavior> behavior = CauldronBehavior.createMap();
		behavior.put(Items.GLASS_BOTTLE, (state, world, pos, player, hand, stack) -> {
			if (!world.isClient) {
				ItemStack bottle = PotionUtil.setPotion(new ItemStack(Items.POTION), potion);
				bottle.getOrCreateNbt().putInt(PotionUtil.CUSTOM_POTION_COLOR_KEY, color);

				player.incrementStat(Stats.USED.getOrCreateStat(stack.getItem()));
				player.setStackInHand(hand, ItemUsage.exchangeStack(stack, player, bottle));
				player.incrementStat(Stats.USE_CAULDRON);
				LeveledCauldronBlock.decrementFluidLevel(state, world, pos);
				world.playSound(null, pos, SoundEvents.ITEM_BOTTLE_FILL, SoundCategory.BLOCKS, 1.0F, 1.0F);
				world.emitGameEvent(null, GameEvent.FLUID_PICKUP, pos);
			}
			return ActionResult.success(world.isClient);
		});
		return behavior;
	}
}
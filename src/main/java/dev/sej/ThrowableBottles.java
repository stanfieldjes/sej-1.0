package dev.sej;

import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.ProjectileDispenserBehavior;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.thrown.PotionEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Position;
import net.minecraft.world.World;

/**
 * Potion bottles (including water bottles) are thrown instead of drunk, and burst like splash
 * potions. They keep looking like ordinary bottles, in your hand and in the air.
 *
 * A thrown water bottle does what a splash water bottle does in vanilla: puts out fire where it
 * lands and anything burning nearby. Using a water bottle on a cauldron still fills it, as before.
 *
 * The player side is PotionItemMixin. Dispensers are set up here, by Brewing.register().
 */
public final class ThrowableBottles {
	private ThrowableBottles() {}

	/** Same as throwing a splash potion in vanilla. */
	public static TypedActionResult<ItemStack> throwFromHand(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_SPLASH_POTION_THROW,
				SoundCategory.PLAYERS, 0.5F, 0.4F / (world.getRandom().nextFloat() * 0.4F + 0.8F));

		if (!world.isClient) {
			PotionEntity thrown = new PotionEntity(world, user);
			thrown.setItem(stack); // takes its own copy of one bottle
			thrown.setVelocity(user, user.getPitch(), user.getYaw(), -20.0F, 0.5F, 1.0F);
			world.spawnEntity(thrown);
		}

		user.incrementStat(Stats.USED.getOrCreateStat(stack.getItem()));
		if (!user.getAbilities().creativeMode) {
			stack.decrement(1);
		}
		return TypedActionResult.success(stack, world.isClient());
	}

	/** Dispensers throw potion bottles the way they throw splash potions. */
	static void register() {
		DispenserBlock.registerBehavior(Items.POTION, new ProjectileDispenserBehavior() {
			@Override
			protected ProjectileEntity createProjectile(World world, Position position, ItemStack stack) {
				PotionEntity thrown = new PotionEntity(world, position.getX(), position.getY(), position.getZ());
				thrown.setItem(stack);
				return thrown;
			}

			@Override
			protected float getVariation() {
				return super.getVariation() * 0.5F;
			}

			@Override
			protected float getForce() {
				return super.getForce() * 1.25F;
			}
		});
	}
}

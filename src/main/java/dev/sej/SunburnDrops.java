package dev.sej;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.mob.MobEntity;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Mobs that burn in daylight (zombies, skeletons) drop no items when the sun's fire kills them, so
 * mobs burning up at dawn aren't free loot. Killed any other way, they drop as normal, even while
 * burning: a player finishing off a burning zombie still gets its drops. Experience is unchanged.
 *
 * The game only asks whether a mob is "affected by daylight" for the mobs that burn in it, so each
 * time it says yes (MobSunlightMixin), that's noted here. A mob that then dies from burning soon
 * after (SunburnDropsMixin) drops nothing.
 */
public final class SunburnDrops {
	/** Ticks after the sun last lit a mob that a burning death still counts (fire lasts 160). */
	private static final long WINDOW = 200;

	/** When each mob was last in burning sunlight. Server thread only; weak keys, so the dead drop out. */
	private static final Map<MobEntity, Long> LAST_SUNLIT = new WeakHashMap<>();

	private SunburnDrops() {}

	/** Called by MobSunlightMixin, on the server only, whenever the sun is burning this mob. */
	public static void markSunlit(MobEntity mob) {
		LAST_SUNLIT.put(mob, mob.getWorld().getTime());
	}

	/** True if this mob was killed by the fire the sun set it on. Called by SunburnDropsMixin. */
	public static boolean diedToSun(LivingEntity entity, DamageSource source) {
		if (!(entity instanceof MobEntity mob) || entity.getWorld().isClient) return false;
		if (!source.isOf(DamageTypes.ON_FIRE)) return false;
		Long sunlit = LAST_SUNLIT.remove(mob);
		return sunlit != null && mob.getWorld().getTime() - sunlit <= WINDOW;
	}
}

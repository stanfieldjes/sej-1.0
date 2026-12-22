package dev.sej;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.minecraft.entity.EntityType;
import net.minecraft.util.Identifier;

import java.util.List;

public final class SpawnFilter {
    private static final List<EntityType<?>> NO_VARIANTS_WITCHES_ENDERMEN = List.of(
            EntityType.HUSK, EntityType.STRAY, EntityType.WITCH, EntityType.ENDERMAN);

    private static final List<EntityType<?>> NO_HORSES = List.of(
            EntityType.HORSE, EntityType.ZOMBIE_HORSE, EntityType.SKELETON_HORSE, EntityType.DONKEY,
            EntityType.MULE, EntityType.CAMEL, EntityType.LLAMA);

    private static final List<EntityType<?>> NO_NETHER = List.of(
            EntityType.MAGMA_CUBE, EntityType.WITHER_SKELETON, EntityType.PIGLIN, EntityType.PIGLIN_BRUTE,
            EntityType.HOGLIN, EntityType.STRIDER, EntityType.BLAZE);

    private static final List<EntityType<?>> NO_AQUATIC = List.of(
            EntityType.DOLPHIN, EntityType.AXOLOTL, EntityType.GLOW_SQUID, EntityType.COD, EntityType.SALMON,
            EntityType.PUFFERFISH, EntityType.TROPICAL_FISH, EntityType.GUARDIAN, EntityType.ELDER_GUARDIAN);

    private static final List<EntityType<?>> NO_OTHER_ANIMALS = List.of(
            EntityType.BAT, EntityType.PARROT, EntityType.FOX, EntityType.FROG, EntityType.GOAT, EntityType.PANDA,
            EntityType.POLAR_BEAR, EntityType.RABBIT, EntityType.TURTLE, EntityType.TADPOLE, EntityType.OCELOT);

    private static final List<EntityType<?>> NO_VILLAGERS_PILLAGERS = List.of(
            EntityType.VILLAGER, EntityType.WANDERING_TRADER, EntityType.ZOMBIE_VILLAGER, EntityType.VINDICATOR,
            EntityType.VEX, EntityType.TRADER_LLAMA, EntityType.RAVAGER, EntityType.PILLAGER,
            EntityType.ILLUSIONER, EntityType.EVOKER, EntityType.ALLAY);

    private static final List<List<EntityType<?>>> BLOCKED = List.of(
            NO_VARIANTS_WITCHES_ENDERMEN, NO_HORSES, NO_NETHER, NO_AQUATIC, NO_OTHER_ANIMALS, NO_VILLAGERS_PILLAGERS);

    private SpawnFilter() {}

    public static void register() {
        BiomeModifications.create(new Identifier("sej", "spawn_filter"))
                .add(ModificationPhase.REMOVALS, BiomeSelectors.all(), context -> {
                    for (List<EntityType<?>> group : BLOCKED) {
                        for (EntityType<?> type : group) {
                            context.getSpawnSettings().removeSpawnsOfEntityType(type);
                        }
                    }
                });
    }
}
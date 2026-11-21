package dev.sej;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.PlacedFeature;
import net.minecraft.world.gen.feature.VegetationPlacedFeatures;

public final class PlantGeneration {
    private static final RegistryKey<Biome> BETA_DESERT = biome("beta_desert");
    private static final RegistryKey<Biome> BETA_RAINFOREST = biome("beta_rainforest");

    private static final RegistryKey<PlacedFeature> PATCH_FERN =
            RegistryKey.of(RegistryKeys.PLACED_FEATURE, new Identifier("sej", "patch_fern"));

    private PlantGeneration() {}

    public static void register() {
        BiomeModifications.addFeature(BiomeSelectors.includeByKey(BETA_DESERT),
                GenerationStep.Feature.VEGETAL_DECORATION, VegetationPlacedFeatures.PATCH_DEAD_BUSH);
        BiomeModifications.addFeature(BiomeSelectors.includeByKey(BETA_RAINFOREST),
                GenerationStep.Feature.VEGETAL_DECORATION, PATCH_FERN);
    }

    private static RegistryKey<Biome> biome(String name) {
        return RegistryKey.of(RegistryKeys.BIOME, new Identifier("moderner_beta", name));
    }
}
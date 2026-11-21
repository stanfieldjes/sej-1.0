package dev.sej;

import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;

/**
 * Colours the liquid in the potion cauldrons. They use vanilla's water cauldron models, whose
 * liquid is tinted, with the same colours as the bottles that come out of them (Brewing).
 * Call {@link #register()} from onInitializeClient.
 */
public final class BrewingClient {
	private BrewingClient() {}

	public static void register() {
		for (PotionCauldronBlock cauldron : new PotionCauldronBlock[] {Brewing.HEALING_CAULDRON, Brewing.HARMING_CAULDRON}) {
			ColorProviderRegistry.BLOCK.register((state, world, pos, tintIndex) -> cauldron.getColor(), cauldron);
		}
	}
}

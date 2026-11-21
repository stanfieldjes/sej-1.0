package dev.sej.mixin;

import dev.sej.HealQueue;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Stores each player's queued food healing (see HealQueue), and saves it with the player. */
@Mixin(PlayerEntity.class)
public abstract class HealQueuePlayerMixin implements HealQueue.Holder {
	@Unique private static final String NBT_KEY = "sej:PendingHeal";

	@Unique private float sej$pendingHeal;

	@Override
	public float sej$getPendingHeal() {
		return this.sej$pendingHeal;
	}

	@Override
	public void sej$setPendingHeal(float amount) {
		this.sej$pendingHeal = amount;
	}

	@Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
	private void sej$savePendingHeal(NbtCompound nbt, CallbackInfo ci) {
		nbt.putFloat(NBT_KEY, this.sej$pendingHeal);
	}

	@Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
	private void sej$loadPendingHeal(NbtCompound nbt, CallbackInfo ci) {
		this.sej$pendingHeal = nbt.getFloat(NBT_KEY); // 0 if the key isn't there
	}
}

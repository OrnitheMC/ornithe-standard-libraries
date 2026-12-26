package net.ornithemc.osl.lifecycle.impl.mixin.common;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.WorldData;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.GameSide;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.lifecycle.api.world.WorldDataExtension;

@Mixin(WorldData.class)
public class WorldDataMixin implements WorldDataExtension {

	@Conditional(minecraftVersion = @Version(value = "<12w15a", gameSide = GameSide.SERVER))
	@Shadow
	private String name;

	@Unique
	private boolean initialized;

	@Inject(
		method = "<init>(Lnet/minecraft/nbt/NbtCompound;)V",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$lifecycle$setInitialized(CallbackInfo ci) {
		this.initialized = true;
	}

	@Inject(
		method = "<init>(Lnet/minecraft/world/WorldData;)V",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$lifecycle$setInitialized(WorldData data, CallbackInfo ci) {
		this.initialized = data.isInitialized();
	}

	@Conditional(minecraftVersion = @Version(value = "<12w15a", gameSide = GameSide.SERVER))
	@Override
	public String getName() {
		return this.name;
	}

	@Override
	public boolean isInitialized() {
		return this.initialized;
	}

	@Override
	public void setInitialized(boolean initialized) {
		this.initialized = initialized;
	}
}

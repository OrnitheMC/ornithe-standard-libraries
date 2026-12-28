package net.ornithemc.osl.lifecycle.impl.mixin.common;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.world.World;
import net.minecraft.world.WorldData;
import net.minecraft.world.storage.WorldStorage;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.lifecycle.api.WorldEvents;
import net.ornithemc.osl.lifecycle.impl.client.MinecraftAccess;
import net.ornithemc.osl.lifecycle.impl.server.MinecraftServerAccess;
import net.ornithemc.osl.lifecycle.impl.world.SimpleWorldSave;

@Mixin(World.class)
public class WorldMixin {

	@Shadow
	private boolean isMultiplayer;
	@Shadow
	private WorldData data;

	@Conditional(minecraftVersion = @Version("<b1.8-pre1"))
	@WrapOperation(
		method = "<init>(Lnet/minecraft/unmapped/C_08489468;Ljava/lang/String;JLnet/minecraft/unmapped/C_90532916;)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/storage/WorldStorage;loadData()Lnet/minecraft/world/WorldData;"
		)
	)
	private WorldData osl$lifecycle$getWorldData1(WorldStorage storage, Operation<WorldData> op) {
		if (SimpleWorldSave.SERVER) {
			return MinecraftServerAccess.WORLD_SAVE.data();
		} else {
			return MinecraftAccess.WORLD_SAVE.data();
		}
	}

	@Conditional(minecraftVersion = @Version(">=b1.8-pre1"))
	@WrapOperation(
		method = "<init>(Lnet/minecraft/world/storage/WorldStorage;Ljava/lang/String;Lnet/minecraft/world/WorldSettings;Lnet/minecraft/world/dimension/Dimension;)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/storage/WorldStorage;loadData()Lnet/minecraft/world/WorldData;"
		)
	)
	private WorldData osl$lifecycle$getWorldData2(WorldStorage storage, Operation<WorldData> op) {
		if (SimpleWorldSave.SERVER) {
			return MinecraftServerAccess.WORLD_SAVE.data();
		} else {
			return MinecraftAccess.WORLD_SAVE.data();
		}
	}

	@Conditional(minecraftVersion = @Version("<b1.8-pre1"))
	@ModifyVariable(
		method = "<init>(Lnet/minecraft/unmapped/C_08489468;Ljava/lang/String;JLnet/minecraft/unmapped/C_90532916;)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/dimension/Dimension;init(Lnet/minecraft/world/World;)V"
		)
	)
	private int osl$lifecycle$setIsNew1(int isNew) {
		if (!this.data.isInitialized()) {
			isNew = 1;
		}

		return isNew;
	}

	@Conditional(minecraftVersion = @Version(">=b1.8-pre1"))
	@ModifyVariable(
		method = "<init>(Lnet/minecraft/world/storage/WorldStorage;Ljava/lang/String;Lnet/minecraft/world/WorldSettings;Lnet/minecraft/world/dimension/Dimension;)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/dimension/Dimension;init(Lnet/minecraft/world/World;)V"
		)
	)
	private int osl$lifecycle$setIsNew2(int isNew) {
		if (!this.data.isInitialized()) {
			isNew = 1;
		}

		return isNew;
	}

	@Inject(
		method = "tick",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$lifecycle$startTick(CallbackInfo ci) {
		if (!this.isMultiplayer) {
			WorldEvents.TICK_START.invoker().accept((World)(Object)this);
		}
	}

	@Inject(
		method = "tick",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$lifecycle$endTick(CallbackInfo ci) {
		if (!this.isMultiplayer) {
			WorldEvents.TICK_END.invoker().accept((World)(Object)this);
		}
	}
}

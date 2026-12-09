package net.ornithemc.osl.lifecycle.impl.mixin.common;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.world.World;
import net.minecraft.world.WorldData;
import net.minecraft.world.storage.WorldStorage;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.lifecycle.impl.server.MinecraftServerAccess;

@Conditional(minecraftVersion = @Version("<14w02a"))
@Mixin(World.class)
public class WorldMixin {

	@Conditional(minecraftVersion = @Version("<12w27a"))
	@WrapOperation(
		method = "<init>(Lnet/minecraft/unmapped/C_08489468;Ljava/lang/String;Lnet/minecraft/unmapped/C_06007608;Lnet/minecraft/unmapped/C_90532916;)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/storage/WorldStorage;loadData()Lnet/minecraft/world/WorldData;"
		)
	)
	private WorldData osl$lifecycle$getWorldData1(WorldStorage storage, Operation<WorldData> op) {
		return MinecraftServerAccess.WORLD_SAVE.data();
	}

	@Conditional(minecraftVersion = @Version(">=13w07a <13w38a"))
	@WrapOperation(
		method = "<init>(Lnet/minecraft/unmapped/C_08489468;Ljava/lang/String;Lnet/minecraft/unmapped/C_06007608;Lnet/minecraft/unmapped/C_90532916;Lnet/minecraft/unmapped/C_27154081;Lnet/minecraft/unmapped/C_41861935;)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/storage/WorldStorage;loadData()Lnet/minecraft/world/WorldData;"
		)
	)
	private WorldData osl$lifecycle$getWorldData2(WorldStorage storage, Operation<WorldData> op) {
		return MinecraftServerAccess.WORLD_SAVE.data();
	}

	@Conditional(minecraftVersion = @Version({ ">=12w27a <13w07a", ">=13w38a" }))
	@WrapOperation(
		method = "<init>(Lnet/minecraft/unmapped/C_08489468;Ljava/lang/String;Lnet/minecraft/unmapped/C_06007608;Lnet/minecraft/unmapped/C_90532916;Lnet/minecraft/unmapped/C_27154081;)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/storage/WorldStorage;loadData()Lnet/minecraft/world/WorldData;"
		)
	)
	private WorldData osl$lifecycle$getWorldData3(WorldStorage storage, Operation<WorldData> op) {
		return MinecraftServerAccess.WORLD_SAVE.data();
	}
}

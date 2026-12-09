package net.ornithemc.osl.lifecycle.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.storage.AlphaWorldStorage;
import net.minecraft.world.storage.WorldStorage;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.lifecycle.impl.mixin.common.MinecraftServerMixin;
import net.ornithemc.osl.lifecycle.impl.mixin.common.WorldStorageAccess;

@Mixin(IntegratedServer.class)
public class IntegratedServerMixin extends MinecraftServerMixin {

	@Conditional(minecraftVersion = @Version("<14w02a"))
	@Shadow
	private WorldSettings settings;

	@Conditional(minecraftVersion = @Version("<14w02a"))
	@Inject(
		method = "loadWorld",
		slice = @Slice(
			from = @At(
				value = "INVOKE",
				target = "Lnet/minecraft/world/storage/WorldStorageSource;m_46878601(Ljava/lang/String;Z)Lnet/minecraft/world/storage/WorldStorage;"
			)
		),
		at = @At(
			// inject before the for-loop for ServerWorld instancing
			value = "FIELD",
			target = "Lnet/minecraft/server/integrated/IntegratedServer;f_58488472:[Lnet/minecraft/server/world/ServerWorld;",
			ordinal = 0,
			shift = Shift.BY,
			// it's extreme but this ensures that the injector is only invoked once
			by = -5
		)
	)
	private void osl$lifecycle$loadWorldSave1(CallbackInfo ci, @Local(ordinal = 0) String saveName, @Local WorldStorage storage) {
		this.onLoadWorld(saveName, this.settings, storage, storage.loadData());
	}

	@Conditional(minecraftVersion = @Version(">=14w02a <17w43a"))
	@Inject(
		method = "loadWorld",
		slice = @Slice(
			from = @At(
				value = "INVOKE",
				target = "Lnet/minecraft/world/storage/WorldStorage;loadData()Lnet/minecraft/world/WorldData;"
			)
		),
		at = @At(
			// inject before the for-loop for ServerWorld instancing
			value = "FIELD",
			target = "Lnet/minecraft/server/integrated/IntegratedServer;f_58488472:[Lnet/minecraft/server/world/ServerWorld;",
			ordinal = 0,
			shift = Shift.BY,
			// it's extreme but this ensures that the injector is only invoked once
			by = -5
		)
	)
	private void osl$lifecycle$loadWorldSave2(CallbackInfo ci, @Local WorldStorage storage, @Local WorldData data) {
		this.onLoadWorld(storage, data);
	}

	@Conditional(minecraftVersion = @Version(">=17w43a <19w04a"))
	@Inject(
		method = "loadWorld",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/server/integrated/IntegratedServer;loadDataPacks(Ljava/io/File;Lnet/minecraft/world/WorldData;)V"
		)
	)
	private void osl$lifecycle$loadWorldSave3(CallbackInfo ci, @Local WorldStorage storage, @Local WorldData data) {
		this.onLoadWorld(storage, data);
	}

	@Conditional(minecraftVersion = @Version(">=19w04a"))
	@Inject(
		method = "loadWorld",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/server/integrated/IntegratedServer;loadDataPacks(Ljava/io/File;Lnet/minecraft/world/WorldData;)V"
		)
	)
	private void osl$lifecycle$loadWorldSave4(CallbackInfo ci, @Local AlphaWorldStorage storage, @Local WorldData data) {
		this.onLoadWorld(((WorldStorageAccess) storage)::osl$lifecycle$getDirectory, data);
	}
}

package net.ornithemc.osl.lifecycle.impl.mixin.common;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.storage.AlphaWorldStorage;
import net.minecraft.world.storage.WorldStorage;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.core.impl.util.MinecraftVersion;
import net.ornithemc.osl.lifecycle.api.server.MinecraftServerEvents;
import net.ornithemc.osl.lifecycle.impl.server.InternalServerEvents;
import net.ornithemc.osl.lifecycle.impl.server.MinecraftServerAccess;
import net.ornithemc.osl.lifecycle.impl.world.SimpleWorldSave;
import net.ornithemc.osl.lifecycle.impl.world.StorageAccess;

@Mixin(MinecraftServer.class)
public class MinecraftServerMixin {

	private static final boolean WORLD_STORAGE_GET_DIRECTORY_EXISTS = MinecraftVersion.resolve().compareTo("13w36a") >= 0;

	@Unique
	private boolean stopped;

	@Conditional(minecraftVersion = @Version("<18w43a"))
	@Inject(
		method = "<init>*",
		at = @At(
			value = "INVOKE",
			target = "Ljava/lang/Object;<init>()V",
			shift = Shift.AFTER
		)
	)
	private void osl$lifecycle$init1(CallbackInfo ci) {
		MinecraftServerAccess.INSTANCE = (MinecraftServer)(Object)this;
	}

	@Conditional(minecraftVersion = @Version(">=18w43a <19w11a"))
	@Inject(
		method = "<init>",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/util/BlockableEventLoop;<init>()V",
			shift = Shift.AFTER
		)
	)
	private void osl$lifecycle$init2(CallbackInfo ci) {
		MinecraftServerAccess.INSTANCE = (MinecraftServer)(Object)this;
	}

	@Conditional(minecraftVersion = @Version(">=19w11a"))
	@Inject(
		method = "<init>",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/unmapped/C_08114195;<init>(Ljava/lang/String;)V",
			shift = Shift.AFTER
		)
	)
	private void osl$lifecycle$init3(CallbackInfo ci) {
		MinecraftServerAccess.INSTANCE = (MinecraftServer)(Object)this;
	}

	@Inject(
		method = "run",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$lifecycle$start(CallbackInfo ci) {
		MinecraftServerEvents.START.invoker().accept(MinecraftServerAccess.INSTANCE);
	}

	@Inject(
		method = "run",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/server/MinecraftServer;init()Z",
			shift = Shift.AFTER
		)
	)
	private void osl$lifecycle$ready(CallbackInfo ci) {
		MinecraftServerEvents.READY.invoker().accept(MinecraftServerAccess.INSTANCE);
	}

	@Inject(
		method = "run",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$lifecycle$stopped(CallbackInfo ci) {
		MinecraftServerAccess.INSTANCE = null;
	}

	@Inject(
		method = "shutdown",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$lifecycle$stop(CallbackInfo ci, @Share("osl$lifecycle$firstShutdown") LocalBooleanRef firstShutdown) {
		firstShutdown.set(!this.stopped && MinecraftServerAccess.INSTANCE != null);

		if (firstShutdown.get()) {
			this.stopped = true;

			MinecraftServerEvents.STOP.invoker().accept(MinecraftServerAccess.INSTANCE);
			this.onStopWorld();
		}
	}

	@Inject(
		method = "shutdown",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$lifecycle$close(CallbackInfo ci, @Share("osl$lifecycle$firstShutdown") LocalBooleanRef firstShutdown) {
		if (firstShutdown.get()) {
			MinecraftServerEvents.CLOSE.invoker().accept(MinecraftServerAccess.INSTANCE);
			this.onCloseWorld();
		}
	}

	@Inject(
		method = "tick",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$lifecycle$startTick(CallbackInfo ci) {
		MinecraftServerEvents.TICK_START.invoker().accept(MinecraftServerAccess.INSTANCE);
	}

	@Inject(
		method = "tick",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$lifecycle$endTick(CallbackInfo ci) {
		MinecraftServerEvents.TICK_END.invoker().accept(MinecraftServerAccess.INSTANCE);
	}

	@Conditional(minecraftVersion = @Version("<12w21a"))
	@Inject(
		method = "loadWorld",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$lifecycle$loadWorld1(CallbackInfo ci) {
		MinecraftServerEvents.LOAD_WORLD.invoker().accept(MinecraftServerAccess.INSTANCE);
	}

	@Conditional(minecraftVersion = @Version("<12w21a"))
	@Inject(
		method = "loadWorld",
		at = @At(
			value = "INVOKE",
			target = "Ljava/lang/System;currentTimeMillis()J",
			ordinal = 0,
			remap = false
		)
	)
	private void osl$lifecycle$prepareWorld1(CallbackInfo ci) {
		MinecraftServerEvents.PREPARE_WORLD.invoker().accept(MinecraftServerAccess.INSTANCE);
		this.onPrepareSpawn();
	}

	@Conditional(minecraftVersion = @Version("<12w21a"))
	@Inject(
		method = "loadWorld",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$lifecycle$readyWorld1(CallbackInfo ci) {
		MinecraftServerEvents.READY_WORLD.invoker().accept(MinecraftServerAccess.INSTANCE);
		this.onFinalizeSpawn();
	}

	@Conditional(minecraftVersion = @Version(">=12w21a"))
	@Inject(
		method = "convertWorld",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$lifecycle$loadWorld2(CallbackInfo ci) {
		MinecraftServerEvents.LOAD_WORLD.invoker().accept(MinecraftServerAccess.INSTANCE);
	}

	@Conditional(minecraftVersion = @Version(">=12w21a"))
	@Inject(
		method = "prepareWorlds",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$lifecycle$prepareWorld2(CallbackInfo ci) {
		MinecraftServerEvents.PREPARE_WORLD.invoker().accept(MinecraftServerAccess.INSTANCE);
		this.onPrepareSpawn();
	}

	@Conditional(minecraftVersion = @Version(">=12w21a"))
	@Inject(
		method = "prepareWorlds",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$lifecycle$readyWorld2(CallbackInfo ci) {
		MinecraftServerEvents.READY_WORLD.invoker().accept(MinecraftServerAccess.INSTANCE);
		this.onFinalizeSpawn();
	}

	@Conditional(minecraftVersion = @Version("<12w19a"))
	@Inject(
		method = "loadWorld",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/storage/WorldStorageSource;m_46878601(Ljava/lang/String;Z)Lnet/minecraft/world/storage/WorldStorage;",
			shift = Shift.BY,
			by = 2 // after local store
		)
	)
	private void osl$lifecycle$captureWorldData1(CallbackInfo ci, @Local WorldStorage storage, @Share("osl$lifecycle$data") LocalRef<WorldData> dataRef) {
		dataRef.set(storage.loadData());
	}

	@Conditional(minecraftVersion = @Version(">=12w19a <14w02a"))
	@Inject(
		method = "loadWorld",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/storage/WorldStorage;loadData()Lnet/minecraft/world/WorldData;",
			shift = Shift.BY,
			by = 2 // after local store
		)
	)
	private void osl$lifecycle$captureWorldData2(CallbackInfo ci, @Local WorldStorage storage, @Local WorldData data, @Share("osl$lifecycle$data") LocalRef<WorldData> dataRef) {
		dataRef.set(data);
	}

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
			target = "Lnet/minecraft/server/MinecraftServer;f_58488472:[Lnet/minecraft/server/world/ServerWorld;",
			ordinal = 0,
			shift = Shift.BY,
			// it's extreme but this ensures that the injector is only invoked once
			by = -5
		)
	)
	private void osl$lifecycle$loadWorldSave1(CallbackInfo ci, @Local(ordinal = 0) String saveName, @Local WorldSettings settings, @Local WorldStorage storage, @Share("osl$lifecycle$data") LocalRef<WorldData> dataRef) {
		this.onLoadWorld(saveName, settings, storage, dataRef.get());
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
			target = "Lnet/minecraft/server/MinecraftServer;f_58488472:[Lnet/minecraft/server/world/ServerWorld;",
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
			target = "Lnet/minecraft/server/MinecraftServer;loadDataPacks(Ljava/io/File;Lnet/minecraft/world/WorldData;)V"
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
			target = "Lnet/minecraft/server/MinecraftServer;loadDataPacks(Ljava/io/File;Lnet/minecraft/world/WorldData;)V"
		)
	)
	private void osl$lifecycle$loadWorldSave4(CallbackInfo ci, @Local AlphaWorldStorage storage, @Local WorldData data) {
		this.onLoadWorld(((WorldStorageAccess) storage)::osl$lifecycle$getDirectory, data);
	}

	@Conditional(minecraftVersion = @Version("<19w04a"))
	@Unique
	protected void onLoadWorld(String saveName, WorldSettings settings, WorldStorage storage, WorldData data) {
		if (data == null) {
			data = new WorldData(settings, saveName);
		}

		this.onLoadWorld(storage, data);
	}

	@Conditional(minecraftVersion = @Version("<19w04a"))
	@Unique
	protected void onLoadWorld(WorldStorage storage, WorldData data) {
		if (WORLD_STORAGE_GET_DIRECTORY_EXISTS) {
			this.onLoadWorld(storage::getDirectory, data);
		} else if (storage instanceof AlphaWorldStorage) {
			this.onLoadWorld(((AlphaWorldStorage) storage)::getDirectory, data);
		} else {
			this.onLoadWorld(() -> {
				throw new UnsupportedOperationException("Unknown world storage format: " + storage.getClass().getSimpleName() + "/" + storage.toString());
			}, data);
		}
	}

	@Unique
	protected void onLoadWorld(StorageAccess storage, WorldData data) {
		MinecraftServerAccess.WORLD_SAVE = new SimpleWorldSave(storage, data);

		InternalServerEvents.OPEN_WORLD.invoker().accept(
			MinecraftServerAccess.INSTANCE,
			MinecraftServerAccess.WORLD_SAVE
		);
		MinecraftServerEvents.LOAD_WORLD_SAVE.invoker().accept(
			MinecraftServerAccess.INSTANCE,
			MinecraftServerAccess.WORLD_SAVE
		);
	}

	@Unique
	protected void onPrepareSpawn() {
		MinecraftServerEvents.PREPARE_SPAWN_REGION.invoker().accept(
			MinecraftServerAccess.INSTANCE,
			MinecraftServerAccess.WORLD_SAVE
		);
	}

	@Unique
	private void onFinalizeSpawn() {
		MinecraftServerEvents.FINALIZE_SPAWN_REGION.invoker().accept(
			MinecraftServerAccess.INSTANCE,
			MinecraftServerAccess.WORLD_SAVE
		);
	}

	@Unique
	protected void onStopWorld() {
		MinecraftServerEvents.STOP_WORLD_SAVE.invoker().accept(
			MinecraftServerAccess.INSTANCE,
			MinecraftServerAccess.WORLD_SAVE
		);
		InternalServerEvents.STOP_WORLD.invoker().accept(
			MinecraftServerAccess.INSTANCE,
			MinecraftServerAccess.WORLD_SAVE
		);
	}

	@Unique
	protected void onCloseWorld() {
		MinecraftServerEvents.CLOSE_WORLD_SAVE.invoker().accept(
			MinecraftServerAccess.INSTANCE,
			MinecraftServerAccess.WORLD_SAVE
		);
		InternalServerEvents.CLOSE_WORLD.invoker().accept(
			MinecraftServerAccess.INSTANCE,
			MinecraftServerAccess.WORLD_SAVE
		);

		MinecraftServerAccess.WORLD_SAVE = null;
	}
}

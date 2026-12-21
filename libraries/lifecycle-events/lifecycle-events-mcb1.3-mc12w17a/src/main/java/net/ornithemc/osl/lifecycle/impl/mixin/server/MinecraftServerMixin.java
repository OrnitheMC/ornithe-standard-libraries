package net.ornithemc.osl.lifecycle.impl.mixin.server;

import java.io.File;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.storage.AlphaWorldStorage;
import net.minecraft.world.storage.AnvilWorldStorage;
import net.minecraft.world.storage.WorldStorage;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.lifecycle.api.server.MinecraftServerEvents;
import net.ornithemc.osl.lifecycle.impl.mixin.common.WorldDataAccess;
import net.ornithemc.osl.lifecycle.impl.server.InternalServerEvents;
import net.ornithemc.osl.lifecycle.impl.server.MinecraftServerAccess;
import net.ornithemc.osl.lifecycle.impl.world.SimpleWorldSave;
import net.ornithemc.osl.lifecycle.impl.world.StorageAccess;

@Mixin(MinecraftServer.class)
public class MinecraftServerMixin {

	@Unique
	private boolean stopped;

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

	@Inject(
		method = "loadWorld",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$lifecycle$loadWorld(CallbackInfo ci) {
		MinecraftServerEvents.LOAD_WORLD.invoker().accept(MinecraftServerAccess.INSTANCE);
	}

	@Inject(
		method = "loadWorld",
		at = @At(
			value = "INVOKE",
			target = "Ljava/lang/System;currentTimeMillis()J",
			ordinal = 0,
			remap = false
		)
	)
	private void osl$lifecycle$prepareWorld3(CallbackInfo ci) {
		MinecraftServerEvents.PREPARE_WORLD.invoker().accept(MinecraftServerAccess.INSTANCE);
		this.onPrepareSpawn();
	}

	@Inject(
		method = "loadWorld",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$lifecycle$readyWorld(CallbackInfo ci) {
		MinecraftServerEvents.READY_WORLD.invoker().accept(MinecraftServerAccess.INSTANCE);
		this.onFinalizeSpawn();
	}

	@Conditional(minecraftVersion = @Version("<b1.6-trailer"))
	@WrapOperation(
		method = "loadWorld",
		at = @At(
			value = "NEW",
			target = "net/minecraft/world/storage/AnvilWorldStorage"
		)
	)
	private AnvilWorldStorage osl$lifecycle$loadWorldSave1(File savesDir, String saveName, boolean createPlayersDir, Operation<AnvilWorldStorage> op, @Local long seed) {
		AnvilWorldStorage storage = op.call(savesDir, saveName, createPlayersDir);
		this.onLoadWorld(saveName, seed, storage);
		return storage;
	}

	@Conditional(minecraftVersion = @Version(">=b1.6-trailer <b1.8-pre1"))
	@Inject(
		method = "loadWorld",
		slice = @Slice(
			from = @At(
				value = "NEW",
				target = "net/minecraft/world/storage/AnvilWorldStorage"
			)
		),
		at = @At(
			// inject before the for-loop for ServerWorld instancing
			value = "FIELD",
			target = "Lnet/minecraft/server/MinecraftServer;worlds:[Lnet/minecraft/server/world/ServerWorld;",
			ordinal = 0,
			shift = Shift.BY,
			// it's extreme but this ensures that the injector is only invoked once
			by = -5
		)
	)
	private void osl$lifecycle$loadWorldSave2(CallbackInfo ci, @Local String saveName, @Local long seed, @Local AnvilWorldStorage storage) {
		this.onLoadWorld(saveName, seed, storage);
	}

	@Conditional(minecraftVersion = @Version(">=b1.8-pre1"))
	@Inject(
		method = "loadWorld",
		slice = @Slice(
			from = @At(
				value = "NEW",
				target = "net/minecraft/world/storage/AnvilWorldStorage"
			)
		),
		at = @At(
			// inject before the for-loop for ServerWorld instancing
			value = "FIELD",
			target = "Lnet/minecraft/server/MinecraftServer;worlds:[Lnet/minecraft/server/world/ServerWorld;",
			ordinal = 0,
			shift = Shift.BY,
			// it's extreme but this ensures that the injector is only invoked once
			by = -5
		)
	)
	private void osl$lifecycle$loadWorldSave3(CallbackInfo ci, @Local String saveName, @Local WorldSettings settings, @Local AnvilWorldStorage storage) {
		this.onLoadWorld(saveName, settings, storage);
	}

	@Conditional(minecraftVersion = @Version("<b1.8-pre1"))
	@Unique
	private void onLoadWorld(String saveName, long seed, WorldStorage storage) {
		WorldData data = storage.loadData();

		if (data == null) {
			data = WorldDataAccess.of(seed, saveName);
		}
		
		this.onLoadWorld(storage, data);
	}

	@Conditional(minecraftVersion = @Version(">=b1.8-pre1"))
	@Unique
	private void onLoadWorld(String saveName, WorldSettings settings, WorldStorage storage) {
		WorldData data = storage.loadData();

		if (data == null) {
			data = new WorldData(settings, saveName);
		}

		this.onLoadWorld(storage, data);
	}

	@Unique
	private void onLoadWorld(WorldStorage storage, WorldData data) {
		if (storage instanceof AlphaWorldStorage) {
			this.onLoadWorld(((AlphaWorldStorage) storage)::getDirectory, data);
		} else {
			this.onLoadWorld(() -> {
				throw new UnsupportedOperationException("Unknown world storage format: " + storage.getClass().getSimpleName() + "/" + storage.toString());
			}, data);
		}
	}

	@Unique
	private void onLoadWorld(StorageAccess storage, WorldData data) {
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
	private void onPrepareSpawn() {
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
	private void onStopWorld() {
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
	private void onCloseWorld() {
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

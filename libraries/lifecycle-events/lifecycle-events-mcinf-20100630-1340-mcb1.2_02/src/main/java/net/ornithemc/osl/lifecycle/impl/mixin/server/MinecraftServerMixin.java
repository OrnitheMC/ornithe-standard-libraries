package net.ornithemc.osl.lifecycle.impl.mixin.server;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.lifecycle.api.server.MinecraftServerEvents;
import net.ornithemc.osl.lifecycle.api.world.WorldData;
import net.ornithemc.osl.lifecycle.impl.GameInstance;
import net.ornithemc.osl.lifecycle.impl.server.InternalServerEvents;
import net.ornithemc.osl.lifecycle.impl.server.MinecraftServerAccess;
import net.ornithemc.osl.lifecycle.impl.world.SimpleWorldData;
import net.ornithemc.osl.lifecycle.impl.world.SimpleWorldSave;
import net.ornithemc.osl.lifecycle.impl.world.StorageAccess;
import net.ornithemc.osl.lifecycle.impl.world.WorldStorage;

@Mixin(MinecraftServer.class)
public class MinecraftServerMixin implements GameInstance {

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

	@Conditional(minecraftVersion = @Version("<a0.2.0"))
	@Inject(
		method = "loadWorld",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/server/world/ServerWorld;addEventListener(Lnet/minecraft/world/WorldEventListener;)V",
			shift = Shift.AFTER
		)
	)
	private void osl$lifecycle$prepareWorld1(CallbackInfo ci) {
		MinecraftServerEvents.PREPARE_WORLD.invoker().accept(MinecraftServerAccess.INSTANCE);
		this.onPrepareSpawn();
	}

	@Conditional(minecraftVersion = @Version(">=a0.2.0"))
	@Inject(
		method = "loadWorld",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/server/PlayerManager;m_51565958(Lnet/minecraft/server/world/ServerWorld;)V",
			shift = Shift.AFTER
		)
	)
	private void osl$lifecycle$prepareWorld2(CallbackInfo ci) {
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

	@Unique
	private void onLoadWorld(World world, long seed, WorldStorage storage) {
		WorldData data = storage.loadData();

		if (data == null) {
			data = new SimpleWorldData(world, seed);
		}

		this.onLoadWorld(storage, data);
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

	@Override
	public void osl$lifecycle$preWorldLoad(World world, long seed, WorldStorage storage) {
		this.onLoadWorld(world, seed, storage);
	}
}

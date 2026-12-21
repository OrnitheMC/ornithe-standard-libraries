package net.ornithemc.osl.lifecycle.impl.mixin.client;

import org.objectweb.asm.Opcodes;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;

import net.minecraft.client.Minecraft;
import net.minecraft.world.World;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.storage.AlphaWorldStorage;
import net.minecraft.world.storage.WorldStorage;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.lifecycle.api.client.MinecraftClientEvents;
import net.ornithemc.osl.lifecycle.impl.client.InternalClientEvents;
import net.ornithemc.osl.lifecycle.impl.client.MinecraftAccess;
import net.ornithemc.osl.lifecycle.impl.mixin.common.WorldDataAccess;
import net.ornithemc.osl.lifecycle.impl.world.SimpleWorldSave;
import net.ornithemc.osl.lifecycle.impl.world.StorageAccess;

@Mixin(Minecraft.class)
public class MinecraftMixin {

	@Shadow
	private World world;

	@Unique
	private boolean stopped;
	@Unique
	private int startGameDepth;

	@Inject(
		method = "<init>*",
		at = @At(
			value = "INVOKE",
			target = "Ljava/lang/Object;<init>()V",
			shift = Shift.AFTER
		)
	)
	private void osl$lifecycle$init1(CallbackInfo ci) {
		MinecraftAccess.INSTANCE = (Minecraft)(Object)this;
	}

	@Inject(
		method = "run",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$lifecycle$stopped(CallbackInfo ci) {
		MinecraftAccess.INSTANCE = null;
	}

	@Inject(
		method = "init",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$lifecycle$start(CallbackInfo ci) {
		MinecraftClientEvents.START.invoker().accept(MinecraftAccess.INSTANCE);
	}

	@Inject(
		method = "init",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$lifecycle$ready(CallbackInfo ci) {
		MinecraftClientEvents.READY.invoker().accept(MinecraftAccess.INSTANCE);
	}

	@Inject(
		method = "shutdown",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$lifecycle$stop(CallbackInfo ci, @Share("osl$lifecycle$firstShutdown") LocalBooleanRef firstShutdown) {
		firstShutdown.set(!this.stopped && MinecraftAccess.INSTANCE != null);

		if (firstShutdown.get()) {
			this.stopped = true;

			MinecraftClientEvents.STOP.invoker().accept(MinecraftAccess.INSTANCE);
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
			MinecraftClientEvents.CLOSE.invoker().accept(MinecraftAccess.INSTANCE);
		}
	}

	@Inject(
		method = "tick",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$lifecycle$startTick(CallbackInfo ci) {
		MinecraftClientEvents.TICK_START.invoker().accept(MinecraftAccess.INSTANCE);
	}

	@Inject(
		method = "tick",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$lifecycle$endTick(CallbackInfo ci) {
		MinecraftClientEvents.TICK_END.invoker().accept(MinecraftAccess.INSTANCE);
	}

	@Inject(
		method = "startGame",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$lifecycle$loadWorld(CallbackInfo ci) {
		// The startGame method recursively calls itself when converting from
		// older world formats, but we only want to capture the initial call.
		if (this.startGameDepth++ == 0) {
			MinecraftClientEvents.LOAD_WORLD.invoker().accept(MinecraftAccess.INSTANCE);
		}
	}

	@Inject(
		method = "startGame",
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/world/World;isNew:Z"
		)
	)
	private void osl$lifecycle$prepareWorld(CallbackInfo ci) {
		MinecraftClientEvents.PREPARE_WORLD.invoker().accept(MinecraftAccess.INSTANCE);
	}

	@Inject(
		method = "startGame",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$lifecycle$readyWorld(CallbackInfo ci) {
		// The startGame method recursively calls itself when converting from
		// older world formats, but we only want to capture the initial call.
		if (--this.startGameDepth == 0) {
			MinecraftClientEvents.READY_WORLD.invoker().accept(MinecraftAccess.INSTANCE);
		}
	}

	@Conditional(minecraftVersion = @Version("<b1.8-pre1"))
	@Inject(
		method = "startGame",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/storage/WorldStorageSource;get(Ljava/lang/String;Z)Lnet/minecraft/world/storage/WorldStorage;",
			shift = Shift.BY,
			by = 2 // after local store
		)
	)
	private void osl$lifecycle$loadWorld1(CallbackInfo ci, @Local(ordinal = 0) String saveName, @Local long seed, @Local WorldStorage storage) {
		this.onLoadWorld(saveName, seed, storage);
	}

	@Conditional(minecraftVersion = @Version(">=b1.8-pre1"))
	@Inject(
		method = "startGame",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/storage/WorldStorageSource;get(Ljava/lang/String;Z)Lnet/minecraft/world/storage/WorldStorage;",
			shift = Shift.BY,
			by = 2 // after local store
		)
	)
	private void osl$lifecycle$loadWorld2(CallbackInfo ci, @Local(ordinal = 0) String saveName, @Local WorldSettings settings, @Local WorldStorage storage) {
		this.onLoadWorld(saveName, settings, storage);
	}

	@Inject(
		method = "prepareWorld",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$lifecycle$prepareSpawn(CallbackInfo ci) {
		this.onPrepareSpawn();
	}

	@Inject(
		method = "prepareWorld",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$lifecycle$finalizeSpawn(CallbackInfo ci) {
		this.onFinalizeSpawn();
	}

	@Inject(
		method = "setWorld(Lnet/minecraft/world/World;Ljava/lang/String;Lnet/minecraft/entity/mob/player/PlayerEntity;)V",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$lifecycle$stopWorld(CallbackInfo ci, @Local World world, @Share("osl$lifecycle$isSingleplayerGame") LocalBooleanRef isSingleplayerGame) {
		isSingleplayerGame.set(this.world != null && !this.world.isMultiplayer && world == null);

		if (isSingleplayerGame.get()) {
			this.onStopWorld();
		}
	}

	@Inject(
		method = "setWorld(Lnet/minecraft/world/World;Ljava/lang/String;Lnet/minecraft/entity/mob/player/PlayerEntity;)V",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$lifecycle$closeWorld(CallbackInfo ci, @Local World world, @Share("osl$lifecycle$isSingleplayerGame") LocalBooleanRef isSingleplayerGame) {
		if (isSingleplayerGame.get()) {
			this.onCloseWorld();
		}
	}

	// there are several cases where the world is set to null directly
	// instead of through setWorld(null) - we need to catch all of them!

	@Inject(
		method = "run",
		at = @At(
			value = "FIELD",
			opcode = Opcodes.PUTFIELD,
			target = "Lnet/minecraft/client/Minecraft;world:Lnet/minecraft/world/World;",
			ordinal = 0
		)
	)
	private void osl$lifecycle$stopWorld1(CallbackInfo ci, @Share("osl$lifecycle$isSingleplayerGame") LocalBooleanRef isSingleplayerGame) {
		isSingleplayerGame.set(this.world != null && !this.world.isMultiplayer);

		if (isSingleplayerGame.get()) {
			this.onStopWorld();
		}
	}

	@Inject(
		method = "run",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/Minecraft;setWorld(Lnet/minecraft/world/World;)V",
			shift = Shift.AFTER
		)
	)
	private void osl$lifecycle$closeWorld1(CallbackInfo ci, @Share("osl$lifecycle$isSingleplayerGame") LocalBooleanRef isSingleplayerGame) {
		if (isSingleplayerGame.get()) {
			this.onCloseWorld();
		}

		isSingleplayerGame.set(false);
	}

	@Conditional(minecraftVersion = @Version(">=b1.9-pre3"))
	@Inject(
		method = "runGame",
		at = @At(
			value = "FIELD",
			opcode = Opcodes.PUTFIELD,
			target = "Lnet/minecraft/client/Minecraft;world:Lnet/minecraft/world/World;",
			ordinal = 0
		)
	)
	private void osl$lifecycle$stopWorld2(CallbackInfo ci, @Share("osl$lifecycle$isSingleplayerGame") LocalBooleanRef isSingleplayerGame) {
		isSingleplayerGame.set(this.world != null && !this.world.isMultiplayer);

		if (isSingleplayerGame.get()) {
			this.onStopWorld();
		}
	}

	@Conditional(minecraftVersion = @Version(">=b1.9-pre3"))
	@Inject(
		method = "runGame",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/Minecraft;setWorld(Lnet/minecraft/world/World;)V",
			shift = Shift.AFTER
		)
	)
	private void osl$lifecycle$closeWorld2(CallbackInfo ci, @Share("osl$lifecycle$isSingleplayerGame") LocalBooleanRef isSingleplayerGame) {
		if (isSingleplayerGame.get()) {
			this.onCloseWorld();
		}

		isSingleplayerGame.set(false);
	}

	@Conditional(minecraftVersion = @Version(">=b1.9-pre2"))
	@Inject(
		method = "removeWorld",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$lifecycle$stopWorld3(CallbackInfo ci, @Share("osl$lifecycle$isSingleplayerGame") LocalBooleanRef isSingleplayerGame) {
		isSingleplayerGame.set(this.world != null && !this.world.isMultiplayer);

		if (isSingleplayerGame.get()) {
			this.onStopWorld();
		}
	}

	@Conditional(minecraftVersion = @Version(">=b1.9-pre2"))
	@Inject(
		method = "removeWorld",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$lifecycle$closeWorld3(CallbackInfo ci, @Share("osl$lifecycle$isSingleplayerGame") LocalBooleanRef isSingleplayerGame) {
		if (isSingleplayerGame.get()) {
			this.onCloseWorld();
		}

		isSingleplayerGame.set(false);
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
		MinecraftAccess.WORLD_SAVE = new SimpleWorldSave(storage, data);

		InternalClientEvents.OPEN_WORLD.invoker().accept(
			MinecraftAccess.INSTANCE,
			MinecraftAccess.WORLD_SAVE
		);
		MinecraftClientEvents.LOAD_WORLD_SAVE.invoker().accept(
			MinecraftAccess.INSTANCE,
			MinecraftAccess.WORLD_SAVE
		);
	}

	@Unique
	private void onPrepareSpawn() {
		MinecraftClientEvents.PREPARE_SPAWN_REGION.invoker().accept(
			MinecraftAccess.INSTANCE,
			MinecraftAccess.WORLD_SAVE
		);
	}

	@Unique
	private void onFinalizeSpawn() {
		MinecraftClientEvents.FINALIZE_SPAWN_REGION.invoker().accept(
			MinecraftAccess.INSTANCE,
			MinecraftAccess.WORLD_SAVE
		);
	}

	@Unique
	private void onStopWorld() {
		MinecraftClientEvents.STOP_WORLD_SAVE.invoker().accept(
			MinecraftAccess.INSTANCE,
			MinecraftAccess.WORLD_SAVE
		);
		InternalClientEvents.STOP_WORLD.invoker().accept(
			MinecraftAccess.INSTANCE,
			MinecraftAccess.WORLD_SAVE
		);
	}

	@Unique
	private void onCloseWorld() {
		MinecraftClientEvents.CLOSE_WORLD_SAVE.invoker().accept(
			MinecraftAccess.INSTANCE,
			MinecraftAccess.WORLD_SAVE
		);
		InternalClientEvents.CLOSE_WORLD.invoker().accept(
			MinecraftAccess.INSTANCE,
			MinecraftAccess.WORLD_SAVE
		);

		MinecraftAccess.WORLD_SAVE = null;
	}
}

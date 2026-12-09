package net.ornithemc.osl.lifecycle.impl.mixin.common;

import java.io.File;

import org.objectweb.asm.Opcodes;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.GameSide;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.lifecycle.api.WorldEvents;
import net.ornithemc.osl.lifecycle.api.world.WorldData;
import net.ornithemc.osl.lifecycle.api.world.WorldExtension;
import net.ornithemc.osl.lifecycle.impl.GameInstance;
import net.ornithemc.osl.lifecycle.impl.client.MinecraftAccess;
import net.ornithemc.osl.lifecycle.impl.server.MinecraftServerAccess;
import net.ornithemc.osl.lifecycle.impl.world.SimpleWorldData;
import net.ornithemc.osl.lifecycle.impl.world.SimpleWorldSave;
import net.ornithemc.osl.lifecycle.impl.world.SimpleWorldStorage;
import net.ornithemc.osl.lifecycle.impl.world.WorldStorage;

@Conditional(minecraftVersion = @Version(value = ">=a1.0.5", gameSide = GameSide.CLIENT))
@Mixin(World.class)
public class WorldMixin implements WorldExtension {

	@Conditional(minecraftVersion = @Version(value = ">=a1.0.5", gameSide = GameSide.CLIENT))
	@Shadow
	private boolean isMultiplayer;
	@Shadow
	private File saveDir;

	@Unique
	private WorldStorage storage;
	@Unique
	private WorldData data;

	@Conditional(minecraftVersion = {
		@Version(value = "<a1.2.0", gameSide = GameSide.CLIENT),
		@Version(value = "<a0.2.2", gameSide = GameSide.SERVER)
	})
	@Inject(
		method = "<init>(Ljava/io/File;Ljava/lang/String;J)V",
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/world/World;isNew:Z",
			opcode = Opcodes.PUTFIELD,
			ordinal = 0
		)
	)
	private void osl$lifecycle$initStorage1(CallbackInfo ci, @Local long seed) {
		this.storage = () -> this.saveDir;
	}

	@Conditional(minecraftVersion = {
		@Version(value = ">=a1.2.0", gameSide = GameSide.CLIENT),
		@Version(value = ">=a0.2.2", gameSide = GameSide.SERVER)
	})
	@Inject(
		method = "<init>(Ljava/io/File;Ljava/lang/String;JLnet/minecraft/world/dimension/Dimension;)V",
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/world/World;isNew:Z",
			opcode = Opcodes.PUTFIELD,
			ordinal = 0
		)
	)
	private void osl$lifecycle$initStorage2(CallbackInfo ci, @Local long seed) {
		this.storage = () -> this.saveDir;
	}

	@Conditional(minecraftVersion = {
		@Version(value = "<a1.2.0", gameSide = GameSide.CLIENT),
		@Version(value = "<a0.2.2", gameSide = GameSide.SERVER)
	})
	@Inject(
		method = "<init>(Ljava/io/File;Ljava/lang/String;J)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/nbt/NbtCompound;getCompound(Ljava/lang/String;)Lnet/minecraft/nbt/NbtCompound;",
			ordinal = 0,
			shift = Shift.BY,
			by = 2 // after local store
		)
	)
	private void osl$lifecycle$setStorage1(CallbackInfo ci, @Local(ordinal = 1) NbtCompound nbt) {
		this.storage = new SimpleWorldStorage((World) (Object) this, nbt);
	}

	@Conditional(minecraftVersion = {
		@Version(value = ">=a1.2.0", gameSide = GameSide.CLIENT),
		@Version(value = ">=a0.2.2", gameSide = GameSide.SERVER)
	})
	@Inject(
		method = "<init>(Ljava/io/File;Ljava/lang/String;JLnet/minecraft/world/dimension/Dimension;)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/nbt/NbtCompound;getCompound(Ljava/lang/String;)Lnet/minecraft/nbt/NbtCompound;",
			ordinal = 0,
			shift = Shift.BY,
			by = 2 // after local store
		)
	)
	private void osl$lifecycle$setStorage2(CallbackInfo ci, @Local(ordinal = 1) NbtCompound nbt) {
		this.storage = new SimpleWorldStorage((World) (Object) this, nbt);
	}

	@Conditional(minecraftVersion = {
		@Version(value = "<a1.2.0", gameSide = GameSide.CLIENT),
		@Version(value = "<a0.2.2", gameSide = GameSide.SERVER)
	})
	@Inject(
		method = "<init>(Ljava/io/File;Ljava/lang/String;J)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/World;createChunkCache(Ljava/io/File;)Lnet/minecraft/world/chunk/ChunkSource;"
		)
	)
	private void osl$lifecycle$getWorldData1(CallbackInfo ci, @Local long seed) {
		GameInstance.get().osl$lifecycle$preWorldLoad((World) (Object) this, seed, this.storage);

		this.storage = null;
		this.data = GameInstance.SERVER ? MinecraftServerAccess.WORLD_SAVE.data() : MinecraftAccess.WORLD_SAVE.data();
	}

	@Conditional(minecraftVersion = {
		@Version(value = ">=a1.2.0", gameSide = GameSide.CLIENT),
		@Version(value = ">=a0.2.2", gameSide = GameSide.SERVER)
	})
	@Inject(
		method = "<init>(Ljava/io/File;Ljava/lang/String;JLnet/minecraft/world/dimension/Dimension;)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/dimension/Dimension;init(Lnet/minecraft/world/World;)V"
		)
	)
	private void osl$lifecycle$getWorldData2(CallbackInfo ci, @Local long seed) {
		GameInstance.get().osl$lifecycle$preWorldLoad((World) (Object) this, seed, this.storage);

		this.storage = null;
		this.data = GameInstance.SERVER ? MinecraftServerAccess.WORLD_SAVE.data() : MinecraftAccess.WORLD_SAVE.data();
	}

	@Conditional(minecraftVersion = @Version(">=a1.2.0"), gameSide = GameSide.CLIENT)
	@Inject(
		method = "<init>(Lnet/minecraft/world/World;Lnet/minecraft/world/dimension/Dimension;)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/dimension/Dimension;init(Lnet/minecraft/world/World;)V"
		)
	)
	private void osl$lifecycle$changeWorld(CallbackInfo ci, @Local World world) {
		this.data = world.getData();
		((SimpleWorldData) this.data).setWorld((World) (Object) this);
	}

	@Inject(
		method = "saveData",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/nbt/NbtCompound;<init>()V",
			ordinal = 0,
			shift = Shift.BY,
			by = 2 // after local store
		)
	)
	private void osl$lifecycle$saveData(CallbackInfo ci, @Local NbtCompound nbt) {
		((SimpleWorldData) this.data).writeExtraNbt(nbt);
	}

	@Conditional(minecraftVersion = @Version(value = ">=a1.0.5", gameSide = GameSide.CLIENT))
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

	@Conditional(minecraftVersion = @Version(value = ">=a1.0.5", gameSide = GameSide.CLIENT))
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

	@Override
	public WorldData getData() {
		return this.data;
	}
}

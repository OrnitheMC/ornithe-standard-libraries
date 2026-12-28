package net.ornithemc.osl.resource.loader.impl.mixin.common;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.GameSide;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.executors.api.MainThreadExecutor;
import net.ornithemc.osl.lifecycle.api.world.WorldSave;
import net.ornithemc.osl.resource.loader.api.resource.manager.ReloadableResourceManager;
import net.ornithemc.osl.resource.loader.api.server.MinecraftServerExtension;
import net.ornithemc.osl.resource.loader.impl.DataPackServer;
import net.ornithemc.osl.resource.loader.impl.ServerResourceManager;

@Conditional(minecraftVersion = @Version(
	value = ">=12w18a",
	gameSide = GameSide.CLIENT
))
@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin implements MainThreadExecutor, MinecraftServerExtension, DataPackServer {

	@Shadow
	private ServerWorld[] worlds;

	@Unique
	private ServerResourceManager resourceManager;

	@Inject(
		method = "<init>*",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$resource_loader$initDataPacks(CallbackInfo ci) {
		this.resourceManager = new ServerResourceManager(this);
	}

	@Override
	public void reloadResources() {
		if (this.isRunningOnSameThread()) {
			this.resourceManager.reloadDataPacks(this.worlds[0].getData());
		} else {
			this.execute(this::reloadResources);
		}
	}

	@Override
	public void initDataPacks(WorldSave world) {
		this.resourceManager.loadDataPacks(world);
	}

	@Override
	public void registerDataReloaders(ReloadableResourceManager resourceManager) {
	}
}

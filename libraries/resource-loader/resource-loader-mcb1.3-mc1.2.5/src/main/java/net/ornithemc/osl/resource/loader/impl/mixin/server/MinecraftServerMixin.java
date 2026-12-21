package net.ornithemc.osl.resource.loader.impl.mixin.server;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.core.impl.util.MinecraftVersion;
import net.ornithemc.osl.executors.api.MainThreadExecutor;
import net.ornithemc.osl.lifecycle.api.world.WorldSave;
import net.ornithemc.osl.resource.loader.api.resource.manager.ReloadableResourceManager;
import net.ornithemc.osl.resource.loader.api.server.MinecraftServerExtension;
import net.ornithemc.osl.resource.loader.impl.DataPackServer;
import net.ornithemc.osl.resource.loader.impl.ServerResourceManager;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin implements MainThreadExecutor, MinecraftServerExtension, DataPackServer {

	private static final boolean MULTIPLE_DIMENSIONS_SUPPORTED = MinecraftVersion.resolve().compareTo("b1.5_02") > 0;

	@Conditional(minecraftVersion = @Version("<=b1.5_02"))
	@Shadow
	private ServerWorld f_58488472;
	@Conditional(minecraftVersion = @Version(">b1.5_02"))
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
			this.resourceManager.reloadDataPacks(MULTIPLE_DIMENSIONS_SUPPORTED ? this.worlds[0].getData() : this.f_58488472.getData());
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

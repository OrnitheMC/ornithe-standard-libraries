package net.ornithemc.osl.resource.loader.impl;

import net.ornithemc.osl.crashreports.impl.crash.CrashReportPopulatorImpl;
import net.ornithemc.osl.lifecycle.api.world.WorldSave;
import net.ornithemc.osl.resource.loader.api.resource.manager.ReloadableResourceManager;

public interface DataPackServer extends CrashReportPopulatorImpl {

	default void initDataPacks(WorldSave world) {
		throw new AbstractMethodError();
	}

	default void registerDataReloaders(ReloadableResourceManager resourceManager) {
		throw new AbstractMethodError();
	}
}

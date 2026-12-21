package net.ornithemc.osl.config.impl;

import net.ornithemc.osl.config.api.ConfigScope;
import net.ornithemc.osl.config.api.LoadingPhase;
import net.ornithemc.osl.lifecycle.api.server.MinecraftServerEvents;

public final class ConfigInit {

	public static void init() {
		MinecraftServerEvents.LOAD_WORLD_SAVE.register((server, world) -> {
			ConfigManagerImpl.setUp(ConfigScope.WORLD, world.directory());
			ConfigManagerImpl.load(ConfigScope.WORLD, LoadingPhase.START);
		});
		MinecraftServerEvents.FINALIZE_SPAWN_REGION.register((server, world) -> {
			ConfigManagerImpl.load(ConfigScope.WORLD, LoadingPhase.READY);
		});
		MinecraftServerEvents.STOP_WORLD_SAVE.register((server, world) -> {
			ConfigManagerImpl.unload(ConfigScope.WORLD);
			ConfigManagerImpl.destroy(ConfigScope.WORLD);
		});
	}
}

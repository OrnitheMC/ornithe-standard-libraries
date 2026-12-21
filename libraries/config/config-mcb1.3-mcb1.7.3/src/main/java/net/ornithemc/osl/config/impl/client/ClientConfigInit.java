package net.ornithemc.osl.config.impl.client;

import net.minecraft.client.Minecraft;

import net.ornithemc.osl.config.api.ConfigScope;
import net.ornithemc.osl.config.api.LoadingPhase;
import net.ornithemc.osl.config.impl.ConfigManagerImpl;
import net.ornithemc.osl.lifecycle.api.client.MinecraftClientEvents;

public class ClientConfigInit {

	public static void initClient() {
		MinecraftClientEvents.START.register(minecraft -> {
			ConfigManagerImpl.setUp(ConfigScope.GLOBAL, Minecraft.getWorkingDirectory().toPath());
			ConfigManagerImpl.load(ConfigScope.GLOBAL, LoadingPhase.START);
		});
		MinecraftClientEvents.READY.register(minecraft -> {
			ConfigManagerImpl.load(ConfigScope.GLOBAL, LoadingPhase.READY);
		});
		MinecraftClientEvents.STOP.register(minecraft -> {
			ConfigManagerImpl.unload(ConfigScope.GLOBAL);
			ConfigManagerImpl.destroy(ConfigScope.GLOBAL);
		});

		MinecraftClientEvents.LOAD_WORLD_SAVE.register((minecraft, world) -> {
			ConfigManagerImpl.setUp(ConfigScope.WORLD, world.directory());
			ConfigManagerImpl.load(ConfigScope.WORLD, LoadingPhase.START);
		});
		MinecraftClientEvents.FINALIZE_SPAWN_REGION.register((minecraft, world) -> {
			ConfigManagerImpl.load(ConfigScope.WORLD, LoadingPhase.READY);
		});
		MinecraftClientEvents.STOP_WORLD_SAVE.register((minecraft, world) -> {
			ConfigManagerImpl.unload(ConfigScope.WORLD);
			ConfigManagerImpl.destroy(ConfigScope.WORLD);
		});
	}
}

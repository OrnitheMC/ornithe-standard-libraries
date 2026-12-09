package net.ornithemc.osl.lifecycle.impl.server;

import net.minecraft.server.MinecraftServer;

import net.ornithemc.osl.lifecycle.api.world.WorldSave;

public class MinecraftServerAccess {

	public static MinecraftServer INSTANCE;
	public static WorldSave WORLD_SAVE;

	public static MinecraftServer getInstance() {
		if (INSTANCE == null) {
			throw new IllegalStateException("no MinecraftServer instance available right now");
		}

		return INSTANCE;
	}
}

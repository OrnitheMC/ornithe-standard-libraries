package net.ornithemc.osl.lifecycle.impl.client;

import net.minecraft.client.Minecraft;

import net.ornithemc.osl.lifecycle.api.world.WorldSave;

public class MinecraftAccess {

	public static Minecraft INSTANCE;
	public static WorldSave WORLD_SAVE;

	public static Minecraft getInstance() {
		if (INSTANCE == null) {
			throw new IllegalStateException("no Minecraft instance available right now");
		}

		return INSTANCE;
	}
}

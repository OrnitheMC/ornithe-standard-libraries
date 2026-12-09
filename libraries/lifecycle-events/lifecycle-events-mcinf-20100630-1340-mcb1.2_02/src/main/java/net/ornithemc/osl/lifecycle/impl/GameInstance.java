package net.ornithemc.osl.lifecycle.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.world.World;

import net.ornithemc.osl.lifecycle.impl.client.MinecraftAccess;
import net.ornithemc.osl.lifecycle.impl.server.MinecraftServerAccess;
import net.ornithemc.osl.lifecycle.impl.world.WorldStorage;

public interface GameInstance {

	boolean SERVER = FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER;

	static GameInstance get() {
		return SERVER ? (GameInstance) MinecraftServerAccess.INSTANCE : (GameInstance) MinecraftAccess.INSTANCE;
	}

	void osl$lifecycle$preWorldLoad(World world, long seed, WorldStorage storage);

}

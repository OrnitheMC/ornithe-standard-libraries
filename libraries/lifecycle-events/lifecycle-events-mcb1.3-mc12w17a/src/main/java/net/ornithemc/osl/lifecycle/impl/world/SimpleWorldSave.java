package net.ornithemc.osl.lifecycle.impl.world;

import java.nio.file.Path;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.world.WorldData;

import net.ornithemc.osl.lifecycle.api.world.WorldSave;

public class SimpleWorldSave implements WorldSave {

	public static final boolean SERVER = FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER;

	private final StorageAccess storage;
	private final WorldData data;

	public SimpleWorldSave(StorageAccess storage, WorldData data) {
		this.storage = storage;
		this.data = data;
	}

	@Override
	public String name() {
		return this.data.getName();
	}

	@Override
	public Path directory() {
		return this.storage.getDirectory().toPath();
	}

	@Override
	public WorldData data() {
		return this.data;
	}

	@Override
	public boolean isServer() {
		return SERVER;
	}
}

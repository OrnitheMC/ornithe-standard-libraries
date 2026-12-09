package net.ornithemc.osl.lifecycle.impl.world;

import java.nio.file.Path;

import net.ornithemc.osl.core.impl.util.MinecraftVersion;
import net.ornithemc.osl.lifecycle.api.world.WorldData;
import net.ornithemc.osl.lifecycle.api.world.WorldSave;
import net.ornithemc.osl.lifecycle.impl.GameInstance;

public class SimpleWorldSave implements WorldSave {

	public static final boolean DIMENSIONS = MinecraftVersion.resolve().compareTo(GameInstance.SERVER ? "a0.2.2" : "a1.2.0") >= 0;;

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
		return GameInstance.SERVER;
	}
}

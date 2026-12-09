package net.ornithemc.osl.resource.loader.impl;

import net.ornithemc.osl.core.impl.util.MinecraftVersion;
import net.ornithemc.osl.lifecycle.api.server.MinecraftServerEvents;

public class ResourceLoaderInit {

	private static final boolean WORLDS_RUN_LOCALLY = MinecraftVersion.resolve().compareTo("12w18a") < 0;

	public static void init() {
		if (WORLDS_RUN_LOCALLY) {
			MinecraftServerEvents.LOAD_WORLD_SAVE.register(DataPackServer::initDataPacks);
		}
	}

	public static void initClient() {
	}

	public static void initServer() {
		if (!WORLDS_RUN_LOCALLY) {
			MinecraftServerEvents.LOAD_WORLD_SAVE.register(DataPackServer::initDataPacks);
		}
	}
}

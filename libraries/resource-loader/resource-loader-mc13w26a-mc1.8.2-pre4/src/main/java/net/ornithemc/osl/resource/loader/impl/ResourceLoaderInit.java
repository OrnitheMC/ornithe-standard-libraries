package net.ornithemc.osl.resource.loader.impl;

import net.ornithemc.osl.lifecycle.api.server.MinecraftServerEvents;

public class ResourceLoaderInit {

	public static void init() {
		MinecraftServerEvents.LOAD_WORLD_SAVE.register(DataPackServer::initDataPacks);
	}

	public static void initClient() {
	}

	public static void initServer() {
	}
}

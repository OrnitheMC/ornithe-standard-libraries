package net.ornithemc.osl.resource.loader.impl;

import net.ornithemc.osl.lifecycle.api.client.MinecraftClientEvents;
import net.ornithemc.osl.lifecycle.api.server.MinecraftServerEvents;

public class ResourceLoaderInit {

	public static void init() {
	}

	public static void initClient() {
		MinecraftClientEvents.LOAD_WORLD_SAVE.register(DataPackServer::initDataPacks);
	}

	public static void initServer() {
		MinecraftServerEvents.LOAD_WORLD_SAVE.register(DataPackServer::initDataPacks);
	}
}

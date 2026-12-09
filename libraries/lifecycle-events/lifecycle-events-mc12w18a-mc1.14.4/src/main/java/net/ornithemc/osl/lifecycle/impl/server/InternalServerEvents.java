package net.ornithemc.osl.lifecycle.impl.server;

import java.util.function.BiConsumer;

import net.minecraft.server.MinecraftServer;
import net.ornithemc.osl.core.api.events.Event;
import net.ornithemc.osl.lifecycle.api.server.MinecraftServerEvents;
import net.ornithemc.osl.lifecycle.api.world.WorldSave;

public final class InternalServerEvents {

	/**
	 * fired <i>before</i> {@linkplain MinecraftServerEvents#LOAD_WORLD_SAVE}
	 */
	public static final Event<BiConsumer<MinecraftServer, WorldSave>> OPEN_WORLD = Event.biConsumer();
	/**
	 * fired <i>after</i> {@linkplain MinecraftServerEvents#STOP_WORLD_SAVE}
	 */
	public static final Event<BiConsumer<MinecraftServer, WorldSave>> STOP_WORLD = Event.biConsumer();
	/**
	 * fired <i>after</i> {@linkplain MinecraftServerEvents#CLOSE_WORLD_SAVE}
	 */
	public static final Event<BiConsumer<MinecraftServer, WorldSave>> CLOSE_WORLD = Event.biConsumer();

}

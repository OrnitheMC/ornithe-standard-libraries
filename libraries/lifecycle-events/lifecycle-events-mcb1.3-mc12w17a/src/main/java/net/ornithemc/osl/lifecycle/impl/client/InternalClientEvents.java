package net.ornithemc.osl.lifecycle.impl.client;

import java.util.function.BiConsumer;

import net.minecraft.client.Minecraft;

import net.ornithemc.osl.core.api.events.Event;
import net.ornithemc.osl.lifecycle.api.client.MinecraftClientEvents;
import net.ornithemc.osl.lifecycle.api.world.WorldSave;

public final class InternalClientEvents {

	/**
	 * fired <i>before</i> {@linkplain MinecraftClientEvents#LOAD_WORLD_SAVE}
	 */
	public static final Event<BiConsumer<Minecraft, WorldSave>> OPEN_WORLD = Event.biConsumer();
	/**
	 * fired <i>after</i> {@linkplain MinecraftClientEvents#STOP_WORLD_SAVE}
	 */
	public static final Event<BiConsumer<Minecraft, WorldSave>> STOP_WORLD = Event.biConsumer();
	/**
	 * fired <i>after</i> {@linkplain MinecraftClientEvents#CLOSE_WORLD_SAVE}
	 */
	public static final Event<BiConsumer<Minecraft, WorldSave>> CLOSE_WORLD = Event.biConsumer();

}

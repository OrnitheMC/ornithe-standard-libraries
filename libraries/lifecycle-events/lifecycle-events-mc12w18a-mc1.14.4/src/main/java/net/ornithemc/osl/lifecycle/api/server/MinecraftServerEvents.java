package net.ornithemc.osl.lifecycle.api.server;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

import net.minecraft.server.MinecraftServer;

import net.ornithemc.osl.core.api.events.Event;
import net.ornithemc.osl.lifecycle.api.world.WorldSave;

/**
 * Events to track the lifecycle of the Minecraft server.
 * These events do not distinguish between integrated servers
 * of single-player worlds and dedicated servers.
 */
public class MinecraftServerEvents {

	/**
	 * This event is invoked upon server start-up, before the server is initialized.
	 * 
	 * <p>
	 * Callbacks to this event should be registered in your mod's entrypoint,
	 * and can be done as follows:
	 * 
	 * <pre>
	 * {@code
	 * MinecraftServerEvents.START.register(server -> {
	 * 	...
	 * });
	 * }
	 * </pre>
	 */
	public static final Event<Consumer<MinecraftServer>> START = Event.consumer();
	/**
	 * This event is invoked upon server start-up, after the server is initialized.
	 * 
	 * <p>
	 * Callbacks to this event should be registered in your mod's entrypoint,
	 * and can be done as follows:
	 * 
	 * <pre>
	 * {@code
	 * MinecraftServerEvents.READY.register(server -> {
	 * 	...
	 * });
	 * }
	 * </pre>
	 */
	public static final Event<Consumer<MinecraftServer>> READY = Event.consumer();
	/**
	 * This event is invoked upon server shut-down.
	 * 
	 * <p>
	 * Callbacks to this event should be registered in your mod's entrypoint,
	 * and can be done as follows:
	 * 
	 * <pre>
	 * {@code
	 * MinecraftServerEvents.STOP.register(server -> {
	 * 	...
	 * });
	 * }
	 * </pre>
	 */
	public static final Event<Consumer<MinecraftServer>> STOP = Event.consumer();
	/**
	 * This event is invoked after server shut-down.
	 * 
	 * <p>
	 * Callbacks to this event should be registered in your mod's entrypoint,
	 * and can be done as follows:
	 * 
	 * <pre>
	 * {@code
	 * MinecraftServerEvents.CLOSE.register(server -> {
	 * 	...
	 * });
	 * }
	 * </pre>
	 */
	public static final Event<Consumer<MinecraftServer>> CLOSE = Event.consumer();

	/**
	 * This event is invoked each tick, before the server ticks.
	 * 
	 * <p>
	 * Callbacks to this event should be registered in your mod's entrypoint,
	 * and can be done as follows:
	 * 
	 * <pre>
	 * {@code
	 * MinecraftServerEvents.TICK_START.register(server -> {
	 * 	...
	 * });
	 * }
	 * </pre>
	 */
	public static final Event<Consumer<MinecraftServer>> TICK_START = Event.consumer();
	/**
	 * This event is invoked each tick, after the server ticks.
	 * 
	 * <p>
	 * Callbacks to this event should be registered in your mod's entrypoint,
	 * and can be done as follows:
	 * 
	 * <pre>
	 * {@code
	 * MinecraftServerEvents.TICK_END.register(server -> {
	 * 	...
	 * });
	 * }
	 * </pre>
	 */
	public static final Event<Consumer<MinecraftServer>> TICK_END = Event.consumer();

	/**
	 * This event is invoked before the world save is loaded.
	 * 
	 * <p>
	 * Callbacks to this event should be registered in your mod's entrypoint,
	 * and can be done as follows:
	 * 
	 * <pre>
	 * {@code
	 * MinecraftServerEvents.LOAD_WORLD.register(server -> {
	 * 	...
	 * });
	 * }
	 * </pre>
	 * 
	 * @deprecated use {@linkplain #LOAD_WORLD_SAVE} instead.
	 */
	@Deprecated
	public static final Event<Consumer<MinecraftServer>> LOAD_WORLD = Event.consumer();
	/**
	 * This event is invoked after the world save is loaded, but before the
	 * spawn region has been loaded.
	 * 
	 * <p>
	 * Callbacks to this event should be registered in your mod's entrypoint,
	 * and can be done as follows:
	 * 
	 * <pre>
	 * {@code
	 * MinecraftServerEvents.PREPARE_WORLD.register(server -> {
	 * 	...
	 * });
	 * }
	 * </pre>
	 * 
	 * @deprecated use {@linkplain #PREPARE_SPAWN_REGION} instead.
	 */
	@Deprecated
	public static final Event<Consumer<MinecraftServer>> PREPARE_WORLD = Event.consumer();
	/**
	 * This event is invoked after the world save is loaded, after the
	 * spawn region has been loaded.
	 * 
	 * <p>
	 * Callbacks to this event should be registered in your mod's entrypoint,
	 * and can be done as follows:
	 * 
	 * <pre>
	 * {@code
	 * MinecraftServerEvents.READY_WORLD.register(server -> {
	 * 	...
	 * });
	 * }
	 * </pre>
	 * 
	 * @deprecated use {@linkplain #FINALIZE_SPAWN_REGION} instead.
	 */
	@Deprecated
	public static final Event<Consumer<MinecraftServer>> READY_WORLD = Event.consumer();

	/**
	 * This event is invoked on server start-up, before the worlds are created.
	 * Conversion from old world formats and reading of world data happens
	 * before this event.
	 * 
	 * <p>
	 * Callbacks to this event should be registered in your mod's entrypoint,
	 * and can be done as follows:
	 * 
	 * <pre>
	 * {@code
	 * MinecraftServerEvents.LOAD_WORLD_SAVE.register((server, world) -> {
	 * 	...
	 * });
	 * }
	 * </pre>
	 */
	public static final Event<BiConsumer<MinecraftServer, WorldSave>> LOAD_WORLD_SAVE = Event.biConsumer();
	/**
	 * This event is invoked on server start-up, before the spawn region is
	 * loaded. Worlds are created and initialized before this event, but no
	 * chunks are loaded yet.
	 * 
	 * <p>
	 * Callbacks to this event should be registered in your mod's entrypoint,
	 * and can be done as follows:
	 * 
	 * <pre>
	 * {@code
	 * MinecraftServerEvents.PREPARE_SPAWN_REGION.register((server, world) -> {
	 * 	...
	 * });
	 * }
	 * </pre>
	 */
	public static final Event<BiConsumer<MinecraftServer, WorldSave>> PREPARE_SPAWN_REGION = Event.biConsumer();
	/**
	 * This event is invoked on server start-up, after the spawn region is
	 * loaded, just before any players can join the world.
	 * 
	 * <p>
	 * Callbacks to this event should be registered in your mod's entrypoint,
	 * and can be done as follows:
	 * 
	 * <pre>
	 * {@code
	 * MinecraftServerEvents.FINALIZE_SPAWN_REGION.register((minecraft, world) -> {
	 * 	...
	 * });
	 * }
	 * </pre>
	 */
	public static final Event<BiConsumer<MinecraftServer, WorldSave>> FINALIZE_SPAWN_REGION = Event.biConsumer();
	/**
	 * This event is invoked on server shutdown, before the worlds are saved.
	 * 
	 * <p>
	 * Callbacks to this event should be registered in your mod's entrypoint,
	 * and can be done as follows:
	 * 
	 * <pre>
	 * {@code
	 * MinecraftServerEvents.STOP_WORLD_SAVE.register((server, world) -> {
	 * 	...
	 * });
	 * }
	 * </pre>
	 */
	public static final Event<BiConsumer<MinecraftServer, WorldSave>> STOP_WORLD_SAVE = Event.biConsumer();
	/**
	 * This event is invoked after server shutdown.
	 * 
	 * <p>
	 * Callbacks to this event should be registered in your mod's entrypoint,
	 * and can be done as follows:
	 * 
	 * <pre>
	 * {@code
	 * MinecraftServerEvents.CLOSE_WORLD_SAVE.register((server, world) -> {
	 * 	...
	 * });
	 * }
	 * </pre>
	 */
	public static final Event<BiConsumer<MinecraftServer, WorldSave>> CLOSE_WORLD_SAVE = Event.biConsumer();

}

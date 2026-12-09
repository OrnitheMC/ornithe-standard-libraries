package net.ornithemc.osl.lifecycle.api.client;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

import net.minecraft.client.Minecraft;

import net.ornithemc.osl.core.api.events.Event;
import net.ornithemc.osl.lifecycle.api.world.WorldSave;

/**
 * Events to track the lifecycle of the Minecraft client.
 */
public class MinecraftClientEvents {

	/**
	 * This event is invoked upon game start-up, before the client is initialized.
	 * 
	 * <p>
	 * Callbacks to this event should be registered in your mod's entrypoint,
	 * and can be done as follows:
	 * 
	 * <pre>
	 * {@code
	 * MinecraftClientEvents.START.register(minecraft -> {
	 * 	...
	 * });
	 * }
	 * </pre>
	 */
	public static final Event<Consumer<Minecraft>> START = Event.consumer();
	/**
	 * This event is invoked upon game start-up, after the client is initialized.
	 * 
	 * <p>
	 * Callbacks to this event should be registered in your mod's entrypoint,
	 * and can be done as follows:
	 * 
	 * <pre>
	 * {@code
	 * MinecraftClientEvents.READY.register(minecraft -> {
	 * 	...
	 * });
	 * }
	 * </pre>
	 */
	public static final Event<Consumer<Minecraft>> READY = Event.consumer();
	/**
	 * This event is invoked upon game shut-down.
	 * 
	 * <p>
	 * Callbacks to this event should be registered in your mod's entrypoint,
	 * and can be done as follows:
	 * 
	 * <pre>
	 * {@code
	 * MinecraftClientEvents.STOP.register(minecraft -> {
	 * 	...
	 * });
	 * }
	 * </pre>
	 */
	public static final Event<Consumer<Minecraft>> STOP = Event.consumer();
	/**
	 * This event is invoked after game shut-down.
	 * 
	 * <p>
	 * Callbacks to this event should be registered in your mod's entrypoint,
	 * and can be done as follows:
	 * 
	 * <pre>
	 * {@code
	 * MinecraftClientEvents.CLOSE.register(minecraft -> {
	 * 	...
	 * });
	 * }
	 * </pre>
	 */
	public static final Event<Consumer<Minecraft>> CLOSE = Event.consumer();

	/**
	 * This event is invoked each tick, before the client ticks.
	 * 
	 * <p>
	 * Callbacks to this event should be registered in your mod's entrypoint,
	 * and can be done as follows:
	 * 
	 * <pre>
	 * {@code
	 * MinecraftClientEvents.TICK_START.register(minecraft -> {
	 * 	...
	 * });
	 * }
	 * </pre>
	 */
	public static final Event<Consumer<Minecraft>> TICK_START = Event.consumer();
	/**
	 * This event is invoked each tick, after the client ticks.
	 * 
	 * <p>
	 * Callbacks to this event should be registered in your mod's entrypoint,
	 * and can be done as follows:
	 * 
	 * <pre>
	 * {@code
	 * MinecraftClientEvents.TICK_END.register(minecraft -> {
	 * 	...
	 * });
	 * }
	 * </pre>
	 */
	public static final Event<Consumer<Minecraft>> TICK_END = Event.consumer();

	/**
	 * This event is invoked before the world save is loaded.
	 * 
	 * <p>
	 * Callbacks to this event should be registered in your mod's entrypoint,
	 * and can be done as follows:
	 * 
	 * <pre>
	 * {@code
	 * MinecraftClientEvents.LOAD_WORLD.register(server -> {
	 * 	...
	 * });
	 * }
	 * </pre>
	 * 
	 * @deprecated use {@linkplain #LOAD_WORLD_SAVE} instead.
	 */
	@Deprecated
	public static final Event<Consumer<Minecraft>> LOAD_WORLD = Event.consumer();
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
	 * MinecraftClientEvents.PREPARE_WORLD.register(server -> {
	 * 	...
	 * });
	 * }
	 * </pre>
	 * 
	 * @deprecated use {@linkplain #PREPARE_SPAWN_REGION} instead.
	 */
	@Deprecated
	public static final Event<Consumer<Minecraft>> PREPARE_WORLD = Event.consumer();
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
	 * MinecraftClientEvents.READY_WORLD.register(server -> {
	 * 	...
	 * });
	 * }
	 * </pre>
	 * 
	 * @deprecated use {@linkplain #FINALIZE_SPAWN_REGION} instead.
	 */
	@Deprecated
	public static final Event<Consumer<Minecraft>> READY_WORLD = Event.consumer();

	/**
	 * This event is invoked when a singleplayer game is started, before the
	 * worlds are created. Conversion from old world formats and reading of
	 * world data happens before this event.
	 * 
	 * <p>
	 * Callbacks to this event should be registered in your mod's entrypoint,
	 * and can be done as follows:
	 * 
	 * <pre>
	 * {@code
	 * MinecraftClientEvents.LOAD_WORLD_SAVE.register((minecraft, world) -> {
	 * 	...
	 * });
	 * }
	 * </pre>
	 */
	public static final Event<BiConsumer<Minecraft, WorldSave>> LOAD_WORLD_SAVE = Event.biConsumer();
	/**
	 * This event is invoked when a singleplayer game is started, before the
	 * spawn region is loaded. The world is created and initialized before this
	 * event, but no chunks are loaded yet.
	 * 
	 * <p>
	 * Callbacks to this event should be registered in your mod's entrypoint,
	 * and can be done as follows:
	 * 
	 * <pre>
	 * {@code
	 * MinecraftClientEvents.PREPARE_SPAWN_REGION.register((minecraft, world) -> {
	 * 	...
	 * });
	 * }
	 * </pre>
	 */
	public static final Event<BiConsumer<Minecraft, WorldSave>> PREPARE_SPAWN_REGION = Event.biConsumer();
	/**
	 * This event is invoked when a singleplayer game is started, after the
	 * spawn region is loaded, just before the player joins the world.
	 * 
	 * <p>
	 * Callbacks to this event should be registered in your mod's entrypoint,
	 * and can be done as follows:
	 * 
	 * <pre>
	 * {@code
	 * MinecraftClientEvents.FINALIZE_SPAWN_REGION.register((minecraft, world) -> {
	 * 	...
	 * });
	 * }
	 * </pre>
	 */
	public static final Event<BiConsumer<Minecraft, WorldSave>> FINALIZE_SPAWN_REGION = Event.biConsumer();
	/**
	 * This event is invoked when a singleplayer game is closed, before the
	 * worlds are saved.
	 * 
	 * <p>
	 * Callbacks to this event should be registered in your mod's entrypoint,
	 * and can be done as follows:
	 * 
	 * <pre>
	 * {@code
	 * MinecraftClientEvents.STOP_WORLD_SAVE.register((minecraft, world) -> {
	 * 	...
	 * });
	 * }
	 * </pre>
	 */
	public static final Event<BiConsumer<Minecraft, WorldSave>> STOP_WORLD_SAVE = Event.biConsumer();
	/**
	 * This event is invoked when a singleplayer game is closed, after the
	 * worlds are saved.
	 * 
	 * <p>
	 * Callbacks to this event should be registered in your mod's entrypoint,
	 * and can be done as follows:
	 * 
	 * <pre>
	 * {@code
	 * MinecraftClientEvents.CLOSE_WORLD_SAVE.register((minecraft, world) -> {
	 * 	...
	 * });
	 * }
	 * </pre>
	 */
	public static final Event<BiConsumer<Minecraft, WorldSave>> CLOSE_WORLD_SAVE = Event.biConsumer();

}

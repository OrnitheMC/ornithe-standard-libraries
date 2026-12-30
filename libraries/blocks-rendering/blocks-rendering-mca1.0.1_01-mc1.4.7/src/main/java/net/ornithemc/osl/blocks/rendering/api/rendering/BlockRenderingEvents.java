package net.ornithemc.osl.blocks.rendering.api.rendering;

import net.ornithemc.osl.core.api.events.Event;

public final class BlockRenderingEvents {

	/**
	 * This event is invoked upon game start-up, after Vanilla block registration is finished.
	 * 
	 * <p>
	 * Custom block renderer registration should be done in a listener of this event.
	 * Helper methods for registering block renderers can be found in the {@linkplain
	 * BlockModelRendererRegistry} class.
	 * 
	 * <p>
	 * Listeners to this event should be registered in your mod's entrypoint,
	 * and can be done as follows:
	 * 
	 * <pre>
	 * {@code
	 * BlockRenderingEvents.REGISTER_BLOCK_RENDERERS.register(() -> {
	 * 	BlockRendererRegistry.register(ExampleBlocks.COOKIE, new CookieBlockRenderer());
	 * });
	 * }
	 * </pre>
	 * 
	 * @see BlockModelRendererRegistry
	 */
	public static final Event<Runnable> REGISTER_BLOCK_RENDERERS = Event.runnable();

}

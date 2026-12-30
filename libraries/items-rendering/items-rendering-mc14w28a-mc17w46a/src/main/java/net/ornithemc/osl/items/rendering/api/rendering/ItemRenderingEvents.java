package net.ornithemc.osl.items.rendering.api.rendering;

import java.util.function.Consumer;

import net.ornithemc.osl.core.api.events.Event;

public class ItemRenderingEvents {

	/**
	 * This event is invoked upon game start-up, after Vanilla block and item registration is finished.
	 * 
	 * <p>
	 * Custom item model registration should be done in a listener of this event.
	 * Helper methods for registering item modelscan be found in the {@linkplain
	 * ItemModelRegistry} class.
	 * 
	 * <p>
	 * Listeners to this event should be registered in your mod's entrypoint,
	 * and can be done as follows:
	 * 
	 * <pre>
	 * {@code
	 * ItemRenderingEvents.REGISTER_ITEM_MODELS.register(() -> {
	 * 	ItemModelRegistry.register(ExampleItems.COOKIE, NamespacedIdentifiers.from("example", "cookie"));
	 * });
	 * }
	 * </pre>
	 * 
	 * @see ItemModelRegistry
	 */
	public static final Event<Consumer<ItemModelRegistry>> REGISTER_ITEM_MODELS = Event.consumer();

}

package net.ornithemc.osl.items.impl;

import net.ornithemc.osl.core.impl.util.MinecraftVersion;
import net.ornithemc.osl.registries.api.RegistryEvents;

public final class ItemsInit {

	public static final boolean ITEM_STATS_PICKED_UP = MinecraftVersion.resolve().compareTo("15w33a") >= 0;
	public static final boolean ITEM_STATS_DROPPED = MinecraftVersion.resolve().compareTo("15w33a") >= 0;

	public static void init() {
		RegistryEvents.INIT_REGISTRIES.register(ItemRegistryImpl::init);
	}
}

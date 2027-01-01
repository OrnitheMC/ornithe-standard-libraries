package net.ornithemc.osl.items.impl;

import net.ornithemc.osl.core.impl.util.MinecraftVersion;
import net.ornithemc.osl.registries.api.RegistryEvents;

public final class ItemsInit {

	public static final boolean STATS_EXIST = MinecraftVersion.resolve().compareTo("b1.4") >= 0;
	public static final boolean RECIPES_OVERHAULED = MinecraftVersion.resolve().compareTo("b1.2") >= 0;
	public static final boolean SMELTING_XP_RECIPES = MinecraftVersion.resolve().compareTo("12w30d") >= 0;
	public static final boolean TEXTURE_ATLAS_OVERHAULED = MinecraftVersion.resolve().compareTo("13w02a") >= 0;
	public static final boolean LOOT_ENTRIES_EXIST = MinecraftVersion.resolve().compareTo("b1.8-pre1") >= 0;
	public static final boolean LOOT_ENTRY_USES_ITEM_STACK = MinecraftVersion.resolve().compareTo("12w50a") >= 0;
	public static final boolean VILLAGER_TRADE_OFFER_ARRAYS = MinecraftVersion.resolve().compareTo("12w21a") >= 0;
	public static final boolean BONUS_CHEST_IN_WORLD = MinecraftVersion.resolve().compareTo("12w16a") >= 0 && MinecraftVersion.resolve().compareTo("12w18a") < 0;
	public static final boolean BONUS_CHEST_IN_SERVER_WORLD = MinecraftVersion.resolve().compareTo("12w18a") >= 0;
	public static final boolean DUNGEON_LOOT_ENTRIES = MinecraftVersion.resolve().compareTo("13w18a") >= 0;
	public static final boolean VILLAGE_BLACKSMITH_LOOT_ENTRIES = MinecraftVersion.resolve().compareTo("12w01a") >= 0;
	public static final boolean STRONGHOLD_ALTAR_LOOT_ENTRIES = MinecraftVersion.resolve().compareTo("b1.9-pre4") >= 0;
	public static final boolean STRONGHOLD_LIBRARY_LOOT_ENTRIES = MinecraftVersion.resolve().compareTo("b1.8-pre1") >= 0;
	public static final boolean STRONGHOLD_STORE_ROOM_LOOT_ENTRIES = MinecraftVersion.resolve().compareTo("b1.8-pre1") >= 0;
	public static final boolean DESERT_TEMPLE_LOOT_ENTRIES = MinecraftVersion.resolve().compareTo("12w21a") >= 0;
	public static final boolean JUNGLE_TEMPLE_LOOT_ENTRIES = MinecraftVersion.resolve().compareTo("12w22a") >= 0;
	public static final boolean FORTRESS_LOOT_ENTRIES = MinecraftVersion.resolve().compareTo("13w18a") >= 0;
	public static final boolean MINESHAFT_LOOT_ENTRIES = MinecraftVersion.resolve().compareTo("b1.8-pre1") >= 0;
	public static final boolean TRANSLATION_KEY_EXISTS = MinecraftVersion.resolve().compareTo("13w02a") < 0;
	public static final boolean TRANSLATION_KEY_HAS_ITEM_PREFIX = MinecraftVersion.resolve().compareTo("13w02a") < 0;

	public static void init() {
		RegistryEvents.INIT_REGISTRIES.register(ItemRegistryImpl::init);
	}
}

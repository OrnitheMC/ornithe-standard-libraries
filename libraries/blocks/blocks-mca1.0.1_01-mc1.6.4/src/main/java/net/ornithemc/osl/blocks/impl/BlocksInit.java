package net.ornithemc.osl.blocks.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;

import net.ornithemc.osl.core.impl.util.MinecraftVersion;
import net.ornithemc.osl.registries.api.RegistryEvents;

public final class BlocksInit {

	public static final boolean CLIENT_SIDE = FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
	public static final boolean BLOCK_IS_SOLID_ARRAY = MinecraftVersion.resolve().compareTo("b1.5_02") <= 0;
	public static final boolean BLOCK_TICKS_RANDOMLY_ARRAY = MinecraftVersion.resolve().compareTo("12w06a") <= 0;
	public static final boolean BLOCK_USES_NEIGHROBR_LIGHT_NEW_ARRAY = MinecraftVersion.resolve().compareTo("12w40a") >= 0;
	public static final boolean BLOCK_USES_NEIGHROBR_LIGHT_OLD_ARRAY = MinecraftVersion.resolve().compareTo("b1.9-pre5") >= 0 && MinecraftVersion.resolve().compareTo("12w38b") <= 0;
	public static final boolean BLOCK_HAS_BLOCK_ENTITY_ARRAY = MinecraftVersion.resolve().compareTo(CLIENT_SIDE ? "a1.1.0" : "a0.2.0") >= 0 && MinecraftVersion.resolve().compareTo("12w06a") <= 0;
	public static final boolean BLOCK_UPDATE_CLIENTS_ARRAY = MinecraftVersion.resolve().compareTo("b1.6-tb3") >= 0 && MinecraftVersion.resolve().compareTo("1.4.7") <= 0;
	public static final boolean ENDERMEN_CAN_HOLD_BLOCKS = MinecraftVersion.resolve().compareTo("b1.8") >= 0;
	public static final boolean TRANSLATION_KEY_EXISTS = MinecraftVersion.resolve().compareTo("b1.0") >= 0;
	public static final boolean TRANSLATION_KEY_HAS_TILE_PREFIX = MinecraftVersion.resolve().compareTo("13w02a") < 0;
	public static final boolean BLOCK_IDS_BEYOND_255_SUPPORTED = MinecraftVersion.resolve().compareTo("12w07a") >= 0;

	public static void init() {
		RegistryEvents.INIT_REGISTRIES.register(BlockRegistryImpl::init);
	}
}

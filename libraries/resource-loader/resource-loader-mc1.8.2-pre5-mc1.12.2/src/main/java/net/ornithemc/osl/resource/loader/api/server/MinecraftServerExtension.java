package net.ornithemc.osl.resource.loader.api.server;

import net.minecraft.world.gen.loot.LootTableManager;

public interface MinecraftServerExtension {

	LootTableManager getLootTables();

	void reloadResources();

}

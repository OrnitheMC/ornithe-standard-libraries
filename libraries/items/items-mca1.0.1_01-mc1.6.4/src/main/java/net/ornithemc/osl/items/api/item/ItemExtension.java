package net.ornithemc.osl.items.api.item;

import net.minecraft.item.Item;

import net.ornithemc.osl.items.impl.ItemRegistryImpl;
import net.ornithemc.osl.registries.api.registry.Registry;

public interface ItemExtension {

	Registry<Item> REGISTRY = ItemRegistryImpl.REGISTRY;
	int AUTO_ASSIGN_ID = -172172;

	Item setKey(String key);

	String getTranslationKey();

}

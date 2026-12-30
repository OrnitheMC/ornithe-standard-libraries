package net.ornithemc.osl.items.rendering.api.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import net.minecraft.item.Item;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;

public interface ItemExtension {

	Item setSpriteName(String name);

	Item setSpriteName(NamespacedIdentifier name);

	@Environment(EnvType.CLIENT)
	String getSpriteName();

}

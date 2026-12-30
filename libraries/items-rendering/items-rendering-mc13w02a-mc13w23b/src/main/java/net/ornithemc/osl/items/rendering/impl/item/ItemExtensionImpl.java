package net.ornithemc.osl.items.rendering.impl.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import net.minecraft.item.Item;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.items.rendering.api.item.ItemExtension;

public interface ItemExtensionImpl extends ItemExtension {

	@Override
	default Item setSpriteName(String name) {
		return (Item) this;
	}

	@Override
	default Item setSpriteName(NamespacedIdentifier name) {
		return (Item) this;
	}

	@Override
	@Environment(EnvType.CLIENT)
	default String getSpriteName() {
		throw new AbstractMethodError();
	}
}

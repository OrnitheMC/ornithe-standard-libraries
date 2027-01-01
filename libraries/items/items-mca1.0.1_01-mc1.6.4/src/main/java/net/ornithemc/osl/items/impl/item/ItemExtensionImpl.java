package net.ornithemc.osl.items.impl.item;

import net.minecraft.item.Item;

import net.ornithemc.osl.items.api.item.ItemExtension;

public interface ItemExtensionImpl extends ItemExtension {

	@Override
	default Item setKey(String key) {
		throw new AbstractMethodError();
	}

	@Override
	default String getTranslationKey() {
		throw new AbstractMethodError();
	}
}

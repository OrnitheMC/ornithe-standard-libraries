package net.ornithemc.osl.items.rendering.impl.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.items.rendering.api.item.ItemExtension;
import net.ornithemc.osl.textures.api.texture.atlas.Sprite;
import net.ornithemc.osl.textures.api.texture.atlas.SpriteRegistry;

public interface ItemExtensionImpl extends ItemExtension {

	@Override
	@Environment(EnvType.CLIENT)
	default int getAtlasType() {
		throw new AbstractMethodError();
	}

	@Override
	@Environment(EnvType.CLIENT)
	default void loadSprites(SpriteRegistry registry) {
		throw new AbstractMethodError();
	}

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

	@Override
	@Environment(EnvType.CLIENT)
	default Sprite getSprite(ItemStack stack) {
		throw new AbstractMethodError();
	}

	@Override
	@Environment(EnvType.CLIENT)
	default Sprite getSprite(int metadata) {
		throw new AbstractMethodError();
	}

	@Override
	@Environment(EnvType.CLIENT)
	default Sprite getSprite(int metadata, int layer) {
		throw new AbstractMethodError();
	}
}

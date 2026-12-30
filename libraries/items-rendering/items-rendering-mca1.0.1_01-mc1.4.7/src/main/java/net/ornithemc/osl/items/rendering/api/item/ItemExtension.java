package net.ornithemc.osl.items.rendering.api.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.textures.api.texture.atlas.Sprite;
import net.ornithemc.osl.textures.api.texture.atlas.SpriteLoader;

public interface ItemExtension extends SpriteLoader {

	int CUSTOM_SPRITE = -172;

	@Environment(EnvType.CLIENT)
	int ATLAS_BLOCKS = 0;
	@Environment(EnvType.CLIENT)
	int ATLAS_ITEMS = 1;

	@Environment(EnvType.CLIENT)
	int getAtlasType();

	Item setSpriteName(String name);

	Item setSpriteName(NamespacedIdentifier name);

	@Environment(EnvType.CLIENT)
	String getSpriteName();

	@Environment(EnvType.CLIENT)
	Sprite getSprite(ItemStack stack);

	@Environment(EnvType.CLIENT)
	Sprite getSprite(int metadata);

	@Environment(EnvType.CLIENT)
	Sprite getSprite(int metadata, int layer);

}

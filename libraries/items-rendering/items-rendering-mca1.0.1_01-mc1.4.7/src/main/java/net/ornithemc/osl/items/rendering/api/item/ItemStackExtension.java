package net.ornithemc.osl.items.rendering.api.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import net.ornithemc.osl.textures.api.texture.atlas.Sprite;

public interface ItemStackExtension {

	int getMetadata();

	@Environment(EnvType.CLIENT)
	int getAtlasType();

	@Environment(EnvType.CLIENT)
	Sprite getSprite();

}

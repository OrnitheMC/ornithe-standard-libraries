package net.ornithemc.osl.blocks.rendering.api.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import net.minecraft.block.Block;
import net.minecraft.world.WorldView;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.textures.api.texture.atlas.Sprite;
import net.ornithemc.osl.textures.api.texture.atlas.SpriteLoader;

public interface BlockExtension extends SpriteLoader {

	int CUSTOM_SPRITE = -172;

	Block setSpriteName(String name);

	Block setSpriteName(NamespacedIdentifier name);

	@Environment(EnvType.CLIENT)
	String getSpriteName();

	@Environment(EnvType.CLIENT)
	Sprite getSprite(int face);

	@Environment(EnvType.CLIENT)
	Sprite getSprite(int face, int metadata);

	@Environment(EnvType.CLIENT)
	Sprite getSprite(WorldView world, int x, int y, int z, int face);

}

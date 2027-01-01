package net.ornithemc.osl.blocks.rendering.api.rendering;

import net.minecraft.block.Block;

import net.ornithemc.osl.textures.api.texture.atlas.Sprite;

public interface BlockRendererExtension {

	void setForcedSprite(Sprite sprite);

	boolean tesselateBlockItem(Block block, int metadata);

}

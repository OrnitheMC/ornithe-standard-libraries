package net.ornithemc.osl.blocks.rendering.impl.rendering;

import net.minecraft.block.Block;

import net.ornithemc.osl.blocks.rendering.api.rendering.BlockRendererExtension;
import net.ornithemc.osl.textures.api.texture.atlas.Sprite;

public interface BlockRendererExtensionImpl extends BlockRendererExtension {

	@Override
	default void setForcedSprite(Sprite sprite) {
		throw new AbstractMethodError();
	}

	@Override
	default boolean tesselateBlockItem(Block block, int metadata) {
		throw new AbstractMethodError();
	}
}

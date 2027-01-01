package net.ornithemc.osl.blocks.rendering.impl.rendering;

import net.minecraft.block.Block;

import net.ornithemc.osl.blocks.rendering.api.rendering.BlockRendererExtension;

public interface BlockRendererExtensionImpl extends BlockRendererExtension {

	@Override
	default boolean tesselateBlockItem(Block block, int metadata) {
		throw new AbstractMethodError();
	}
}

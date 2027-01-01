package net.ornithemc.osl.blocks.rendering.api.rendering;

import net.minecraft.block.Block;

public interface BlockRendererExtension {

	boolean tesselateBlockItem(Block block, int metadata);

}

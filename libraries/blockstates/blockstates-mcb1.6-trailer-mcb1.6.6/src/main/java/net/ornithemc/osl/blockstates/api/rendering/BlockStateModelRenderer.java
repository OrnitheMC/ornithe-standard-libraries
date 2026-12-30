package net.ornithemc.osl.blockstates.api.rendering;

import net.minecraft.block.Block;
import net.minecraft.client.render.block.BlockRenderer;
import net.minecraft.world.WorldView;

import net.ornithemc.osl.blocks.rendering.api.rendering.BlockModelRenderer;
import net.ornithemc.osl.blockstates.api.block.state.BlockState;
import net.ornithemc.osl.core.api.util.math.BlockPos;

public interface BlockStateModelRenderer extends BlockModelRenderer<Block> {

	@Override
	default boolean tesselateInWorld(BlockRenderer renderer, Block block, WorldView world, int x, int y, int z) {
		int metadata = world.getBlockMetadata(x, y, z);
		BlockPos pos = BlockPos.pooled(x, y, z);
		BlockState state = block.getStateFromMetadata(metadata);

		return this.tesselateInWorld(renderer, state.resolveVirtualProperties(world, pos), world, pos);
	}

	boolean tesselateInWorld(BlockRenderer renderer, BlockState state, WorldView world, BlockPos pos);

	@Override
	default boolean renderAsItem(BlockRenderer renderer, Block block, int metadata, float brightness) {
		return this.renderAsItem(renderer, block.getStateFromMetadata(metadata), brightness);
	}

	boolean renderAsItem(BlockRenderer renderer, BlockState state, float brightness);

}

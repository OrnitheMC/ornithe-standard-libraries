package net.ornithemc.osl.blocks.rendering.api.rendering;

import net.minecraft.block.Block;
import net.minecraft.client.render.block.BlockRenderer;
import net.minecraft.world.WorldView;

/**
 * A renderer for a custom block model.
 * 
 * @param <T> the common {@linkplain Block} subtype for all blocks rendered by
 *            this block model renderer.
 */
public interface BlockModelRenderer<T extends Block> {

	/**
	 * @return whether blocks using this block model renderer should appear as 3D
	 *         blocks when in item form.
	 */
	boolean isItem3d();

	/**
	 * Draws all faces of this block model with the given block in the given world
	 * at the given position.
	 * 
	 * @param renderer the block render dispatcher.
	 * @param block    the block to be drawn.
	 * @param world    the world in which to draw the block.
	 * @param x        the X-coordinate of the position at which to draw the block.
	 * @param y        the Y-coordinate of the position at which to draw the block.
	 * @param z        the Z-coordinate of the position at which to draw the block.
	 * 
	 * @return whether any faces were drawn.
	 */
	boolean tesselateInWorld(BlockRenderer renderer, T block, WorldView world, int x, int y, int z);

	/**
	 * Draws and uploads all faces of this block model as an item with the block and
	 * metadata and the given brightness.
	 * 
	 * @param renderer   the block render dispatcher.
	 * @param block      the block to be rendered.
	 * @param metadata   the metadata of the block to be rendered.
	 * @param brightness the brightness at which to render the block.
	 * 
	 * @return whether any face were drawn.
	 */
	boolean renderAsItem(BlockRenderer renderer, T block, int metadata, float brightness);

}

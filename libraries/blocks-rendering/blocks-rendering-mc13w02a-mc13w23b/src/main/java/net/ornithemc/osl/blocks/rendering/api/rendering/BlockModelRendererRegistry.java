package net.ornithemc.osl.blocks.rendering.api.rendering;

import net.minecraft.block.Block;

import net.ornithemc.osl.blocks.rendering.impl.rendering.BlockModelRendererRegistryImpl;
import net.ornithemc.osl.core.api.util.NamespacedIdentifier;

/**
 * Public access to the BlockModelRenderers registry.
 */
public final class BlockModelRendererRegistry {

	/**
	 * @return the render type for the given namespaced ID, or {@code -1}.
	 */
	public static int getRenderType(NamespacedIdentifier identifier) {
		return BlockModelRendererRegistryImpl.getRenderType(identifier);
	}

	/**
	 * Registers a new block model with the given namespaced ID and returns a new,
	 * unique render type. Use this render type as the return value in your block
	 * class' {@linkplain Block#getRenderType()} method.
	 * 
	 * @param identifier the namespaced ID of the block model.
	 * @return the render type for the registered block model.
	 */
	public static int registerBlockModel(NamespacedIdentifier identifier) {
		return BlockModelRendererRegistryImpl.registerBlockModel(identifier);
	}

	/**
	 * @param <T>   the block type of the block model renderer.
	 * @return the block model renderer for the given block.
	 */
	public static <T extends Block> BlockModelRenderer<T> getBlockModelRenderer(T block) {
		return BlockModelRendererRegistryImpl.getBlockModelRenderer(block);
	}

	/**
	 * @param <T>        the block type of the block model renderer.
	 * @return the block model renderer for the given block render type.
	 */
	public static <T extends Block> BlockModelRenderer<T> getBlockModelRenderer(int renderType) {
		return BlockModelRendererRegistryImpl.getBlockModelRenderer(renderType);
	}

	/**
	 * @param <T>        the block type of the block model renderer.
	 * @param renderType the render type of the block model.
	 * @param renderer   the block model renderer to register.
	 * @return the registered block model renderer.
	 */
	public static <T extends BlockModelRenderer<? extends Block>> T register(int renderType, T renderer) {
		return BlockModelRendererRegistryImpl.register(renderType, renderer);
	}
}

package net.ornithemc.osl.blocks.rendering.impl.rendering;

import it.unimi.dsi.fastutil.ints.Int2ReferenceMap;
import it.unimi.dsi.fastutil.ints.Int2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;

import net.minecraft.block.Block;

import net.ornithemc.osl.blocks.rendering.api.rendering.BlockModelRenderer;
import net.ornithemc.osl.blocks.rendering.api.rendering.BlockRenderingEvents;
import net.ornithemc.osl.core.api.util.NamespacedIdentifier;

public final class BlockModelRendererRegistryImpl {

	private static final Object2IntMap<NamespacedIdentifier> BLOCK_MODELS = new Object2IntOpenHashMap<>();
	private static final Int2ReferenceMap<BlockModelRenderer<? extends Block>> MODEL_RENDERERS = new Int2ReferenceOpenHashMap<>();

	// keep 0-255 free for Vanilla blocks
	private static int nextRenderType = 256;

	public static <T extends Block> int getRenderType(NamespacedIdentifier identifier) {
		return BLOCK_MODELS.getOrDefault(identifier, -1);
	}

	public static int registerBlockModel(NamespacedIdentifier identifier) {
		int renderType;

		if (BLOCK_MODELS.containsKey(identifier)) {
			throw new IllegalStateException("Duplicate block model " + identifier);
		} else {
			BLOCK_MODELS.put(identifier, renderType = nextRenderType++);
		}

		return renderType;
	}

	public static <T extends Block> BlockModelRenderer<T> getBlockModelRenderer(T block) {
		return getBlockModelRenderer(block.getRenderType());
	}

	@SuppressWarnings("unchecked")
	public static <T extends Block> BlockModelRenderer<T> getBlockModelRenderer(int renderType) {
		return (BlockModelRenderer<T>) MODEL_RENDERERS.get(renderType);
	}

	public static <T extends BlockModelRenderer<? extends Block>> T register(int renderType, T renderer) {
		if (MODEL_RENDERERS.containsKey(renderType)) {
			throw new IllegalStateException("Duplicate block model renderer for render type " + renderType);
		} else {
			MODEL_RENDERERS.put(renderType, renderer);
		}

		return renderer;
	}
}

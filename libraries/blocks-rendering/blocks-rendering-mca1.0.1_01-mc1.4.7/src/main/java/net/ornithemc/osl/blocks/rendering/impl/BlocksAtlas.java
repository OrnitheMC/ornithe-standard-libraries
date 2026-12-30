package net.ornithemc.osl.blocks.rendering.impl;

import net.minecraft.block.Block;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.resource.loader.api.resource.ResourceLocation;
import net.ornithemc.osl.textures.impl.texture.atlas.ExtendedTextureAtlas;

public final class BlocksAtlas {

	public static final String ORIGINAL_ATLAS_PATH = "/terrain.png";
	public static final int ORIGINAL_ATLAS_SIZE = 256;
	public static final int ORIGINAL_SPRITE_SIZE = 16;
	public static final double ORIGINAL_SPRITE_SIZE_CORRECTION = 0.01D;
	public static final float ORIGINAL_CORRECTED_SPRITE_SIZE = 15.99F;

	public static final double SPRITE_SIZE_CORRECTION_FACTOR = 0.000625D;

	public static final NamespacedIdentifier LOCATION = ResourceLocation.of("textures/atlas/blocks.png");
	public static final ExtendedTextureAtlas INSTANCE = new ExtendedTextureAtlas("textures/blocks", ORIGINAL_ATLAS_PATH, registry -> {
		for (Block block : Block.BY_ID) {
			if (block != null) {
				block.loadSprites(registry);
			}
		}
	});
}

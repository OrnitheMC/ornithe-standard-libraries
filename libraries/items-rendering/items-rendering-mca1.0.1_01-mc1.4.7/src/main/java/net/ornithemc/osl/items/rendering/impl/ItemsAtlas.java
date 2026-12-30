package net.ornithemc.osl.items.rendering.impl;

import net.minecraft.item.Item;

import net.ornithemc.osl.blocks.rendering.impl.BlocksAtlas;
import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.resource.loader.api.resource.ResourceLocation;
import net.ornithemc.osl.textures.impl.texture.atlas.ExtendedTextureAtlas;

public final class ItemsAtlas {

	public static final String ORIGINAL_ATLAS_PATH = "/gui/items.png";
	public static final int ORIGINAL_ATLAS_SIZE = 256;
	public static final int ORIGINAL_SPRITE_SIZE = 16;
	public static final double ORIGINAL_SPRITE_SIZE_CORRECTION = 0.01D;
	public static final float ORIGINAL_CORRECTED_SPRITE_SIZE = 15.99F;
	public static final float ORIGINAL_COORDINATE_NORMALIZATION_FACTOR = 0.00390625F; // 1 / 256.0F

	public static final double SPRITE_SIZE_CORRECTION_FACTOR = 0.000625D;

	public static final NamespacedIdentifier LOCATION = ResourceLocation.of("textures/atlas/items.png");
	public static final ExtendedTextureAtlas INSTANCE = new ExtendedTextureAtlas("textures/items", ORIGINAL_ATLAS_PATH, registry -> {
		for (Item item : Item.BY_ID) {
			if (item != null) {
				if (item.getAtlasType() == Item.ATLAS_ITEMS) {
					item.loadSprites(registry);
				} else if (item.getAtlasType() == Item.ATLAS_BLOCKS) {
					item.loadSprites(BlocksAtlas.INSTANCE);
				}
			}
		}
	});
}

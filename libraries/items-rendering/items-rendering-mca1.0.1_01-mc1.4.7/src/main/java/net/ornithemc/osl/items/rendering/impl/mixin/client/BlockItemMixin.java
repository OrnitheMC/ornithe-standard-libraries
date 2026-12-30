package net.ornithemc.osl.items.rendering.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;

import net.ornithemc.osl.blocks.rendering.api.block.BlockExtension;
import net.ornithemc.osl.items.rendering.api.item.ItemExtension;
import net.ornithemc.osl.resource.loader.api.resource.ResourceLocation;
import net.ornithemc.osl.textures.api.texture.atlas.Sprite;
import net.ornithemc.osl.textures.api.texture.atlas.SpriteRegistry;

@Mixin(BlockItem.class)
public abstract class BlockItemMixin implements ItemExtension {

	@Shadow
	private int block;

	@Unique
	private Sprite blockSprite;

	@Override
	public int getAtlasType() {
		return Block.BY_ID[this.block].getItemSpriteName() != null ? ATLAS_ITEMS : ATLAS_BLOCKS;
	}

	@Override
	public void loadSprites(SpriteRegistry registry) {
		String name = Block.BY_ID[this.block].getItemSpriteName();

		if (name != null) {
			if (name.indexOf('.') < 0) {
				this.blockSprite = registry.registerSprite(name);
			} else {
				int i = name.indexOf('.');
				String namespace = name.substring(0, i);
				String identifier = name.substring(i + 1);

				this.blockSprite = registry.registerSprite(ResourceLocation.of(namespace, identifier));
			}
		}
	}

	@Override
	public Sprite getSprite(int metadata) {
		return this.blockSprite != null ? this.blockSprite : ((BlockExtension) Block.BY_ID[this.block]).getSprite(1);
	}
}

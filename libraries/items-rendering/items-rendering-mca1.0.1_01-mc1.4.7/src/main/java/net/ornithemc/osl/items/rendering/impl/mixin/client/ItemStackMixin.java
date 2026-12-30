package net.ornithemc.osl.items.rendering.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import net.ornithemc.osl.items.rendering.api.item.ItemExtension;
import net.ornithemc.osl.items.rendering.api.item.ItemStackExtension;
import net.ornithemc.osl.textures.api.texture.atlas.Sprite;

@Mixin(ItemStack.class)
public class ItemStackMixin implements ItemStackExtension {

	@Shadow
	private int id;
	@Shadow
	private int metadata;

	@Override
	public int getAtlasType() {
		return Item.BY_ID[this.id].getAtlasType();
	}

	@Override
	public Sprite getSprite() {
		return ((ItemExtension) Item.BY_ID[this.id]).getSprite(metadata);
	}
}

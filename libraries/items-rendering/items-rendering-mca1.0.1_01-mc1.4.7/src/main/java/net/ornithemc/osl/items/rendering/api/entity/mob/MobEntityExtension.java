package net.ornithemc.osl.items.rendering.api.entity.mob;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import net.minecraft.item.ItemStack;

import net.ornithemc.osl.textures.api.texture.atlas.Sprite;

public interface MobEntityExtension {

	@Environment(EnvType.CLIENT)
	Sprite getItemSprite(ItemStack item, int layer);

}

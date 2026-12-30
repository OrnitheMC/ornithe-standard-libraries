package net.ornithemc.osl.items.rendering.impl.entity.mob;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import net.minecraft.item.ItemStack;

import net.ornithemc.osl.items.rendering.api.entity.mob.MobEntityExtension;
import net.ornithemc.osl.textures.api.texture.atlas.Sprite;

public interface MobEntityExtensionImpl extends MobEntityExtension {

	@Override
	@Environment(EnvType.CLIENT)
	default Sprite getItemSprite(ItemStack item, int layer) {
		throw new AbstractMethodError();
	}
}

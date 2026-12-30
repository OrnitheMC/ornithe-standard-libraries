package net.ornithemc.osl.items.rendering.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;

import net.ornithemc.osl.items.rendering.api.entity.mob.MobEntityExtension;
import net.ornithemc.osl.items.rendering.api.item.ItemStackExtension;
import net.ornithemc.osl.textures.api.texture.atlas.Sprite;

@Mixin(MobEntity.class)
public class MobEntityMixin implements MobEntityExtension {

	@Override
	public Sprite getItemSprite(ItemStack item, int layer) {
		return ((ItemStackExtension) item).getSprite();
	}
}

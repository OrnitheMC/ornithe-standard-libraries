package net.ornithemc.osl.textures.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.client.render.texture.TextureAtlas;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;

@Mixin(TextureAtlas.class)
public abstract class TextureAtlasMixin implements SpriteRegistry {

	@Override
	public Sprite registerSprite(NamespacedIdentifier name) {
		return this.registerSprite(name.toString());
	}
}

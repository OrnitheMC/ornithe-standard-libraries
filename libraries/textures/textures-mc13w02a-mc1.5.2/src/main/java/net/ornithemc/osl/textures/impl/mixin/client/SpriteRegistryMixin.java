package net.ornithemc.osl.textures.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.textures.api.client.render.texture.SpriteRegistryExtension;

@Mixin(SpriteRegistry.class)
public interface SpriteRegistryMixin extends SpriteRegistryExtension {

	@Override
	default Sprite registerSprite(NamespacedIdentifier name) {
		throw new UnsupportedOperationException();
	}
}

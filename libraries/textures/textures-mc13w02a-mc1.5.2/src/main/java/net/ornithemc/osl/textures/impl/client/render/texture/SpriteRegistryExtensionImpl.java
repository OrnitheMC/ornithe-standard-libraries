package net.ornithemc.osl.textures.impl.client.render.texture;

import net.minecraft.client.render.texture.Sprite;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.textures.api.client.render.texture.SpriteRegistryExtension;

public interface SpriteRegistryExtensionImpl extends SpriteRegistryExtension {

	@Override
	default Sprite registerSprite(NamespacedIdentifier name) {
		throw new AbstractMethodError();
	}
}

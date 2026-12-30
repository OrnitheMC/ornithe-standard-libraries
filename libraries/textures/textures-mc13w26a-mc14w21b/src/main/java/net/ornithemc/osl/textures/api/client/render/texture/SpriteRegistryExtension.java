package net.ornithemc.osl.textures.api.client.render.texture;

import net.minecraft.client.render.texture.Sprite;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;

public interface SpriteRegistryExtension {

	Sprite registerSprite(NamespacedIdentifier name);

}

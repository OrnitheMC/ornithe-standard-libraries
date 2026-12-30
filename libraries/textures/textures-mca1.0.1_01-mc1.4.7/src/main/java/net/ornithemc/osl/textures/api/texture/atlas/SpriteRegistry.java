package net.ornithemc.osl.textures.api.texture.atlas;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;

public interface SpriteRegistry {

	Sprite registerSprite(String name);

	Sprite registerSprite(NamespacedIdentifier name);

}

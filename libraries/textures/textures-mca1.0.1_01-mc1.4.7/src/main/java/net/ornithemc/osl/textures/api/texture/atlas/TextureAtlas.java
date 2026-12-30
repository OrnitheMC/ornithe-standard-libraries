package net.ornithemc.osl.textures.api.texture.atlas;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.textures.api.texture.TickableTexture;
import net.ornithemc.osl.textures.impl.texture.atlas.SimpleManageableTextureAtlas;
import net.ornithemc.osl.textures.impl.texture.atlas.SimpleTextureAtlas;

public interface TextureAtlas extends TickableTexture {

	static TextureAtlas simple(String directory, SpriteLoader sprites) {
		return new SimpleTextureAtlas(directory, sprites);
	}

	static ManageableTextureAtlas manageable(String directory) {
		return new SimpleManageableTextureAtlas(directory);
	}

	Sprite getMissingTexture();

	Sprite getSprite(String name);

	Sprite getSprite(NamespacedIdentifier name);

}

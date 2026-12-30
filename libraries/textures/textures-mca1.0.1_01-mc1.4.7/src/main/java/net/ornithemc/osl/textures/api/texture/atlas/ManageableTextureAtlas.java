package net.ornithemc.osl.textures.api.texture.atlas;

import java.util.List;

import net.ornithemc.osl.resource.loader.api.resource.manager.ResourceManager;
import net.ornithemc.osl.textures.impl.texture.atlas.TextureAtlasSprite;

public interface ManageableTextureAtlas extends TextureAtlas {

	Preparations reloadAndStitch(ResourceManager resourceManager, SpriteLoader spriteLoader);

	void applyAndUpload(Preparations preparations);

	interface Preparations {

		int width();

		int height();

		List<TextureAtlasSprite> sprites();

	}
}

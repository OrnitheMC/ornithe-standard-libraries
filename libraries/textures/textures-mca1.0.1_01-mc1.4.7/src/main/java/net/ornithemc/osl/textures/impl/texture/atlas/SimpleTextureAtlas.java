package net.ornithemc.osl.textures.impl.texture.atlas;

import java.io.IOException;

import net.ornithemc.osl.resource.loader.api.resource.manager.ResourceManager;
import net.ornithemc.osl.textures.api.texture.atlas.SpriteLoader;

public class SimpleTextureAtlas extends SimpleManageableTextureAtlas {

	public SimpleTextureAtlas(String directory, SpriteLoader sprites) {
		super(directory);

		sprites.loadSprites(this);
	}

	@Override
	public void load(ResourceManager resourceManager) throws IOException {
		this.applyAndUpload(this.reloadAndStitch(resourceManager));
	}
}

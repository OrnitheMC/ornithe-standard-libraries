package net.ornithemc.osl.textures.api.texture;

import java.io.IOException;

import net.ornithemc.osl.resource.loader.api.resource.manager.ResourceManager;

public interface Texture {

	void load(ResourceManager resourceManager) throws IOException;

	int id();

}

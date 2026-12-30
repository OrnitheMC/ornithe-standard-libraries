package net.ornithemc.osl.textures.api.texture.atlas;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface SpriteLoader {

	@Environment(EnvType.CLIENT)
	void loadSprites(SpriteRegistry registry);

}

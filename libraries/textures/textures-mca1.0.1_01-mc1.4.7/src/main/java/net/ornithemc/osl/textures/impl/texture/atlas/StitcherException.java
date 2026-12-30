package net.ornithemc.osl.textures.impl.texture.atlas;

import java.util.Collection;

@SuppressWarnings("serial")
public class StitcherException extends RuntimeException {

	private final Collection<TextureAtlasSprite> sprites;

	public StitcherException(TextureAtlasSprite failedSprite, Collection<TextureAtlasSprite> sprites) {
		super(String.format("Unable to fit: %s - size: %dx%d - Maybe try a lower resolution resourcepack?", failedSprite.getName(), failedSprite.width(), failedSprite.height()));

		this.sprites = sprites;
	}

	public Collection<TextureAtlasSprite> getSprites() {
		return this.sprites;
	}
}

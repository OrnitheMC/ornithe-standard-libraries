package net.ornithemc.osl.textures.api.texture;

import java.awt.image.BufferedImage;

import net.ornithemc.osl.textures.impl.texture.SimpleDynamicTexture;

public interface DynamicTexture extends Texture {

	static DynamicTexture of(int width, int height) {
		return new SimpleDynamicTexture(width, height);
	}

	static DynamicTexture of(BufferedImage image) {
		return new SimpleDynamicTexture(image);
	}

	void upload();

	int[] getImage();

}

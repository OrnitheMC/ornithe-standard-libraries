package net.ornithemc.osl.textures.impl.texture;

import java.awt.image.BufferedImage;
import java.io.IOException;

import net.ornithemc.osl.resource.loader.api.resource.manager.ResourceManager;
import net.ornithemc.osl.textures.api.texture.DynamicTexture;

public class SimpleDynamicTexture extends AbstractTexture implements DynamicTexture {

	private final int width;
	private final int height;
	private final int[] image;

	public SimpleDynamicTexture(BufferedImage image) {
		this(image.getWidth(), image.getHeight());

		image.getRGB(0, 0, image.getWidth(), image.getHeight(), this.image, 0, image.getWidth());
		this.upload();
	}

	public SimpleDynamicTexture(int width, int height) {
		this.width = width;
		this.height = height;
		this.image = new int[width * height];

		TextureUtil.prepare(this.id(), width, height);
	}

	@Override
	public void load(ResourceManager resourceManager) throws IOException {
	}

	@Override
	public void upload() {
		this.bind();
		TextureUtil.upload(this.image, this.width, this.height, 0, 0, false, false);
	}

	@Override
	public int[] getImage() {
		return this.image;
	}
}

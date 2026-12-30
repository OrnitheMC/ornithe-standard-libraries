package net.ornithemc.osl.textures.impl.texture;

import java.awt.image.BufferedImage;

import java.io.IOException;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.resource.loader.api.resource.Resource;
import net.ornithemc.osl.resource.loader.api.resource.manager.ResourceManager;
import net.ornithemc.osl.textures.api.texture.TextureMetadata;
import net.ornithemc.osl.textures.impl.Textures;

public final class SimpleTexture extends AbstractTexture {

	private final NamespacedIdentifier location;

	public SimpleTexture(NamespacedIdentifier location) {
		this.location = location;
	}

	@Override
	public void load(ResourceManager resourceManager) throws IOException {
		this.delete();

		try (Resource resource = resourceManager.getResource(this.location).get()) {
			BufferedImage image = TextureUtil.readImage(resource.open());

			boolean blur = false;
			boolean clamp = false;

			if (resource.hasMetadata()) {
				try {
					TextureMetadata metadata = resource.metadata().getSection(TextureMetadata.SECTION);

					if (metadata != null) {
						blur = metadata.blur();
						clamp = metadata.clamp();
					}
				} catch (RuntimeException e) {
					Textures.LOGGER.warn("Failed to read metadata of: {}", this.location, e);
				}
			}

			TextureUtil.uploadImage(this.id(), image, blur, clamp);
		}
	}
}

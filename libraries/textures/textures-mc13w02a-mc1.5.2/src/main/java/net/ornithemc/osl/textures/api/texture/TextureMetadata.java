package net.ornithemc.osl.textures.api.texture;

import net.ornithemc.osl.resource.loader.api.resource.ResourceMetadata;
import net.ornithemc.osl.textures.impl.texture.SimpleTextureMetadata;

public interface TextureMetadata {

	String NAME = "texture";
	ResourceMetadata.Section.Serializer<TextureMetadata> SERIALIZER = SimpleTextureMetadata.SERIALIZER;
	ResourceMetadata.Section<TextureMetadata> SECTION = ResourceMetadata.Section.of(NAME, SERIALIZER);

	boolean blur();

	boolean clamp();

}

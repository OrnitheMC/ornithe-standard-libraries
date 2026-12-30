package net.ornithemc.osl.textures.impl.texture;

import com.google.gson.JsonObject;

import net.ornithemc.osl.core.api.json.Json;
import net.ornithemc.osl.resource.loader.api.resource.ResourceMetadata;
import net.ornithemc.osl.textures.api.texture.TextureMetadata;

public class SimpleTextureMetadata implements TextureMetadata {

	public static final Serializer SERIALIZER = new Serializer();

	private final boolean blur;
	private final boolean clamp;

	public SimpleTextureMetadata(boolean blur, boolean clamp) {
		this.blur = blur;
		this.clamp = clamp;
	}

	@Override
	public boolean blur() {
		return this.blur;
	}

	@Override
	public boolean clamp() {
		return this.clamp;
	}

	public static class Serializer implements ResourceMetadata.Section.Serializer<TextureMetadata> {

		private static final String BLUR = "blur";
		private static final String CLAMP = "clamp";

		@Override
		public TextureMetadata deserialize(JsonObject json) {
			boolean blur = Json.getBooleanOrDefault(json, BLUR, false);
			boolean clamp = Json.getBooleanOrDefault(json, CLAMP, false);

			return new SimpleTextureMetadata(blur, clamp);
		}
	}
}

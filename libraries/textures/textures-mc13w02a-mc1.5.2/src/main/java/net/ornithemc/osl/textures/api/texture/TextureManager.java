package net.ornithemc.osl.textures.api.texture;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.textures.impl.texture.SimpleTextureManager;

public final class TextureManager {

	public static void register(NamespacedIdentifier location, Texture texture) {
		SimpleTextureManager.INSTANCE.register(location, texture);
	}

	public static void register(NamespacedIdentifier location, TickableTexture texture) {
		SimpleTextureManager.INSTANCE.register(location, texture);
	}

	public static void register(String name, DynamicTexture texture) {
		SimpleTextureManager.INSTANCE.register(name, texture);
	}

	public static Texture get(NamespacedIdentifier location) {
		return SimpleTextureManager.INSTANCE.get(location);
	}

	public static void bind(NamespacedIdentifier location) {
		SimpleTextureManager.INSTANCE.bind(location);
	}
}

package net.ornithemc.osl.textures.api.texture;

import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.texture.Texture;
import net.minecraft.client.render.texture.TickableTexture;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.textures.impl.texture.TextureManagerImpl;

public final class TextureManager {

	public static void register(NamespacedIdentifier location, Texture texture) {
		TextureManagerImpl.register(location, texture);
	}

	public static void register(NamespacedIdentifier location, TickableTexture texture) {
		TextureManagerImpl.register(location, texture);
	}

	public static void register(String name, DynamicTexture texture) {
		TextureManagerImpl.register(name, texture);
	}

	public static Texture get(NamespacedIdentifier location) {
		return TextureManagerImpl.get(location);
	}

	public static void bind(NamespacedIdentifier location) {
		TextureManagerImpl.bind(location);
	}
}

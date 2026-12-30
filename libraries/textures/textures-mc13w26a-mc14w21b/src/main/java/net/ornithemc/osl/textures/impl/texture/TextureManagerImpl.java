package net.ornithemc.osl.textures.impl.texture;

import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.texture.Texture;
import net.minecraft.client.render.texture.TickableTexture;
import net.minecraft.client.resource.Identifier;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.lifecycle.api.client.MinecraftInstance;

public final class TextureManagerImpl {

	public static void register(NamespacedIdentifier location, Texture texture) {
		MinecraftInstance.get().getTextureManager().register(identifier(location), texture);
	}

	public static void register(NamespacedIdentifier location, TickableTexture texture) {
		MinecraftInstance.get().getTextureManager().register(identifier(location), texture);
	}

	public static void register(String name, DynamicTexture texture) {
		MinecraftInstance.get().getTextureManager().register(name, texture);
	}

	public static Texture get(NamespacedIdentifier location) {
		return MinecraftInstance.get().getTextureManager().get(identifier(location));
	}

	public static void bind(NamespacedIdentifier location) {
		MinecraftInstance.get().getTextureManager().bind(identifier(location));
	}

	private static Identifier identifier(NamespacedIdentifier location) {
		return location instanceof Identifier ? (Identifier) location : new Identifier(location.toString());
	}
}

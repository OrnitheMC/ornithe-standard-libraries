package net.ornithemc.osl.resource.loader.impl;

import net.minecraft.client.resource.pack.TexturePacks;

import net.ornithemc.osl.core.impl.util.MinecraftVersion;
import net.ornithemc.osl.resource.loader.api.resource.pack.ResourcePack;
import net.ornithemc.osl.resource.loader.impl.access.TexturePacksAccess;
import net.ornithemc.osl.resource.loader.impl.adapter.WrappedTexturePack;
import net.ornithemc.osl.resource.loader.impl.resource.repository.AbstractClientPackSource;

public class ClientResourcePacks extends AbstractClientPackSource {

	public static final boolean SERVER_TEXTURES_SUPPORTED = MinecraftVersion.resolve().compareTo("12w18a") >= 0;
	public static final boolean TEXTURE_PACKS_HAVE_FALLBACK = MinecraftVersion.resolve().compareTo("13w09a") >= 0;

	private final TexturePacks texturePacks;

	public ClientResourcePacks(TexturePacks texturePacks) {
		this.texturePacks = texturePacks;
	}

	@Override
	protected ResourcePack getOrWrapDefaultPack() {
		return new WrappedTexturePack(((TexturePacksAccess) this.texturePacks).osl$resource_loader$getDefaultPack());
	}

	@Override
	protected ResourcePack getOrWrapServerPack() {
		if (SERVER_TEXTURES_SUPPORTED && ((TexturePacksAccess) this.texturePacks).osl$resource_loader$getServerPack() != null) {
			return new WrappedTexturePack(((TexturePacksAccess) this.texturePacks).osl$resource_loader$getServerPack());
		} else {
			return null;
		}
	}
}

package net.ornithemc.osl.resource.loader.impl.adapter;

import java.io.IOException;
import java.io.InputStream;

import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.resource.pack.TexturePack;

import net.ornithemc.osl.resource.loader.api.resource.ResourcePath;
import net.ornithemc.osl.resource.loader.api.resource.manager.ResourceManager;
import net.ornithemc.osl.resource.loader.impl.ClientResourcePacks;

// one heck of a hack to inject OSL's resource manager
// as uninvasively as possible: turn it into a texture
// pack and select it in the texture pack manager
public class ResourceManagerAdapter implements TexturePack {

	private final ResourceManager resourceManager;

	public ResourceManagerAdapter(ResourceManager resourceManager) {
		this.resourceManager = resourceManager;
	}

	@Override
	public void unload(TextureManager manager) {
	}

	@Override
	public void bindIcon(TextureManager manager) {
	}

	@Override // 13w09a+
	public InputStream getResource(String path, boolean orDefault) throws IOException {
		return this.resourceManager.getResource(ResourcePath.relative(path));
	}

	@Override
	public InputStream getResource(String path) throws IOException {
		if (ClientResourcePacks.TEXTURE_PACKS_HAVE_FALLBACK) {
			return this.resourceManager.getResource(ResourcePath.relative(path));
		} else {
			try {
				return this.resourceManager.getResource(ResourcePath.relative(path));
			} catch (IOException e) {
				return null;
			}
		}
	}

	@Override // 13w09a+
	public boolean hasResource(String path, boolean orDefault) {
		return this.resourceManager.hasResource(ResourcePath.relative(path));
	}

	@Override
	public String getKey() {
		return "osl:resource_manager";
	}

	@Override
	public String getName() {
		return "OSL Resource Manager";
	}

	@Override
	public String getDescriptionLine1() {
		return "Adapter for OSL's Resource Manager";
	}

	@Override
	public String getDescriptionLine2() {
		return null;
	}

//	@Override
	public int m_56803198() { // getResolution, exists <13w09a
		return 16;
	}

	@Override
	public boolean isCompatible() {
		return true;
	}
}

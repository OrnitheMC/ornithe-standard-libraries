package net.ornithemc.osl.textures.impl.texture;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.crashreports.api.CrashExceptions;
import net.ornithemc.osl.crashreports.api.crash.CrashReportSection;
import net.ornithemc.osl.resource.loader.api.resource.ResourceLocation;
import net.ornithemc.osl.resource.loader.api.resource.ResourcePath;
import net.ornithemc.osl.resource.loader.api.resource.manager.ResourceManager;
import net.ornithemc.osl.textures.api.texture.DynamicTexture;
import net.ornithemc.osl.textures.api.texture.Texture;
import net.ornithemc.osl.textures.api.texture.TickableTexture;
import net.ornithemc.osl.textures.api.texture.atlas.TextureAtlas;
import net.ornithemc.osl.textures.impl.Textures;
import net.ornithemc.osl.textures.impl.texture.atlas.ExtendedTextureAtlas;

public final class SimpleTextureManager {

	public static final SimpleTextureManager INSTANCE = new SimpleTextureManager(ResourceManager.client());

	private final ResourceManager resourceManager;

	private final Map<NamespacedIdentifier, Texture> registeredTextures;
	private final List<TickableTexture> tickableTextures;
	private final Object2IntMap<String> dynamicTextures;
	private final Map<String, ExtendedTextureAtlas> extendedAtlases;

	public SimpleTextureManager(ResourceManager resourceManager) {
		this.resourceManager = resourceManager;

		this.registeredTextures = new HashMap<>();
		this.tickableTextures = new ArrayList<>();
		this.dynamicTextures = new Object2IntOpenHashMap<>();
		this.extendedAtlases = new HashMap<>();
	}

	public void register(NamespacedIdentifier location, Texture texture) {
		this.registerTexture(location, texture);
	}

	public void register(NamespacedIdentifier location, TickableTexture texture) {
		boolean loaded = this.registerTexture(location, texture);

		if (loaded) {
			this.tickableTextures.add(texture);
		}
	}

	public void register(String name, DynamicTexture texture) {
		int id = this.dynamicTextures.getInt(name) + 1;
		NamespacedIdentifier location = ResourceLocation.of(String.format("dynamic/%s_%d", name, id));

		boolean loaded = this.registerTexture(location, texture);

		if (loaded) {
			this.dynamicTextures.put(name, id);
		}
	}

	private boolean registerTexture(NamespacedIdentifier location, Texture texture) {
		Texture loaded = this.loadTexture(location, texture);
		this.registeredTextures.put(location, loaded);

		return loaded == texture;
	}

	private Texture loadTexture(NamespacedIdentifier location, Texture texture) {
		try {
			texture.load(this.resourceManager);
		} catch (IOException e) {
			Textures.LOGGER.warn("Failed to load texture: {}", location, e);

			return TextureUtil.MISSING_TEXTURE;
		} catch (Throwable error) {
			throw CrashExceptions.from("Registering texture", error, report -> {
				CrashReportSection section = report.addSection("Resource location being registered");

				section.addDetail("Resource location", location);
				section.addDetail("Texture object class", () -> texture.getClass().getName());
			});
		}

		return texture;
	}

	public Texture get(NamespacedIdentifier location) {
		return this.registeredTextures.get(location);
	}

	public void bind(NamespacedIdentifier location) {
		Texture texture = this.registeredTextures.get(location);

		if (texture == null) {
			texture = new SimpleTexture(location);
			this.register(location, texture);
		}

		TextureUtil.bind(texture.id());
	}

	public void registerExtendedAtlas(NamespacedIdentifier location, ExtendedTextureAtlas atlas) {
		this.register(location, atlas);
		this.extendedAtlases.put(atlas.getOriginal(), atlas);
	}

	public TextureAtlas loadExtendedAtlas(String path) {
		return this.extendedAtlases.get(ResourcePath.relative(path));
	}

	public void reload() {
		Iterator<Map.Entry<NamespacedIdentifier, Texture>> it = this.registeredTextures.entrySet().iterator();

		while (it.hasNext()) {
			Map.Entry<NamespacedIdentifier, Texture> e = it.next();
			Texture texture = e.getValue();

			if (texture == TextureUtil.MISSING_TEXTURE) {
				it.remove();
			} else {
				NamespacedIdentifier location = e.getKey();
				Texture loaded = this.loadTexture(location, texture);

				if (loaded == TextureUtil.MISSING_TEXTURE) {
					it.remove();
				}
			}
		}
	}

	public void tick() {
		for (TickableTexture texture : this.tickableTextures) {
			texture.tick();
		}
	}

	public void close() {
		this.registeredTextures.clear();
		this.tickableTextures.clear();
		this.dynamicTextures.clear();
		this.extendedAtlases.clear();
	}
}

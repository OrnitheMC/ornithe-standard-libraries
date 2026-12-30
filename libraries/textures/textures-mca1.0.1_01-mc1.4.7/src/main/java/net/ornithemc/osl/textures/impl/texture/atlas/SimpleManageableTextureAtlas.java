package net.ornithemc.osl.textures.impl.texture.atlas;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Collectors;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.crashreports.api.CrashExceptions;
import net.ornithemc.osl.crashreports.api.crash.CrashReportSection;
import net.ornithemc.osl.executors.api.BackgroundExecutor;
import net.ornithemc.osl.resource.loader.api.resource.Resource;
import net.ornithemc.osl.resource.loader.api.resource.manager.ResourceManager;
import net.ornithemc.osl.textures.api.texture.atlas.AnimationMetadata;
import net.ornithemc.osl.textures.api.texture.atlas.ManageableTextureAtlas;
import net.ornithemc.osl.textures.api.texture.atlas.Sprite;
import net.ornithemc.osl.textures.api.texture.atlas.SpriteLoader;
import net.ornithemc.osl.textures.api.texture.atlas.SpriteRegistry;
import net.ornithemc.osl.textures.impl.Textures;
import net.ornithemc.osl.textures.impl.texture.AbstractTexture;
import net.ornithemc.osl.textures.impl.texture.PngInfo;
import net.ornithemc.osl.textures.impl.texture.SimpleAnimationMetadata;
import net.ornithemc.osl.textures.impl.texture.TextureUtil;

public class SimpleManageableTextureAtlas extends AbstractTexture implements ManageableTextureAtlas, SpriteRegistry {

	private final String directory;

	private final Map<SpriteName, TextureAtlasSprite> registeredSprites;
	private final Map<SpriteName, TextureAtlasSprite> stitchedSprites;
	private final List<TextureAtlasSprite> animatedSprites;
	private final TextureAtlasSprite missingTextureSprite;

	public SimpleManageableTextureAtlas(String directory) {
		this.directory = directory;

		this.registeredSprites = new HashMap<>();
		this.stitchedSprites = new HashMap<>();
		this.animatedSprites = new ArrayList<>();
		this.missingTextureSprite = new MissingTextureAtlasSprite();
	}

	@Override
	public void load(ResourceManager resourceManager) throws IOException {
	}

	@Override
	public ManageableTextureAtlas.Preparations reloadAndStitch(ResourceManager resourceManager, SpriteLoader spriteLoader) {
		this.registeredSprites.clear();
		spriteLoader.loadSprites(this);

		return this.reloadAndStitch(resourceManager);
	}

	public Preparations reloadAndStitch(ResourceManager resourceManager) {
		Collection<TextureAtlasSprite> spritesMetadata = this.loadSpriteMetadatas(resourceManager, this.registeredSprites.values());

		int maxTextureSize = TextureUtil.maxSupportedTextureSize();
		Stitcher stitcher = new Stitcher(maxTextureSize, maxTextureSize);

		for (TextureAtlasSprite sprite : spritesMetadata) {
			stitcher.registerSprite(sprite);
		}

		stitcher.registerSprite(this.missingTextureSprite);

		try {
			stitcher.stitch();
		} catch (StitcherException error) {
			throw CrashExceptions.from("Stitching", error, report -> {
				CrashReportSection section = report.addSection("Stitcher");

				section.addDetail("Sprites", error.getSprites().stream().map(sprite -> String.format("%s[%dx%d]", sprite.getName(), sprite.width(), sprite.height())).collect(Collectors.joining(",")));
				section.addDetail("Max Texture Size", maxTextureSize);
			});
		}

		List<TextureAtlasSprite> sprites = this.loadSprites(resourceManager, stitcher);
		return new Preparations(stitcher.getWidth(), stitcher.getHeight(), sprites);
	}

	private Collection<TextureAtlasSprite> loadSpriteMetadatas(ResourceManager resourceManager, Collection<TextureAtlasSprite> registeredSprites) {
		Collection<TextureAtlasSprite> sprites = new ConcurrentLinkedQueue<>();
		List<CompletableFuture<?>> futures = new ArrayList<>();

		for (TextureAtlasSprite sprite : registeredSprites) {
			if (sprite == this.missingTextureSprite) {
				continue;
			} else {
				CompletableFuture<?> future = CompletableFuture.runAsync(() -> {
					boolean namespaced = sprite.getName().isNamespaced();
					boolean loaded = namespaced
						? this.loadSpriteMetadata(resourceManager, sprite.getName().identifier(), sprite)
						: this.loadSpriteMetadata(resourceManager, sprite.getName().string(), sprite);

					if (loaded) {
						sprites.add(sprite);
					}
				}, BackgroundExecutor.get());

				futures.add(future);
			}
		}

		CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
			.join();

		return sprites;
	}

	private boolean loadSpriteMetadata(ResourceManager resourceManager, String name, TextureAtlasSprite sprite) {
		String path = this.getSpritePath(name);
		String metadataPath = this.getSpriteMetadataPath(name);

		try (InputStream resource = resourceManager.getResource(path);
			 InputStream metadata = resourceManager.hasResource(metadataPath)
				? resourceManager.getResource(metadataPath) : null) {
			PngInfo pngInfo = PngInfo.from(resource);
			AnimationMetadata animation = SimpleAnimationMetadata.SERIALIZER.deserializeLegacy(metadata);

			sprite.set(pngInfo, animation);
			return true;
		} catch (RuntimeException e) {
			Textures.LOGGER.error("Unable to parse metadata from {} : {}", path, e);
			return false;
		} catch (IOException e) {
			Textures.LOGGER.error("Using missing texture, unable to load {} : {}", path, e);
			return false;
		}
	}

	private boolean loadSpriteMetadata(ResourceManager resourceManager, NamespacedIdentifier identifier, TextureAtlasSprite sprite) {
		NamespacedIdentifier location = this.getSpriteLocation(identifier);
		Optional<Resource> res = resourceManager.getResource(location);

		try (Resource resource = res.get()) {
			PngInfo pngInfo = PngInfo.from(resource.open());
			AnimationMetadata animation = resource.metadata().getSection(AnimationMetadata.SECTION);

			sprite.set(pngInfo, animation);
			return true;
		} catch (RuntimeException e) {
			Textures.LOGGER.error("Unable to parse metadata from {} : {}", location, e);
			return false;
		} catch (IOException e) {
			Textures.LOGGER.error("Using missing texture, unable to load {} : {}", location, e);
			return false;
		}
	}

	private List<TextureAtlasSprite> loadSprites(ResourceManager resourceManager, Stitcher stitcher) {
		Queue<TextureAtlasSprite> sprites = new ConcurrentLinkedQueue<>();
		List<CompletableFuture<?>> futures = new ArrayList<>();

		for (TextureAtlasSprite sprite : stitcher.collectSprites()) {
			if (sprite == this.missingTextureSprite) {
				sprites.offer(sprite);
			} else {
				CompletableFuture<?> future = CompletableFuture.runAsync(() -> {
					boolean namespaced = sprite.getName().isNamespaced();
					boolean loaded = namespaced
						? this.loadSprite(resourceManager, sprite.getName().identifier(), sprite)
						: this.loadSprite(resourceManager, sprite.getName().string(), sprite);

					if (loaded) {
						sprites.offer(sprite);
					}
				}, BackgroundExecutor.get());

				futures.add(future);
			}
		}

		CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
			.join();

		return new ArrayList<>(sprites);
	}

	private boolean loadSprite(ResourceManager resourceManager, String name, TextureAtlasSprite sprite) {
		String path = this.getSpritePath(name);
		String metadataPath = this.getSpriteMetadataPath(name);

		try (InputStream resource = resourceManager.getResource(path);
			 InputStream metadata = resourceManager.hasResource(metadataPath)
				? resourceManager.getResource(metadataPath) : null) {
			sprite.load(resource, metadata);
		} catch (RuntimeException e) {
			Textures.LOGGER.error("Unable to parse metadata from {}", path, e);
			return false;
		} catch (IOException e) {
			Textures.LOGGER.error("Using missing texture, unable to load {}", path, e);
			return false;
		}

		return true;
	}

	private boolean loadSprite(ResourceManager resourceManager, NamespacedIdentifier name, TextureAtlasSprite sprite) {
		NamespacedIdentifier location = this.getSpriteLocation(name);
		Optional<Resource> res = resourceManager.getResource(location);

		try (Resource resource = res.get()) {
			sprite.load(resource);
		} catch (RuntimeException e) {
			Textures.LOGGER.error("Unable to parse metadata from {}", location, e);
			return false;
		} catch (IOException e) {
			Textures.LOGGER.error("Using missing texture, unable to load {}", location, e);
			return false;
		}

		return true;
	}

	@Override
	public void applyAndUpload(ManageableTextureAtlas.Preparations preparations) {
		Textures.LOGGER.info("Created: {}x{} {}-atlas", preparations.width(), preparations.height(), this.directory);

		this.stitchedSprites.clear();
		this.animatedSprites.clear();

		TextureUtil.prepare(this.id(), preparations.width(), preparations.height());

		for (TextureAtlasSprite sprite : preparations.sprites()) {
			this.stitchedSprites.put(sprite.getName(), sprite);

			if (sprite.isAnimated()) {
				this.animatedSprites.add(sprite);
			}

			try {
				sprite.uploadFirstFrame();
			} catch (Throwable error) {
				throw CrashExceptions.from("Stitching texture atlas", error, report -> {
					CrashReportSection section = report.addSection("Texture being stitched together");

					section.addDetail("Atlas path", this.directory);
					section.addDetail("Sprite", sprite);
				});
			}
		}
	}

	String getSpritePath(String name) {
		return this.directory + "/" + name + ".png";
	}

	String getSpriteMetadataPath(String name) {
		return this.directory + "/" + name + ".txt";
	}

	NamespacedIdentifier getSpriteLocation(NamespacedIdentifier name) {
		return name.prefixed(this.directory + "/").suffixed(".png");
	}

	public void cycleAnimationFrames() {
		this.bind();

		for (TextureAtlasSprite sprite : this.animatedSprites) {
			sprite.cycleFrames();
		}
	}

	@Override
	public void tick() {
		this.cycleAnimationFrames();
	}

	@Override
	public Sprite registerSprite(String name) {
		return this.registerSprite(SpriteName.of(name));
	}

	@Override
	public Sprite registerSprite(NamespacedIdentifier name) {
		return this.registerSprite(SpriteName.of(name));
	}

	private Sprite registerSprite(SpriteName name) {
		TextureAtlasSprite sprite = this.registeredSprites.get(name);

		if (sprite == null) {
			sprite = new TextureAtlasSprite(name);
			this.registeredSprites.put(name, sprite);
		}

		return sprite;
	}

	@Override
	public TextureAtlasSprite getMissingTexture() {
		return this.missingTextureSprite;
	}

	@Override
	public TextureAtlasSprite getSprite(String name) {
		return this.getSprite(SpriteName.of(name));
	}

	@Override
	public TextureAtlasSprite getSprite(NamespacedIdentifier name) {
		return this.getSprite(SpriteName.of(name));
	}

	private TextureAtlasSprite getSprite(SpriteName name) {
		TextureAtlasSprite sprite = this.stitchedSprites.get(name);
		return sprite == null ? this.missingTextureSprite : sprite;
	}

	public static final class Preparations implements ManageableTextureAtlas.Preparations {

		private final int width;
		private final int height;
		private final List<TextureAtlasSprite> sprites;

		public Preparations(int width, int height, List<TextureAtlasSprite> sprites) {
			this.width = width;
			this.height = height;
			this.sprites = sprites;
		}

		@Override
		public int width() {
			return this.width;
		}

		@Override
		public int height() {
			return this.height;
		}

		@Override
		public List<TextureAtlasSprite> sprites() {
			return this.sprites;
		}
	}
}

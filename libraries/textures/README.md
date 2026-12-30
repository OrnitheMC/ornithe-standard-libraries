# Textures API

The Textures API provides basic utilities for working with textures. Note that the API differs between Minecraft versions depending on the systems that are present in Vanilla.

## Registering and Binding Textures

The `TextureManager` class provides static methods for registering and binding namespaced textures.

```java
TextureManager {

	// registers the given texture at the given location
	static void register(NamespacedIdentifier location, Texture texture);

	// registers the given tickable texture at the given location
	static void register(NamespacedIdentifier location, TickableTexture texture);

	// registers the given dynamic texture with the given name
	static void register(String name, DynamicTexture texture);

	// returns the texture at the given location
	static Texture get(NamespacedIdentifier location);

	// binds the texture at the given location
	static void get(NamespacedIdentifier location);

}
```

## Texture Atlases in 1.6-1.7 (13w26a-14w21b)

The `SpriteRegistry` interface now accepts sprite names in the form of `NamespacedIdentifier`s. These identifiers should be created using the `ResourceLocation` factory class. While texture atlases already using namespaced locations for sprites, the only way to use namespaced IDs was to pass in the `String`-representation (e.g. `"example:cookie"`).

```java
SpriteRegistry registry = ...;

// passing a basic String like "cookie" is equivalent to passing in "minecraft:cookie"
Sprite sprite1 = registry.registerSprite("cookie");
// this method added by the Textures API accepts namespaced IDs directly
Sprite sprite2 = registry.registerSprite(ResourceLocation.of("example", "cookie"));
```

## Texture Atlases in 1.5 (13w02a-1.5.2)

The `SpriteRegistry` interface now accepts sprite names in the form of `NamespacedIdentifier`s. These identifiers should be created using the `ResourceLocation` factory class.

In addition to this, support for namespaced sprite locations was added to atlases. To fascilitate this, any sprite with a `String`-representation of a namespaced ID as the name (i.e. any sprite name with a colon character `':'`) will have a namespaced resource location (just like in 1.6+) while other sprites will use legacy resource paths (just like in 1.5-).

```java
SpriteRegistry registry = ...;

// this sprite will be read from a legacy resource path (e.g. "/textures/items/cookie.png")
Sprite sprite1 = registry.registerSprite("cookie");
// this sprite will be read from a namespaced resource location (e.g. "example:textures/items/cookie.png")
Sprite sprite2 = registry.registerSprite(ResourceLocation.of("example", "cookie"));
```

For textures and sprites at namespaced locations, metadata files are expected in 1.6+ format (i.e. JSON files with `.mcmeta` extension). For sprites with legacy resource paths, the legacy `.txt` format may be used.

## Texture Atlases in 1.4- (a1.0.1_01-1.4.7)

The Textures API provides its own texture atlas implementation. It is functionally identical to the API for 1.5.x. There are two types of texture atlas you can create. Atlases should be registered in listeners to the client-side `INIT_RESOURCE_MANAGER` event.

### Simple Texture Atlas

A simple atlas is mostly managed by the Textures API. Its sprites are registered just once, when the atlas is created. A simple atlas reloads fully synchronously.

```java
package com.example;

import net.ornithemc.osl.core.api.util.NamespacedIdentifiers;
import net.ornithemc.osl.entrypoints.api.client.ClientModInitializer;
import net.ornithemc.osl.resource.loader.api.client.ClientResourceLoaderEvents;
import net.ornithemc.osl.resource.loader.api.resource.ResourceLocation;
import net.ornithemc.osl.textures.api.texture.TextureManager;
import net.ornithemc.osl.textures.api.texture.atlas.TextureAtlas;

public class ExampleInitializer implements ClientModInitializer {

	@Override
	public void initClient() {
		ClientResourceLoaderEvents.INIT_RESOURCE_MANAGER.register(resourceManager -> {
			NamespacedIdentifier id = ResourceLocation.of("example", "textures/atlas/cookies.png");
			TextureAtlas simpleAtlas = TextureAtlas.simple("textures/cookies/", registry -> {
				// use the given registry to register all sprites for this atlas
			});
			
			// register the atlas to handle ticking (for animations) and reloading
			TextureManager.register(id, simpleAtlas);
		});
	}
}
```

### Manageable Texture Atlas

A manageable atlas is not managed by the Textures API, so you must handle reloading it yourself. Its sprites must be registered anew with each reload. A manageable atlas can reload and stitch its sprites asynchronously, doing only the texture uploading synchronously.

```java
package com.example;

import net.ornithemc.osl.core.api.util.NamespacedIdentifiers;
import net.ornithemc.osl.entrypoints.api.client.ClientModInitializer;
import net.ornithemc.osl.resource.loader.api.client.ClientResourceLoaderEvents;
import net.ornithemc.osl.resource.loader.api.resource.ResourceLocation;
import net.ornithemc.osl.resource.loader.api.resource.reload.ResourceReloader;
import net.ornithemc.osl.textures.api.texture.TextureManager;
import net.ornithemc.osl.textures.api.texture.atlas.TextureAtlas;

public class ExampleInitializer implements ClientModInitializer {

	@Override
	public void initClient() {
		ClientResourceLoaderEvents.INIT_RESOURCE_MANAGER.register(resourceManager -> {
			NamespacedIdentifier id = ResourceLocation.of("example", "textures/atlas/cookies.png");
			ManageableTextureAtlas manageableAtlas = TextureAtlas.manageable("textures/cookies/");
			ResourceReloader atlasReloader = new ExampleAtlasReloader(manageableAtlas);

			TextureManager.register(id, manageableAtlas);
			resourceManager.registerReloader(ExampleAtlasReloader.ID, atlasReloader);
		});
	}
}
```

```java
package com.example;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.core.api.util.NamespacedIdentifiers;
import net.ornithemc.osl.resource.loader.api.resource.manager.ResourceManager;
import net.ornithemc.osl.resource.loader.api.resource.reload.SimpleResourceReloader;
import net.ornithemc.osl.textures.api.texture.atlas.ManageableTextureAtlas;
import net.ornithemc.osl.textures.api.texture.atlas.ManageableTextureAtlas.Preparations;

public class ExampleAtlasReloader implements SimpleResourceReloader<ManageableTextureAtlas.Preparations> {

	public static final NamespacedIdentifier ID = NamespacedIdentifiers.from("example", "cookies");

	private final ManageableTextureAtlas atlas;

	public ExampleAtlasReloader(ManageableTextureAtlas atlas) {
		this.atlas = atlas;
	}

	@Override
	public Preparations reloadResources(ResourceManager resourceManager) {
		return this.atlas.reloadAndStitch(resourceManager, registry -> {
			// use the given registry to register all sprites for this atlas
		});
	}

	@Override
	public void applyResources(Preparations preparations, ResourceManager resourceManager) {
		this.atlas.applyAndUpload(preparations);
	}
}
```

Similar to the API in 1.5.x, The `SpriteRegistry` interface accepts sprite names in the form of `String`s as well as `NamespacedIdentifier`s. Identifiers should be created using the `ResourceLocation` factory class.

```java
SpriteRegistry registry = ...;

// this sprite will be read from a legacy resource path (e.g. "/textures/items/cookie.png")
Sprite sprite1 = registry.registerSprite("cookie");
// this sprite will be read from a namespaced resource location (e.g. "example:textures/items/cookie.png")
Sprite sprite2 = registry.registerSprite(ResourceLocation("example", "cookie"));
```

For textures and sprites at namespaced locations, metadata files are expected in 1.6+ format (i.e. JSON files with `.mcmeta` extension). For sprites with legacy resource paths, the legacy `.txt` format may be used.

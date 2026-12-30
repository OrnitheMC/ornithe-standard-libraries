# Items Rendering API

The Items Rendering API provides basic utilities for rendering items. Note that the API differs between Minecraft versions depending on the systems that are present in Vanilla.

## Item Sprites in 1.7- (a1.0.1_01-1.7.10)

First you must register all the sprites for your item. If your item uses just a single sprite, you can simply set the sprite name when you construct the item, and the sprite will be loaded automatically. You can use a namespaced ID if you prefer namespaced resource management in 1.5 and below.

```java
// simple name for legacy resource paths
new ExampleItem().setSpriteName("cookie")

// namespaced ID for namespace resource locations
new ExampleItem().setSpriteName(ResourceLocation.of("example", "cookie"));
```

If your item is layered and requires multiple sprites, you must also override the `loadSprites` method to register all of them, and the `getSprite` method to ensure the correct sprite is used for each layer.

```java
package com.example;

import net.minecraft.item.Item;

import net.ornithemc.textures.api.texture.atlas.Sprite;
import net.ornithemc.textures.api.texture.atlas.SpriteRegistry;

public ExampleItem extends Item {

	...

	private Sprite sprite0;
	private Sprite sprite1;

	@Override
	public boolean isLayered() {
		return true;
	}

	@Override
	public void loadSprites(SpriteRegistry registry) {
		this.sprite0 = registry.registerSprite(this.getSpriteName() + "_0");
		this.sprite1 = registry.registerSprite(this.getSpriteName() + "_1");
	}

	@Override
	public Sprite getSprite(int layer, int metadata) {
		if (layer == 0)
			return this.sprite0;
		if (layer == 1)
			return this.sprite1;

		return null;
	}
}
```

## Item Models in 1.8-1.12 (14w28a-17w46a)

You can register item models in a listener to the `REGISTER_ITEM_MODELS` event.

```java
ItemRenderingEvents.REGISTER_ITEM_MODELS.register(registry -> {
	registry.register(ExampleItems.COOKIE, NamespacedIdentifiers.from("example", "cookie"));
});
```

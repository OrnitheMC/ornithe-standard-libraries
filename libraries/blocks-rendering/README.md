# Blocks Rendering API

The Blocks Rendering API provides basic utilities for rendering blocks. Note that the API differs between Minecraft versions depending on the systems that are present in Vanilla.

## Block Renderers in 1.7- (a1.0.1_01-1.7.10)

First you must register all the sprites for your block. If your block uses just a single sprite, you can simply set the sprite name when you construct the block, and the sprite will be loaded automatically. You can use a namespaced ID if you prefer namespaced resource management in 1.5 and below.

```java
// simple name for legacy resource paths
new ExampleBlock().setSpriteName("cookie")

// namespaced ID for namespace resource locations
new ExampleBlock().setSpriteName(ResourceLocation.of("example", "cookie"));
```

If you require multiple sprites, you must also override the `loadSprites` method to register all of them, and the `getSprite` method to ensure the correct sprite is used for any block face and metadata.

```java
package com.example;

import net.minecraft.block.Block;

import net.ornithemc.textures.api.texture.atlas.Sprite;
import net.ornithemc.textures.api.texture.atlas.SpriteRegistry;

public ExampleBlock extends Block {

	...

	private Sprite topSprite;
	private Sprite sideSprite;
	private Sprite bottomSprite;

	@Override
	public void loadSprites(SpriteRegistry registry) {
		this.topSprite = registry.registerSprite(this.getSpriteName() + "_top");
		this.sideSprite = registry.registerSprite(this.getSpriteName() + "_side");
		this.bottomSprite = registry.registerSprite(this.getSpriteName() + "_bottom");
	}

	@Override
	public Sprite getSprite(int face, int metadata) {
		if (face == 1)
			return this.topSprite;
		if (face == 0)
			return this.bottomSprite;

		return this.sideSprite;
	}
}
```

If you wish to render a custom block model, you can register a block model renderer. To do this, you must override the `getRenderType` method, and register your block model renderer in a listener to the `REGISTER_BLOCK_RENDERERS` event.

```java
package com.example;

import net.ornithemc.osl.blocks.rendering.api.rendering.BlockModelRendererRegistry;
import net.ornithemc.osl.blocks.rendering.api.rendering.BlockRenderingEvents;
import net.ornithemc.osl.entrypoints.api.client.ClientModInitializer;

public class ExampleInitializer implements ClientModInitializer {

	@Override
	public void initClient() {
		BlockRenderingEvents.REGISTER_BLOCK_RENDERERS.register(() -> {
			BlockModelRendererRegistry.register(ExampleBlockModels.COOKIE, new CookieBlockRenderer());
		});
	}
}
```

```java
package com.example;

import net.ornithemc.osl.blocks.rendering.api.rendering.BlockModelRendererRegistry;
import net.ornithemc.osl.core.api.util.NamespacedIdentifiers;

public class ExampleBlockModels {

	public static final int COOKIE = BlockModelRendererRegistry.registerBlockModel(NamespacedIdentifiers.from("example", "cookie"));

}
```

```java
package com.example;

import net.minecraft.block.Block;

public class CookieBlock extends Block {

	...

	@Override
	public int getRenderType() {
		return ExampleBlockModels.COOKIE;
	}
}
```

```java
package com.example;

import net.minecraft.client.render.block.BlockRenderer;
import net.minecraft.world.WorldView;

import net.ornithemc.osl.blocks.rendering.api.rendering.BlockModelRenderer;

public class CookieBlockRenderer implements BlockModelRenderer<CookieBlock> {

	@Override
	public boolean isItem3d() {
		// return false if the block has a custom item sprite
		return true;
	}

	@Override
	public boolean tesselateInWorld(BlockRenderer renderer, CookieBlock block, WorldView world, int x, int y, int z) {
		...

		// return true if anything was rendered
		return true;
	}

	@Override
	public boolean renderAsItem(BlockRenderer renderer, CookieBlock block, int metadata, float brightness) {
		...

		// return true if anything was rendered
		return true;
	}
}
```

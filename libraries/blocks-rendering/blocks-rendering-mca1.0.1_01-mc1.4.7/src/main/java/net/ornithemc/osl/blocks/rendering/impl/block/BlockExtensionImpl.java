package net.ornithemc.osl.blocks.rendering.impl.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import net.minecraft.block.Block;
import net.minecraft.world.WorldView;

import net.ornithemc.osl.blocks.rendering.api.block.BlockExtension;
import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.textures.api.texture.atlas.Sprite;
import net.ornithemc.osl.textures.api.texture.atlas.SpriteRegistry;

public interface BlockExtensionImpl extends BlockExtension {

	@Override
	@Environment(EnvType.CLIENT)
	default void loadSprites(SpriteRegistry registry) {
		throw new AbstractMethodError();
	}

	@Override
	default Block setSpriteName(String name) {
		return (Block) this;
	}

	@Override
	default Block setSpriteName(NamespacedIdentifier name) {
		return (Block) this;
	}

	@Override
	@Environment(EnvType.CLIENT)
	default String getSpriteName() {
		throw new AbstractMethodError();
	}

	@Override
	@Environment(EnvType.CLIENT)
	default Sprite getSprite(int face) {
		throw new AbstractMethodError();
	}

	@Override
	@Environment(EnvType.CLIENT)
	default Sprite getSprite(int face, int metadata) {
		throw new AbstractMethodError();
	}

	@Override
	@Environment(EnvType.CLIENT)
	default Sprite getSprite(WorldView world, int x, int y, int z, int face) {
		throw new AbstractMethodError();
	}
}

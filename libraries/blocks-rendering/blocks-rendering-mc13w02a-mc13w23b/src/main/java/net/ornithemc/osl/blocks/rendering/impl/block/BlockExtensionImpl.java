package net.ornithemc.osl.blocks.rendering.impl.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import net.minecraft.block.Block;

import net.ornithemc.osl.blocks.rendering.api.block.BlockExtension;
import net.ornithemc.osl.core.api.util.NamespacedIdentifier;

public interface BlockExtensionImpl extends BlockExtension {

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
}

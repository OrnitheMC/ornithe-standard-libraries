package net.ornithemc.osl.blocks.impl.block;

import net.minecraft.block.Block;

import net.ornithemc.osl.blocks.api.block.BlockExtension;

public interface BlockExtensionImpl extends BlockExtension {

	@Override
	default Block setKey(String key) {
		throw new AbstractMethodError();
	}

	@Override
	default String getTranslationKey() {
		throw new AbstractMethodError();
	}
}

package net.ornithemc.osl.blocks.rendering.impl.block;

import net.minecraft.block.Block;

import net.ornithemc.osl.blocks.rendering.api.block.BlockExtension;
import net.ornithemc.osl.core.api.util.NamespacedIdentifier;

public interface BlockExtensionImpl extends BlockExtension {

	@Override
	default Block setSpriteName(NamespacedIdentifier name) {
		return (Block) this;
	}
}

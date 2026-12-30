package net.ornithemc.osl.blocks.rendering.api.block;

import net.minecraft.block.Block;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;

public interface BlockExtension {

	Block setSpriteName(NamespacedIdentifier name);

}

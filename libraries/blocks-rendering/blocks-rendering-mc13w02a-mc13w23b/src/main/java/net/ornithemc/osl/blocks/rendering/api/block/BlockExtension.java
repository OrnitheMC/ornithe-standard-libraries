package net.ornithemc.osl.blocks.rendering.api.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import net.minecraft.block.Block;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;

public interface BlockExtension {

	Block setSpriteName(String name);

	Block setSpriteName(NamespacedIdentifier name);

	@Environment(EnvType.CLIENT)
	String getSpriteName();

}

package net.ornithemc.osl.items.rendering.impl.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import net.ornithemc.osl.items.rendering.api.block.BlockExtension;

public interface BlockExtensionImpl extends BlockExtension {

	@Override
	@Environment(EnvType.CLIENT)
	default String getItemSpriteName() {
		throw new AbstractMethodError();
	}
}

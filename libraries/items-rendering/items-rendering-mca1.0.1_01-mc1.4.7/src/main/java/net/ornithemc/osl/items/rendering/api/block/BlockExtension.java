package net.ornithemc.osl.items.rendering.api.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface BlockExtension {

	@Environment(EnvType.CLIENT)
	String getItemSpriteName();

}

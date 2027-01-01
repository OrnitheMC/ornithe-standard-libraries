package net.ornithemc.osl.items.rendering.impl.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import net.ornithemc.osl.items.rendering.api.item.ItemStackExtension;
import net.ornithemc.osl.textures.api.texture.atlas.Sprite;

public interface ItemStackExtensionImpl extends ItemStackExtension {

	@Override
	default int getMetadata() {
		throw new AbstractMethodError();
	}

	@Override
	@Environment(EnvType.CLIENT)
	default int getAtlasType() {
		throw new AbstractMethodError();
	}

	@Override
	@Environment(EnvType.CLIENT)
	default Sprite getSprite() {
		throw new AbstractMethodError();
	}
}

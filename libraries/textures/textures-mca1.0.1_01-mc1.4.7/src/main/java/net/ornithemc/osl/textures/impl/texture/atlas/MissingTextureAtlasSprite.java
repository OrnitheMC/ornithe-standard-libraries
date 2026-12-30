package net.ornithemc.osl.textures.impl.texture.atlas;

import net.ornithemc.osl.core.api.util.NamespacedIdentifiers;
import net.ornithemc.osl.textures.impl.texture.TextureUtil;

public final class MissingTextureAtlasSprite extends TextureAtlasSprite {

	MissingTextureAtlasSprite() {
		super(SpriteName.of(NamespacedIdentifiers.from("missingno")), 16, 16);
	}

	@Override
	public void uploadFirstFrame() {
		this.setFrames(new int[][] { TextureUtil.MISSING_TEXTURE_IMAGE });
		super.uploadFirstFrame();
	}
}

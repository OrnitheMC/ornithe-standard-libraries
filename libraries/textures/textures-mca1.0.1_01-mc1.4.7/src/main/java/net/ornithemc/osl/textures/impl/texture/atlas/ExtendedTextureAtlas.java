package net.ornithemc.osl.textures.impl.texture.atlas;

import net.minecraft.client.render.vertex.Tesselator;

import net.ornithemc.osl.resource.loader.api.resource.ResourcePath;
import net.ornithemc.osl.textures.api.texture.atlas.ManageableTextureAtlas;
import net.ornithemc.osl.textures.api.texture.atlas.Sprite;
import net.ornithemc.osl.textures.api.texture.atlas.SpriteLoader;

public class ExtendedTextureAtlas extends SimpleTextureAtlas {

	private final String original;
	private final ScaledTextureTesselator tesselator;

	private int width;
	private int height;

	public ExtendedTextureAtlas(String directory, String original, SpriteLoader sprites) {
		super(directory, sprites);

		original = ResourcePath.relative(original);

		if (this.getSprite(original) != this.getMissingTexture()) {
			throw new IllegalStateException("Illegal sprite '" + original + "' for " + directory + "-atlas");
		}

		this.original = original;
		this.tesselator = new ScaledTextureTesselator(Tesselator.INSTANCE);

		this.registerSprite(this.original);
	}

	public String getOriginal() {
		return this.original;
	}

	public Tesselator getTesselator() {
		return this.tesselator;
	}

	public int width() {
		return this.width;
	}

	public int height() {
		return this.height;
	}

	@Override
	public void applyAndUpload(ManageableTextureAtlas.Preparations preparations) {
		super.applyAndUpload(preparations);

		this.width = preparations.width();
		this.height = preparations.height();

		Sprite atlas = this.getSprite(this.original);

		if (atlas != null) {
			this.tesselator.rescale(atlas.width(), atlas.height(), preparations.width(), preparations.height());
		}
	}

	@Override
	String getSpritePath(String name) {
		return this.original.equals(name) ? this.original : super.getSpritePath(name);
	}

	@Override
	String getSpriteMetadataPath(String name) {
		return this.original.equals(name) ? "." : super.getSpriteMetadataPath(name);
	}
}

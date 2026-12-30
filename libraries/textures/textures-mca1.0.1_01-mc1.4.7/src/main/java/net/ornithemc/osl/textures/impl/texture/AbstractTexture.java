package net.ornithemc.osl.textures.impl.texture;

import net.ornithemc.osl.textures.api.texture.Texture;

public abstract class AbstractTexture implements Texture {

	protected int id = -1;
	protected boolean blur;
	protected boolean mipmap;
	protected boolean prevBlur;
	protected boolean prevMipmap;

	@Override
	public int id() {
		if (this.id == -1) {
			this.id = TextureUtil.generate();
		}

		return this.id;
	}

	public void bind() {
		if (this.id != -1) {
			TextureUtil.bind(this.id);
		}
	}

	public void delete() {
		if (this.id != -1) {
			TextureUtil.delete(this.id);
			this.id = -1;
		}
	}

	public void pushFilter(boolean blur, boolean mipmap) {
		this.prevBlur = this.blur;
		this.prevMipmap = this.mipmap;

		this.setFilter(blur, mipmap);
	}

	public void popFilter() {
		this.setFilter(this.prevBlur, this.prevMipmap);
	}

	public void setFilter(boolean blur, boolean mipmap) {
		this.blur = blur;
		this.mipmap = mipmap;

		TextureUtil.setFilter(blur, mipmap);
	}
}

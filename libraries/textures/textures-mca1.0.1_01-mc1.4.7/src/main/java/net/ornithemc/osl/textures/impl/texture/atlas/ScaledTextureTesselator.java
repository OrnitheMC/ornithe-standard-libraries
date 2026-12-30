package net.ornithemc.osl.textures.impl.texture.atlas;

import net.minecraft.client.render.vertex.Tesselator;

import net.ornithemc.osl.textures.impl.mixin.client.TesselatorAccess;

public class ScaledTextureTesselator extends Tesselator {

	private final Tesselator tesselator;

	private int originalWidth;
	private int originalHeight;
	private int scaledWidth;
	private int scaledHeight;

	public ScaledTextureTesselator(Tesselator tesselator) {
		this(tesselator, 256, 256);
	}

	public ScaledTextureTesselator(Tesselator tesselator, int width, int height) {
		super(0);

		this.tesselator = tesselator;

		this.rescale(width, height);
	}

	public void rescale(int width, int height) {
		this.rescale(this.originalWidth, this.originalHeight, width, height);
	}

	public void rescale(int owidth, int oheight, int swidth, int sheight) {
		this.originalWidth = owidth;
		this.originalHeight = oheight;
		this.scaledWidth = swidth;
		this.scaledHeight = sheight;
	}

	@Override
	public void begin() {
		this.tesselator.begin();
	}

	@Override
	public void begin(int drawMode) {
		this.tesselator.begin(drawMode);
	}

	@Override
	public int end() {
		return this.tesselator.end();
	}

//	@Override
	public void m_70070273() {
		((TesselatorAccess) this.tesselator).osl$textures$end();;
	}

	@Override
	public void texture(double u, double v) {
		this.tesselator.texture(u * this.originalWidth / this.scaledWidth, v * this.originalHeight / this.scaledHeight);
	}

	@Override
	public void brightness(int brightness) {
		this.tesselator.brightness(brightness);
	}

	@Override
	public void color(float r, float g, float b) {
		this.tesselator.color(r, g, b);
	}

	@Override
	public void color(float r, float g, float b, float a) {
		this.tesselator.color(r, g, b, a);
	}

	@Override
	public void color(int r, int g, int b) {
		this.tesselator.color(r, g, b);
	}

	@Override
	public void color(int r, int g, int b, int a) {
		this.tesselator.color(r, g, b, a);
	}

	@Override
	public void vertex(double x, double y, double z, double u, double v) {
		this.tesselator.vertex(x, y, z, u * this.originalWidth / this.scaledWidth, v * this.originalHeight / this.scaledHeight);
	}

	@Override
	public void vertex(double x, double y, double z) {
		this.tesselator.vertex(x, y, z);
	}

	@Override
	public void color(int rgb) {
		this.tesselator.color(rgb);
	}

	@Override
	public void color(int rgb, int a) {
		this.tesselator.color(rgb, a);
	}

	@Override
	public void uncolored() {
		this.tesselator.uncolored();
	}

	@Override
	public void normal(float x, float y, float z) {
		this.tesselator.normal(x, y, z);
	}

	@Override
	public void offset(double offsetX, double offsetY, double offsetZ) {
		this.tesselator.offset(offsetX, offsetY, offsetZ);
	}

	@Override
	public void addOffset(float offsetX, float offsetY, float offsetZ) {
		this.tesselator.addOffset(offsetX, offsetY, offsetZ);
	}
}

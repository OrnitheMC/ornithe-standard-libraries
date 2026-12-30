package net.ornithemc.osl.textures.impl.texture.atlas;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import net.ornithemc.osl.core.impl.util.math.Mth;

public class Stitcher {

	private static int smallestFittingMinTexel(int size) {
		return smallestFittingMinTexel(size, 0);
	}

	private static int smallestFittingMinTexel(int size, int mipLevel) {
		return (size >> mipLevel) + ((size & (1 << mipLevel) - 1) == 0 ? 0 : 1) << mipLevel;
	}

	private final Set<Holder> sprites = new HashSet<>(256);
	private final List<Region> regions = new ArrayList<>(256);
	private final int maxWidth;
	private final int maxHeight;

	private int width;
	private int height;

	public Stitcher(int maxWidth, int maxHeight) {
		this.maxWidth = maxWidth;
		this.maxHeight = maxHeight;
	}

	public int getWidth() {
		return this.width;
	}

	public int getHeight() {
		return this.height;
	}

	public void registerSprite(TextureAtlasSprite sprite) {
		this.sprites.add(new Holder(sprite));
	}

	public void stitch() {
		Holder[] sprites = this.sprites.toArray(new Holder[this.sprites.size()]);
		Arrays.sort(sprites);

		for (Holder sprite : sprites) {
			if (!this.addSprite(sprite)) {
				throw new StitcherException(
					sprite.getSprite(),
					this.sprites.stream().map(Holder::getSprite).collect(Collectors.toList())
				);
			}
		}

		this.width = Mth.smallestEncompassingPowerOfTwo(this.width);
		this.height = Mth.smallestEncompassingPowerOfTwo(this.height);
	}

	private boolean addSprite(Holder holder) {
		TextureAtlasSprite sprite = holder.getSprite();
		boolean square = sprite.width() == sprite.height();

		for (int i = 0; i < this.regions.size(); i++) {
			Region region = this.regions.get(i);

			if (this.addSpriteToRegion(region, holder)) {
				return true;
			}

			if (!square) {
				holder.toggleRotated();

				if (this.addSpriteToRegion(region, holder)) {
					return true;
				}

				holder.toggleRotated();
			}
		}

		return this.expandAndAddSprite(holder);
	}

	private boolean addSpriteToRegion(Region region, Holder sprite) {
		if (region.sprite != null) {
			return false;
		}

		int spriteWidth = sprite.getWidth();
		int spriteHeight = sprite.getHeight();

		if (spriteWidth > region.width || spriteHeight > region.height) {
			return false;
		}

		if (spriteWidth == region.width && spriteHeight == region.height) {
			region.sprite = sprite;
			return true;
		}

		if (region.children == null) {
			region.children = new ArrayList<>(1);
			region.children.add(new Region(region.x, region.y, spriteWidth, spriteHeight));

			int remainingWidth = region.width - spriteWidth;
			int remainingHeight = region.height - spriteHeight;

			if (remainingHeight > 0 && remainingWidth > 0) {
				int availableWidth = Math.max(region.height, remainingWidth);
				int availableHeight = Math.max(region.width, remainingHeight);

				if (availableWidth >= availableHeight) {
					region.children.add(new Region(region.x, region.y + spriteHeight, spriteWidth, remainingHeight));
					region.children.add(new Region(region.x + spriteWidth, region.y, remainingWidth, region.height));
				} else {
					region.children.add(new Region(region.x + spriteWidth, region.y, remainingWidth, spriteHeight));
					region.children.add(new Region(region.x, region.y + spriteHeight, region.width, remainingHeight));
				}
			} else if (remainingWidth == 0) {
				region.children.add(new Region(region.x, region.y + spriteHeight, spriteWidth, remainingHeight));
			} else if (remainingHeight == 0) {
				region.children.add(new Region(region.x + spriteWidth, region.y, remainingWidth, spriteHeight));
			}
		}

		for (Region child : region.children) {
			if (this.addSpriteToRegion(child, sprite)) {
				return true;
			}
		}

		return false;
	}

	private boolean expandAndAddSprite(Holder sprite) {
		int minSpriteLength = Math.min(sprite.getWidth(), sprite.getHeight());

		int totalWidth = Mth.smallestEncompassingPowerOfTwo(this.width);
		int totalHeight = Mth.smallestEncompassingPowerOfTwo(this.height);
		int requiredWidth = Mth.smallestEncompassingPowerOfTwo(this.width + minSpriteLength);
		int requiredHeight = Mth.smallestEncompassingPowerOfTwo(this.height + minSpriteLength);

		boolean canExpandWidth = requiredWidth <= this.maxWidth;
		boolean canExpandHeight = requiredHeight <= this.maxHeight;

		if (!canExpandWidth && !canExpandHeight) {
			return false;
		}

		boolean expandWidth = canExpandWidth && totalWidth != requiredWidth;
		boolean expandHeight = canExpandHeight && totalHeight != requiredHeight;

		boolean addRegionToTheRight;

		if (expandWidth ^ expandHeight) {
			addRegionToTheRight = expandWidth;
		} else {
			addRegionToTheRight = canExpandWidth && totalWidth <= totalHeight;
		}

		Region region;

		if (addRegionToTheRight) {
			if (sprite.getWidth() > sprite.getHeight()) {
				sprite.toggleRotated();
			}

			if (this.height == 0) {
				this.height = sprite.getHeight();
			}

			region = new Region(this.width, 0, sprite.getWidth(), this.height);
			this.width = this.width + sprite.getWidth();
		} else {
			region = new Region(0, this.height, this.width, sprite.getHeight());
			this.height = this.height + sprite.getHeight();
		}

		this.regions.add(region);
		this.addSpriteToRegion(region, sprite);

		return true;
	}

	public List<TextureAtlasSprite> collectSprites() {
		List<TextureAtlasSprite> sprites = new ArrayList<>();

		for (Region region : this.regions) {
			this.collectSprites(region, sprites);
		}

		return sprites;
	}

	private void collectSprites(Region region, Collection<TextureAtlasSprite> sprites) {
		if (region.sprite != null) {
			TextureAtlasSprite sprite = region.sprite.getSprite();

			sprite.init(this.width, this.height, region.getX(), region.getY(), region.sprite.isRotated());
			sprites.add(sprite);
		} else if (region.children != null) {
			for (Region child : region.children) {
				this.collectSprites(child, sprites);
			}
		}
	}

	public static class Region {

		private final int x;
		private final int y;
		private final int width;
		private final int height;
		private List<Region> children;
		private Holder sprite;

		public Region(int x, int y, int width, int height) {
			this.x = x;
			this.y = y;
			this.width = width;
			this.height = height;
		}

		public Holder getSprite() {
			return this.sprite;
		}

		public int getX() {
			return this.x;
		}

		public int getY() {
			return this.y;
		}

		@Override
		public String toString() {
			return "Slot{originX=" + this.x + ", originY=" + this.y + ", width=" + this.width + ", height=" + this.height + ", texture=" + this.sprite + ", subSlots=" + this.children + '}';
		}
	}

	public static class Holder implements Comparable<Holder> {

		private final TextureAtlasSprite sprite;
		private final int width;
		private final int height;

		private boolean rotated;

		public Holder(TextureAtlasSprite sprite) {
			this.sprite = sprite;
			this.width = sprite.width();
			this.height = sprite.height();
			this.rotated = Stitcher.smallestFittingMinTexel(this.height) > Stitcher.smallestFittingMinTexel(this.width);
		}

		public TextureAtlasSprite getSprite() {
			return this.sprite;
		}

		public int getWidth() {
			int width = this.rotated ? this.height : this.width;
			return Stitcher.smallestFittingMinTexel(width);
		}

		public int getHeight() {
			int height = this.rotated ? this.width : this.height;
			return Stitcher.smallestFittingMinTexel(height);
		}

		public void toggleRotated() {
			this.rotated = !this.rotated;
		}

		public boolean isRotated() {
			return this.rotated;
		}

		@Override
		public String toString() {
			return "Holder{width=" + this.width + ", height=" + this.height + '}';
		}

		@Override
		public int compareTo(Holder that) {
			int c = -Integer.compare(this.getHeight(), that.getHeight());

			if (c == 0) {
				c = -Integer.compare(this.getWidth(), that.getWidth());
			}
			if (c == 0) {
				boolean thisHasSpriteName = this.sprite.getName() != null;
				boolean thatHasSpriteName = that.sprite.getName() != null;

				if (thisHasSpriteName && thatHasSpriteName) {
					c = this.sprite.getName().compareTo(that.sprite.getName());
				} else if (thisHasSpriteName) {
					c = 1;
				} else if (thatHasSpriteName) {
					c = -1;
				}
			}

			return c;
		}
	}
}

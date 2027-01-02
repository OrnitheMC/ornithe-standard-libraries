package net.ornithemc.osl.items.rendering.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.blocks.rendering.impl.BlocksAtlas;
import net.ornithemc.osl.items.rendering.impl.ItemsAtlas;
import net.ornithemc.osl.textures.api.texture.atlas.Sprite;
import net.ornithemc.osl.textures.impl.texture.atlas.ExtendedTextureAtlas;

@Mixin(ItemRenderer.class)
public class ItemRendererMixin {

	@Unique
	private Tesselator scaledTesselator = Tesselator.INSTANCE;

	@Unique
	private int atlasType;
	@Unique
	private Sprite customSprite;

	@WrapOperation(
		method = "*",
		require = 0,
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/item/ItemStack;getSpriteIndex()I"
		)
	)
	private int osl$items$getCustomSprite(ItemStack item, Operation<Integer> op) {
		this.atlasType = item.getAtlasType();
		this.customSprite = item.getSprite();
		return op.call(item);
	}

	@WrapOperation(
		method = "*",
		require = 0,
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/item/Item;getSpriteIndex(II)I"
		)
	)
	private int osl$items$getCustomSprite(Item item, int metadata, int layer, Operation<Integer> op) {
		this.atlasType = item.getAtlasType();
		this.customSprite = item.getSprite(metadata, layer);
		return op.call(item, metadata, layer);
	}

	@ModifyExpressionValue(
		method = "render",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/render/block/BlockRenderer;isItem3d(I)Z"
		)
	)
	private boolean osl$items$fixCheckRenderAsBlock1(boolean item3d) {
		return item3d && this.atlasType == Item.ATLAS_BLOCKS;
	}

	@Conditional(minecraftVersion = @Version("<b1.9-pre2"))
	@Inject(
		method = "render",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$items$useCustomAtlas1(CallbackInfo ci, @Local ItemEntity entity, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		int atlasType = entity.getItem().getAtlasType();

		if (atlasType == Item.ATLAS_BLOCKS) {
			atlasRef.set(BlocksAtlas.INSTANCE);
		} else if (atlasType == Item.ATLAS_ITEMS) {
			atlasRef.set(ItemsAtlas.INSTANCE);
		}
	}

	@Conditional(minecraftVersion = @Version("<b1.9-pre2"))
	@Inject(
		method = "render",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/item/ItemStack;getSpriteIndex()I",
			shift = Shift.AFTER
		)
	)
	private void osl$items$useCustomSprite1(CallbackInfo ci, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		spriteRef.set(this.customSprite);
	}

	@Conditional(minecraftVersion = @Version("<b1.9-pre2"))
	@Expression("? % 16 * 16")
	@ModifyExpressionValue(
		method = "render",
		at = @At(
			value = "MIXINEXTRAS:EXPRESSION"
		)
	)
	private int osl$items$useCustomSpriteX1(int x, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			x = sprite.x();
		}

		return x;
	}

	@Conditional(minecraftVersion = @Version("<b1.9-pre2"))
	@Expression("? / 16 * 16")
	@ModifyExpressionValue(
		method = "render",
		at = @At(
			value = "MIXINEXTRAS:EXPRESSION"
		)
	)
	private int osl$items$useCustomSpriteY1(int y, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			y = sprite.y();
		}

		return y;
	}

	@Conditional(minecraftVersion = @Version("<b1.9-pre2"))
	@ModifyConstant(
		method = "render",
		constant = @Constant(
			intValue = ItemsAtlas.ORIGINAL_SPRITE_SIZE,
			ordinal = 4
		)
	)
	private int osl$items$updateSpriteWidth1(int spriteWidth, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			spriteWidth = sprite.width();
		}

		return spriteWidth;
	}

	@Conditional(minecraftVersion = @Version("<b1.9-pre2"))
	@ModifyConstant(
		method = "render",
		constant = @Constant(
			intValue = ItemsAtlas.ORIGINAL_SPRITE_SIZE,
			ordinal = 9
		)
	)
	private int osl$items$updateSpriteHeight1(int spriteHeight, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			spriteHeight = sprite.height();
		}

		return spriteHeight;
	}

	@Conditional(minecraftVersion = @Version(">=b1.9-pre2"))
	@Inject(
		method = "renderInWorld",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$items$useCustomAtlasAndSprite1(CallbackInfo ci, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		if (this.atlasType == Item.ATLAS_BLOCKS) {
			atlasRef.set(BlocksAtlas.INSTANCE);
			spriteRef.set(this.customSprite);
		} else if (this.atlasType == Item.ATLAS_ITEMS) {
			atlasRef.set(ItemsAtlas.INSTANCE);
			spriteRef.set(this.customSprite);
		}
	}

	@Conditional(minecraftVersion = @Version(">=b1.9-pre2"))
	@Expression("? % 16 * 16")
	@ModifyExpressionValue(
		method = "renderInWorld",
		at = @At(
			value = "MIXINEXTRAS:EXPRESSION"
		)
	)
	private int osl$items$useCustomSpriteX2(int x, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			x = sprite.x();
		}

		return x;
	}

	@Conditional(minecraftVersion = @Version(">=b1.9-pre2"))
	@Expression("? / 16 * 16")
	@ModifyExpressionValue(
		method = "renderInWorld",
		at = @At(
			value = "MIXINEXTRAS:EXPRESSION"
		)
	)
	private int osl$items$useCustomSpriteY2(int y, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			y = sprite.y();
		}

		return y;
	}

	@Conditional(minecraftVersion = @Version(">=b1.9-pre2"))
	@ModifyConstant(
		method = "renderInWorld",
		constant = @Constant(
			intValue = ItemsAtlas.ORIGINAL_SPRITE_SIZE,
			ordinal = 4
		)
	)
	private int osl$items$updateSpriteWidth2(int spriteWidth, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			spriteWidth = sprite.width();
		}

		return spriteWidth;
	}

	@Conditional(minecraftVersion = @Version(">=b1.9-pre2"))
	@ModifyConstant(
		method = "renderInWorld",
		constant = @Constant(
			intValue = ItemsAtlas.ORIGINAL_SPRITE_SIZE,
			ordinal = 9
		)
	)
	private int osl$items$updateSpriteHeight2(int spriteHeight, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			spriteHeight = sprite.height();
		}

		return spriteHeight;
	}

	@Conditional(minecraftVersion = @Version("<b1.5"))
	@Inject(
		method = "renderGuiItem",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$items$useCustomAtlasAndSprite2(CallbackInfo ci, @Local ItemStack item, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		if (item != null) { // why the fuck can item be null, mojang?
			this.atlasType = item.getAtlasType();

			if (this.atlasType == Item.ATLAS_BLOCKS) {
				atlasRef.set(BlocksAtlas.INSTANCE);
			} else if (this.atlasType == Item.ATLAS_ITEMS) {
				atlasRef.set(ItemsAtlas.INSTANCE);
			}
		}
	}

	@Conditional(minecraftVersion = @Version(">=b1.5 <12w34a"))
	@Inject(
		method = "renderGuiItem",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$items$useCustomAtlasAndSprite3(CallbackInfo ci, @Local(ordinal = 0) int item, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		this.atlasType = Item.BY_ID[item].getAtlasType();

		if (this.atlasType == Item.ATLAS_BLOCKS) {
			atlasRef.set(BlocksAtlas.INSTANCE);
			spriteRef.set(this.customSprite);
		} else if (this.atlasType == Item.ATLAS_ITEMS) {
			atlasRef.set(ItemsAtlas.INSTANCE);
			spriteRef.set(this.customSprite);
		}
	}

	@Conditional(minecraftVersion = @Version(">=12w34a"))
	@Inject(
		method = "renderGuiItem",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$items$useCustomAtlas2(CallbackInfo ci, @Local ItemStack item, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		this.atlasType = item.getAtlasType();

		if (this.atlasType == Item.ATLAS_BLOCKS) {
			atlasRef.set(BlocksAtlas.INSTANCE);
		} else if (this.atlasType == Item.ATLAS_ITEMS) {
			atlasRef.set(ItemsAtlas.INSTANCE);
		}
	}

	@Conditional(minecraftVersion = @Version("<b1.5"))
	@Inject(
		method = "renderGuiItem",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/item/ItemStack;getSpriteIndex()I",
			ordinal = 0,
			shift = Shift.AFTER
		)
	)
	private void osl$items$useCustomSprite2(CallbackInfo ci, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		spriteRef.set(this.customSprite);
	}

	@Conditional(minecraftVersion = @Version(">=12w01a"))
	@Inject(
		method = "renderGuiItem",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/item/Item;getSpriteIndex(II)I",
			shift = Shift.AFTER
		)
	)
	private void osl$items$useCustomSprite3(CallbackInfo ci, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		spriteRef.set(this.customSprite);
	}

	@Conditional(minecraftVersion = @Version(">=12w34a"))
	@Inject(
		method = "renderGuiItem",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/item/ItemStack;getSpriteIndex()I",
			shift = Shift.AFTER
		)
	)
	private void osl$items$useCustomSprite4(CallbackInfo ci, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		spriteRef.set(this.customSprite);
	}

	@ModifyExpressionValue(
		method = "renderGuiItem",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/render/block/BlockRenderer;isItem3d(I)Z"
		)
	)
	private boolean osl$items$fixCheckRenderAsBlock2(boolean item3d) {
		return item3d && this.atlasType == Item.ATLAS_BLOCKS;
	}

	@Conditional(minecraftVersion = @Version("<b1.5"))
	@Definition(
		id = "getSpriteIndex",
		method = "Lnet/minecraft/item/ItemStack;getSpriteIndex()I"
	)
	@Expression("?.getSpriteIndex() >= 0")
	@ModifyExpressionValue(
		method = "renderGuiItem",
		at = @At(
			value = "MIXINEXTRAS:EXPRESSION"
		)
	)
	private boolean osl$items$fixSpriteExistsCheck1(boolean spriteExists, @Local ItemStack item) {
		return spriteExists || (item.getSpriteIndex() == Item.CUSTOM_SPRITE && this.customSprite != null);
	}

	@Conditional(minecraftVersion = @Version(">=b1.5 <12w34a"))
	@Definition(
		id = "sprite",
		local = @Local(
			type = int.class,
			ordinal = 2
		)
	)
	@Expression("sprite >= 0")
	@ModifyExpressionValue(
		method = "renderGuiItem",
		at = @At(
			value = "MIXINEXTRAS:EXPRESSION"
		)
	)
	private boolean osl$items$fixSpriteExistsCheck2(boolean spriteExists, @Local(ordinal = 2) int sprite) {
		return spriteExists || (sprite == Item.CUSTOM_SPRITE && this.customSprite != null);
	}

	@Conditional(minecraftVersion = @Version(">=12w34a"))
	@Definition(
		id = "sprite",
		local = @Local(
			type = int.class,
			ordinal = 4
		)
	)
	@Expression("sprite >= 0")
	@ModifyExpressionValue(
		method = "renderGuiItem",
		at = @At(
			value = "MIXINEXTRAS:EXPRESSION"
		)
	)
	private boolean osl$items$fixSpriteExistsCheck3(boolean spriteExists, @Local(ordinal = 4) int sprite) {
		return spriteExists || (sprite == Item.CUSTOM_SPRITE && this.customSprite != null);
	}

// we re-scale the coordinates again with a special Tesselator
// this simplifies things as otherwise we'd have to redirect
// a lot of uses of the constant 256.0F in a lot of methods
/*
	@ModifyConstant(
		method = "renderGuiItem",
		constant = {
			@Constant(
				floatValue = ItemsAtlas.ORIGINAL_ATLAS_SIZE,
				ordinal = 0
			),
			@Constant(
				floatValue = ItemsAtlas.ORIGINAL_ATLAS_SIZE,
				ordinal = 1
			)
		}
	)
	private float osl$items$updateAtlasWidth(float atlasWidth, @Share("osl$items$atlas") LocalRef<ExtendedVanillaAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		ExtendedVanillaAtlas atlas = atlasRef.get();

		if (atlas != null) {
			atlasWidth = atlas.width();
		}

		return atlasWidth;
	}

	@ModifyConstant(
		method = "renderGuiItem",
		constant = {
			@Constant(
				floatValue = ItemsAtlas.ORIGINAL_ATLAS_SIZE,
				ordinal = 2
			),
			@Constant(
				floatValue = ItemsAtlas.ORIGINAL_ATLAS_SIZE,
				ordinal = 3
			)
		}
	)
	private float osl$items$updateAtlasHeight(float atlasHeight, @Share("osl$items$atlas") LocalRef<ExtendedVanillaAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		ExtendedVanillaAtlas atlas = atlasRef.get();

		if (atlas != null) {
			atlasHeight = atlas.height();
		}

		return atlasHeight;
	}
*/
	@Expression("? % 16 * 16")
	@ModifyExpressionValue(
		method = "renderGuiItem",
		at = @At(
			value = "MIXINEXTRAS:EXPRESSION"
		)
	)
	private int osl$items$useCustomSpriteX3(int x, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			x = sprite.x();
		}

		return x;
	}

	@Expression("? / 16 * 16")
	@ModifyExpressionValue(
		method = "renderGuiItem",
		at = @At(
			value = "MIXINEXTRAS:EXPRESSION"
		)
	)
	private int osl$items$useCustomSpriteY3(int y, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			y = sprite.y();
		}

		return y;
	}

	@Conditional(minecraftVersion = @Version("<b1.5"))
	@ModifyConstant(
		method = "renderGuiItem",
		constant = @Constant(
			intValue = ItemsAtlas.ORIGINAL_SPRITE_SIZE,
			ordinal = 4
		)
	)
	private int osl$items$updateSpriteWidth3(int spriteWidth, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			spriteWidth = sprite.width();
		}

		return spriteWidth;
	}

	@Conditional(minecraftVersion = @Version("<b1.5"))
	@ModifyConstant(
		method = "renderGuiItem",
		constant = @Constant(
			intValue = ItemsAtlas.ORIGINAL_SPRITE_SIZE,
			ordinal = 5
		)
	)
	private int osl$items$updateSpriteHeight3(int spriteHeight, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			spriteHeight = sprite.height();
		}

		return spriteHeight;
	}

	@Conditional(minecraftVersion = @Version(">=b1.5 <b1.7"))
	@ModifyConstant(
		method = "renderGuiItem",
		constant = @Constant(
			intValue = ItemsAtlas.ORIGINAL_SPRITE_SIZE,
			ordinal = 5
		)
	)
	private int osl$items$updateSpriteWidth4(int spriteWidth, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			spriteWidth = sprite.width();
		}

		return spriteWidth;
	}

	@Conditional(minecraftVersion = @Version(">=b1.5 <b1.7"))
	@ModifyConstant(
		method = "renderGuiItem",
		constant = @Constant(
			intValue = ItemsAtlas.ORIGINAL_SPRITE_SIZE,
			ordinal = 6
		)
	)
	private int osl$items$updateSpriteHeight4(int spriteHeight, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			spriteHeight = sprite.height();
		}

		return spriteHeight;
	}

	@Conditional(minecraftVersion = @Version(">=b1.7 <b1.9-pre2"))
	@ModifyConstant(
		method = "renderGuiItem",
		constant = @Constant(
			intValue = ItemsAtlas.ORIGINAL_SPRITE_SIZE,
			ordinal = 6
		)
	)
	private int osl$items$updateSpriteWidth5(int spriteWidth, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			spriteWidth = sprite.width();
		}

		return spriteWidth;
	}

	@Conditional(minecraftVersion = @Version(">=b1.7 <b1.9-pre2"))
	@ModifyConstant(
		method = "renderGuiItem",
		constant = @Constant(
			intValue = ItemsAtlas.ORIGINAL_SPRITE_SIZE,
			ordinal = 7
		)
	)
	private int osl$items$updateSpriteHeight5(int spriteHeight, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			spriteHeight = sprite.height();
		}

		return spriteHeight;
	}

	@Conditional(minecraftVersion = @Version(">=b1.9-pre2 <12w01a"))
	@ModifyConstant(
		method = "renderGuiItem",
		constant = {
			@Constant(
				intValue = ItemsAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 6
			),
			@Constant(
				intValue = ItemsAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 12
			),
			@Constant(
				intValue = ItemsAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 19
			)
		}
	)
	private int osl$items$updateSpriteWidth6(int spriteWidth, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			spriteWidth = sprite.width();
		}

		return spriteWidth;
	}

	@Conditional(minecraftVersion = @Version(">=b1.9-pre2 <12w01a"))
	@ModifyConstant(
		method = "renderGuiItem",
		constant = {
			@Constant(
				intValue = ItemsAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 7
			),
			@Constant(
				intValue = ItemsAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 13
			),
			@Constant(
				intValue = ItemsAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 20
			)
		}
	)
	private int osl$items$updateSpriteHeight6(int spriteHeight, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			spriteHeight = sprite.height();
		}

		return spriteHeight;
	}

	@Conditional(minecraftVersion = @Version(">=12w01a"))
	@ModifyConstant(
		method = "renderGuiItem",
		constant = {
			@Constant(
				intValue = ItemsAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 6
			),
			@Constant(
				intValue = ItemsAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 13
			)
		}
	)
	private int osl$items$updateSpriteWidth7(int spriteWidth, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			spriteWidth = sprite.width();
		}

		return spriteWidth;
	}

	@Conditional(minecraftVersion = @Version(">=12w01a"))
	@ModifyConstant(
		method = "renderGuiItem",
		constant = {
			@Constant(
				intValue = ItemsAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 7
			),
			@Constant(
				intValue = ItemsAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 14
			)
		}
	)
	private int osl$items$updateSpriteHeight7(int spriteHeight, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			spriteHeight = sprite.height();
		}

		return spriteHeight;
	}

	@Conditional(minecraftVersion = @Version(">=12w50a"))
	@WrapOperation(
		method = "renderGuiItem",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/render/entity/ItemRenderer;renderSprite(IIIIII)V"
		)
	)
	private void osl$items$updateSpriteWidthAndHeight(ItemRenderer itemRenderer, int x, int y, int u, int v, int width, int height, Operation<Void> op, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			width = sprite.width();
			height = sprite.height();
		}

		op.call(itemRenderer, x, y, u, v, width, height);
	}

	@Inject(
		method = "*",
		require = 0,
		at = @At(
			value = "CONSTANT",
			args = "stringValue=" + BlocksAtlas.ORIGINAL_ATLAS_PATH
		)
	)
	private void osl$items$useScaledBlocksTesselator(CallbackInfo ci) {
		this.scaledTesselator = BlocksAtlas.INSTANCE.getTesselator();
	}

	@Inject(
		method = "*",
		require = 0,
		at = @At(
			value = "CONSTANT",
			args = "stringValue=" + ItemsAtlas.ORIGINAL_ATLAS_PATH
		)
	)
	private void osl$items$useScaledItemsTesselator(CallbackInfo ci) {
		this.scaledTesselator = ItemsAtlas.INSTANCE.getTesselator();
	}

	@WrapOperation(
		method = {
			"render",
			"renderInWorld",
			"renderSprite"
		},
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/client/render/vertex/Tesselator;INSTANCE:Lnet/minecraft/client/render/vertex/Tesselator;"
		)
	)
	private Tesselator osl$items$useScaledTextureTesselator(Operation<Tesselator> op) {
		return this.scaledTesselator;
	}

	@Conditional(minecraftVersion = @Version(">=12w34a <12w50a"))
	@ModifyVariable(
		method = "renderInWorld",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/render/ItemInHandRenderer;m_01641184(Lnet/minecraft/client/render/vertex/Tesselator;FFFF)V",
			ordinal = 0,
			shift = Shift.AFTER
		)
	)
	private Tesselator osl$items$useUnscaledTesselator1(Tesselator tesselator) {
		return Tesselator.INSTANCE;
	}

	@Conditional(minecraftVersion = @Version(">=12w50a"))
	@ModifyVariable(
		method = "renderInWorld",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/render/ItemInHandRenderer;renderSpriteStacked(Lnet/minecraft/client/render/vertex/Tesselator;FFFFF)V",
			ordinal = 0,
			shift = Shift.AFTER
		)
	)
	private Tesselator osl$items$useUnscaledTesselator2(Tesselator tesselator) {
		return Tesselator.INSTANCE;
	}
}

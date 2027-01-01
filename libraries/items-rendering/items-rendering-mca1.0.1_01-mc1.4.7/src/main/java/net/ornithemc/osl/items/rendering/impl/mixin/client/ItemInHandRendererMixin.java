package net.ornithemc.osl.items.rendering.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

import net.minecraft.client.render.ItemInHandRenderer;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.blocks.rendering.impl.BlocksAtlas;
import net.ornithemc.osl.items.rendering.api.entity.mob.MobEntityExtension;
import net.ornithemc.osl.items.rendering.impl.ItemsAtlas;
import net.ornithemc.osl.textures.api.texture.atlas.Sprite;
import net.ornithemc.osl.textures.impl.texture.atlas.ExtendedTextureAtlas;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {

	@Conditional(minecraftVersion = @Version("<a1.0.6"))
	@Shadow
	private ItemStack itemInHand;

	@Unique
	private Tesselator scaledTesselator = Tesselator.INSTANCE;

	@Conditional(minecraftVersion = @Version("<a1.0.6"))
	@WrapOperation(
		method = "renderHand",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/item/ItemStack;getSpriteIndex()I",
			ordinal = 0
		)
	)
	private int osl$items$getCustomSprite1(ItemStack item, Operation<Integer> op, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		spriteRef.set(item.getSprite());

		if (item.getAtlasType() == Item.ATLAS_BLOCKS) {
			atlasRef.set(BlocksAtlas.INSTANCE);
		} else {
			atlasRef.set(ItemsAtlas.INSTANCE);
		}

		return op.call(item);
	}

	@Conditional(minecraftVersion = @Version(">=a1.0.6 <b1.6-tb3"))
	@WrapOperation(
		method = "render",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/item/ItemStack;getSpriteIndex()I",
			ordinal = 0
		)
	)
	private int osl$items$getCustomSprite2(ItemStack item, Operation<Integer> op, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		spriteRef.set(item.getSprite());

		if (item.getAtlasType() == Item.ATLAS_BLOCKS) {
			atlasRef.set(BlocksAtlas.INSTANCE);
		} else {
			atlasRef.set(ItemsAtlas.INSTANCE);
		}

		return op.call(item);
	}

	@Conditional(minecraftVersion = @Version(">=b1.6-tb3 <b1.9-pre2"))
	@WrapOperation(
		method = "render",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/entity/mob/MobEntity;m_75043345(Lnet/minecraft/unmapped/C_88708284;)I"
		)
	)
	private int osl$items$getCustomSprite3(MobEntity mob, ItemStack item, Operation<Integer> op, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		spriteRef.set(((MobEntityExtension) mob).getItemSprite(item, 0));

		if (item.getAtlasType() == Item.ATLAS_BLOCKS) {
			atlasRef.set(BlocksAtlas.INSTANCE);
		} else {
			atlasRef.set(ItemsAtlas.INSTANCE);
		}

		return op.call(mob, item);
	}

	@Conditional(minecraftVersion = @Version(">=b1.9-pre2"))
	@WrapOperation(
		method = "render",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/entity/mob/MobEntity;getItemSpriteIndex(Lnet/minecraft/item/ItemStack;I)I"
		)
	)
	private int osl$items$getCustomSprite4(MobEntity mob, ItemStack item, int layer, Operation<Integer> op, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		spriteRef.set(((MobEntityExtension) mob).getItemSprite(item, layer));

		if (item.getAtlasType() == Item.ATLAS_BLOCKS) {
			atlasRef.set(BlocksAtlas.INSTANCE);
		} else {
			atlasRef.set(ItemsAtlas.INSTANCE);
		}

		return op.call(mob, item, layer);
	}

	@Conditional(minecraftVersion = @Version("<a1.0.6"))
	@ModifyExpressionValue(
		method = "renderHand",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/render/block/BlockRenderer;isItem3d(I)Z"
		)
	)
	private boolean osl$items$fixCheckRenderAsBlock1(boolean item3d) {
		return item3d && this.itemInHand.getAtlasType() == Item.ATLAS_BLOCKS;
	}

	@Conditional(minecraftVersion = @Version("<a1.0.6"))
	@Expression("? % 16 * 16")
	@ModifyExpressionValue(
		method = "renderHand",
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

	@Conditional(minecraftVersion = @Version("<a1.0.6"))
	@Expression("? / 16 * 16")
	@ModifyExpressionValue(
		method = "renderHand",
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

	@Conditional(minecraftVersion = @Version("<a1.0.6"))
	@ModifyConstant(
		method = "renderHand",
		constant = @Constant(
			intValue = ItemsAtlas.ORIGINAL_SPRITE_SIZE,
			ordinal = 4
		)
	)
	private int osl$items$updateCorrectedSpriteWidth1(int spriteWidth, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			spriteWidth = sprite.width();
		}

		return spriteWidth;
	}

	@Conditional(minecraftVersion = @Version("<a1.0.6"))
	@ModifyConstant(
		method = "renderHand",
		constant = @Constant(
			intValue = ItemsAtlas.ORIGINAL_SPRITE_SIZE,
			ordinal = 9
		)
	)
	private int osl$items$updateCorrectedSpriteHeight1(int spriteHeight, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			spriteHeight = sprite.height();
		}

		return spriteHeight;
	}

	@Conditional(minecraftVersion = @Version(">=a1.0.6"))
	@ModifyExpressionValue(
		method = "render",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/render/block/BlockRenderer;isItem3d(I)Z"
		)
	)
	private boolean osl$items$fixCheckRenderAsBlock2(boolean item3d, @Local ItemStack item) {
		return item3d && item.getAtlasType() == Item.ATLAS_BLOCKS;
	}

	@Conditional(minecraftVersion = @Version(">=a1.0.6"))
	@Expression("? % 16 * 16")
	@ModifyExpressionValue(
		method = "render",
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

	@Conditional(minecraftVersion = @Version(">=a1.0.6"))
	@Expression("? / 16 * 16")
	@ModifyExpressionValue(
		method = "render",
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

	@Conditional(minecraftVersion = @Version(">=a1.0.6 <a1.2.0"))
	@ModifyConstant(
		method = "render",
		constant = @Constant(
			intValue = ItemsAtlas.ORIGINAL_SPRITE_SIZE,
			ordinal = 4
		)
	)
	private int osl$items$updateCorrectedSpriteWidth2(int spriteWidth, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			spriteWidth = sprite.width();
		}

		return spriteWidth;
	}

	@Conditional(minecraftVersion = @Version(">=a1.0.6 <a1.2.0"))
	@ModifyConstant(
		method = "render",
		constant = @Constant(
			intValue = ItemsAtlas.ORIGINAL_SPRITE_SIZE,
			ordinal = 9
		)
	)
	private int osl$items$updateCorrectedSpriteHeight2(int spriteHeight, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			spriteHeight = sprite.height();
		}

		return spriteHeight;
	}

	@Conditional(minecraftVersion = @Version(">=a1.2.0"))
	@ModifyConstant(
		method = "render",
		constant = @Constant(
			floatValue = ItemsAtlas.ORIGINAL_CORRECTED_SPRITE_SIZE,
			ordinal = 0
		)
	)
	private float osl$items$updateCorrectedSpriteWidth3(float correctedSpriteWidth, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null && sprite.width() != ItemsAtlas.ORIGINAL_SPRITE_SIZE) {
			correctedSpriteWidth = sprite.width() - (float) ItemsAtlas.SPRITE_SIZE_CORRECTION_FACTOR * sprite.width();
		}

		return correctedSpriteWidth;
	}

	@Conditional(minecraftVersion = @Version(">=a1.2.0"))
	@ModifyConstant(
		method = "render",
		constant = @Constant(
			floatValue = ItemsAtlas.ORIGINAL_CORRECTED_SPRITE_SIZE,
			ordinal = 1
		)
	)
	private float osl$items$updateCorrectedSpriteHeight3(float correctedSpriteHeight, @Share("osl$items$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$items$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null && sprite.height() != ItemsAtlas.ORIGINAL_SPRITE_SIZE) {
			correctedSpriteHeight = sprite.height() - (float) ItemsAtlas.SPRITE_SIZE_CORRECTION_FACTOR * sprite.height();
		}

		return correctedSpriteHeight;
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

	@Conditional(minecraftVersion = @Version("<a1.0.6"))
	@WrapOperation(
		method = {
			"renderHand",
			"renderInWallEffect",
			"renderOnFireEffect"
		},
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/client/render/vertex/Tesselator;INSTANCE:Lnet/minecraft/client/render/vertex/Tesselator;"
		)
	)
	private Tesselator osl$items$useScaledTextureTesselator1(Operation<Tesselator> op) {
		return this.scaledTesselator;
	}

	@Conditional(minecraftVersion = @Version(">=a1.0.6"))
	@WrapOperation(
		method = {
			"render",
			"renderInWallEffect",
			"renderOnFireEffect"
		},
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/client/render/vertex/Tesselator;INSTANCE:Lnet/minecraft/client/render/vertex/Tesselator;"
		)
	)
	private Tesselator osl$items$useScaledTextureTesselator2(Operation<Tesselator> op) {
		return this.scaledTesselator;
	}

	@Conditional(minecraftVersion = @Version(">=b1.9-pre3 <12w50a"))
	@ModifyVariable(
		method = "render",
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
		method = "render",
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

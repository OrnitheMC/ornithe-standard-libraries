package net.ornithemc.osl.items.rendering.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.client.render.entity.ItemSpriteRenderer;
import net.minecraft.client.render.vertex.Tesselator;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.items.rendering.impl.ItemsAtlas;

@Conditional(minecraftVersion = @Version(">=b1.0"))
@Mixin(ItemSpriteRenderer.class)
public class ItemSpriteRendererMixin {

	@Unique
	private final Tesselator scaledTesselator = ItemsAtlas.INSTANCE.getTesselator();

// we re-scale the coordinates again with a special Tesselator
// this simplifies things as otherwise we'd have to redirect
// a lot of uses of the constant 256.0F in a lot of methods
/*
	@ModifyConstant(
		method = "renderSprite",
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
		method = "renderSprite",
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
	@Conditional(minecraftVersion = @Version("<b1.0"))
	@WrapOperation(
		method = "m_79998952",
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/client/render/vertex/Tesselator;INSTANCE:Lnet/minecraft/client/render/vertex/Tesselator;"
		)
	)
	private Tesselator osl$items$useScaledTextureTesselator1(Operation<Tesselator> op) {
		return this.scaledTesselator;
	}

	@Conditional(minecraftVersion = @Version(">=b1.0"))
	@WrapOperation(
		method = "render",
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/client/render/vertex/Tesselator;INSTANCE:Lnet/minecraft/client/render/vertex/Tesselator;"
		)
	)
	private Tesselator osl$items$useScaledTextureTesselator2(Operation<Tesselator> op) {
		return this.scaledTesselator;
	}
}

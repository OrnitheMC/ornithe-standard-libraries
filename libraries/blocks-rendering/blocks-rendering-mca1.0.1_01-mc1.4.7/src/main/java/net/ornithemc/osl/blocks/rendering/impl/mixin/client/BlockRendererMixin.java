package net.ornithemc.osl.blocks.rendering.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

import net.minecraft.block.Block;
import net.minecraft.client.render.block.BlockRenderer;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.world.WorldView;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.blocks.rendering.api.rendering.BlockModelRenderer;
import net.ornithemc.osl.blocks.rendering.api.rendering.BlockRendererExtension;
import net.ornithemc.osl.blocks.rendering.impl.BlocksAtlas;
import net.ornithemc.osl.blocks.rendering.impl.rendering.BlockModelRendererRegistryImpl;
import net.ornithemc.osl.textures.api.texture.atlas.Sprite;
import net.ornithemc.osl.textures.impl.texture.atlas.ExtendedTextureAtlas;

@Mixin(BlockRenderer.class)
public class BlockRendererMixin implements BlockRendererExtension {

	@Shadow
	private WorldView world;

	@Unique
	private final Tesselator scaledTesselator = BlocksAtlas.INSTANCE.getTesselator();

	@Unique
	private Sprite forcedSprite;
	@Unique
	private Sprite customSprite;

	@Conditional(minecraftVersion = @Version(">=b1.9-pre3"))
	@Inject(
		method = "clearForcedSprite",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$blocks$clearForcedSprite(CallbackInfo ci) {
		this.forcedSprite = null;
	}

	@Inject(
		method = "tesselateInWorld",
		cancellable = true,
		at = @At(
			value = "RETURN"
		)
	)
	private void osl$blocks$useCustomRenderer(Block block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValueZ()) {
			BlockModelRenderer<Block> renderer = BlockModelRendererRegistryImpl.getBlockModelRenderer(block);

			if (renderer != null) {
				cir.setReturnValue(renderer.tesselateInWorld((BlockRenderer) (Object) this, block, this.world, x, y, z));
			}
		}
	}

	@Conditional(minecraftVersion = @Version("<b1.2"))
	@ModifyVariable(
		method = "m_96377958",
		ordinal = 2,
		at = @At(
			value = "STORE"
		)
	)
	private int osl$blocks$useCustomRenderer1(int type, Block block) {
		return this.renderCustomBlockAsItem(type, block, 0, 1.0F);
	}

	@Conditional(minecraftVersion = @Version(">=b1.2 <b1.7"))
	@ModifyVariable(
		method = "m_96377958",
		ordinal = 2,
		at = @At(
			value = "STORE"
		)
	)
	private int osl$blocks$useCustomRenderer2(int type, Block block, int metadata) {
		return this.renderCustomBlockAsItem(type, block, metadata, 1.0F);
	}

	@Conditional(minecraftVersion = @Version(">=b1.7 <=1.4"))
	@ModifyVariable(
		method = "renderAsItem",
		ordinal = 2,
		at = @At(
			value = "STORE"
		)
	)
	private int osl$blocks$useCustomRenderer3(int type, Block block, int metadata, float brightness) {
		return this.renderCustomBlockAsItem(type, block, metadata, brightness);
	}

	@Conditional(minecraftVersion = @Version(">1.4"))
	@ModifyVariable(
		method = "renderAsItem",
		ordinal = 2,
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/render/block/BlockRenderer;prepare(Lnet/minecraft/block/Block;)V",
			shift = Shift.AFTER
		)
	)
	private int osl$blocks$useCustomRenderer4(int type, Block block, int metadata, float brightness) {
		return this.renderCustomBlockAsItem(type, block, metadata, brightness);
	}

	@Unique
	private int renderCustomBlockAsItem(int type, Block block, int metadata, float brightness) {
		BlockModelRenderer<Block> renderer = BlockModelRendererRegistryImpl.getBlockModelRenderer(block);

		if (renderer != null) {
			boolean rendered = renderer.renderAsItem((BlockRenderer) (Object) this, block, metadata, brightness);

			if (rendered) {
				type = -172; // skip further rendering
			} else {
				type = 0; // render as simple block
			}
		}

		return type;
	}

	@Inject(
		method = "isItem3d",
		cancellable = true,
		at = @At(
			value = "HEAD"
		)
	)
	private static void osl$blocks$useCustomRenderer(int type, CallbackInfoReturnable<Boolean> cir) {
		BlockModelRenderer<?> renderer = BlockModelRendererRegistryImpl.getBlockModelRenderer(type);

		if (renderer != null) {
			cir.setReturnValue(renderer.isItem3d());
		}
	}

	@WrapOperation(
		method = "*",
		require = 0,
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/block/Block;getSpriteIndex(I)I"
		)
	)
	private int osl$blocks$getCustomSprite(Block block, int face, Operation<Integer> op) {
		this.customSprite = block.getSprite(face);
		return op.call(block, face);
	}

	@WrapOperation(
		method = "*",
		require = 0,
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/block/Block;getSpriteIndex(II)I"
		)
	)
	private int osl$blocks$getCustomSprite(Block block, int face, int metadata, Operation<Integer> op) {
		this.customSprite = block.getSprite(face, metadata);
		return op.call(block, face, metadata);
	}

	@WrapOperation(
		method = "*",
		require = 0,
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/block/Block;getSpriteIndex(Lnet/minecraft/world/WorldView;IIII)I"
		)
	)
	private int osl$blocks$getCustomSprite(Block block, WorldView world, int x, int y, int z, int face, Operation<Integer> op) {
		this.customSprite = block.getSprite(world, x, y, z, face);
		return op.call(block, world, x, y, z, face);
	}

	@Inject(
		method = {
			"tesselateBottomFace",
			"tesselateTopFace",
			"tesselateNorthFace",
			"tesselateSouthFace",
			"tesselateWestFace",
			"tesselateEastFace"
		},
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$blocks$useCustomAtlasAndSprite(CallbackInfo ci, @Share("osl$blocks$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$blocks$sprite") LocalRef<Sprite> spriteRef) {
		atlasRef.set(BlocksAtlas.INSTANCE);
		spriteRef.set(this.forcedSprite != null ? this.forcedSprite : this.customSprite);
	}

	@ModifyVariable(
		method = {
			"tesselateBottomFace",
			"tesselateTopFace",
			"tesselateNorthFace",
			"tesselateSouthFace",
			"tesselateWestFace",
			"tesselateEastFace"
		},
		ordinal = 1,
		at = @At(
			value = "STORE",
			ordinal = 0
		)
	)
	private int osl$blocks$useCustomSpriteX(int x, @Share("osl$blocks$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$blocks$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			x = sprite.x();
		}

		return x;
	}

	@ModifyVariable(
		method = {
			"tesselateBottomFace",
			"tesselateTopFace",
			"tesselateNorthFace",
			"tesselateSouthFace",
			"tesselateWestFace",
			"tesselateEastFace"
		},
		ordinal = 2,
		at = @At(
			value = "STORE",
			ordinal = 0
		)
	)
	private int osl$blocks$useCustomSpriteY(int y, @Share("osl$blocks$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$blocks$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			y = sprite.y();
		}

		return y;
	}

	@Conditional(minecraftVersion = @Version(">=b1.7"))
	@ModifyConstant(
		method = {
			"tesselateBottomFace",
			"tesselateTopFace",
			"tesselateNorthFace",
			"tesselateSouthFace",
			"tesselateWestFace",
			"tesselateEastFace"
		},
		constant = {
			@Constant(
				intValue = BlocksAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 2
			),
			@Constant(
				intValue = BlocksAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 3
			),
			@Constant(
				intValue = BlocksAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 4
			),
			@Constant(
				intValue = BlocksAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 5
			)
		}
	)
	private int osl$blocks$updateSpriteWidth(int spriteWidth, @Share("osl$blocks$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$blocks$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			spriteWidth = sprite.width();
		}

		return spriteWidth;
	}

	@Conditional(minecraftVersion = @Version(">=b1.7"))
	@ModifyConstant(
		method = {
			"tesselateBottomFace",
			"tesselateTopFace",
			"tesselateNorthFace",
			"tesselateSouthFace",
			"tesselateWestFace",
			"tesselateEastFace"
		},
		constant = {
			@Constant(
				intValue = BlocksAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 0
			),
			@Constant(
				intValue = BlocksAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 1
			),
			@Constant(
				intValue = BlocksAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 6
			),
			@Constant(
				intValue = BlocksAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 7
			)
		}
	)
	private int osl$blocks$updateSpriteHeight(int spriteHeight, @Share("osl$blocks$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$blocks$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			spriteHeight = sprite.height();
		}

		return spriteHeight;
	}

	@ModifyConstant(
		method = {
			"tesselateBottomFace",
			"tesselateTopFace",
			"tesselateNorthFace",
			"tesselateSouthFace",
			"tesselateWestFace",
			"tesselateEastFace"
		},
		constant = {
			@Constant(
				doubleValue = BlocksAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 0
			),
			@Constant(
				doubleValue = BlocksAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 1
			)
		}
	)
	private double osl$blocks$updateSpriteWidth1(double spriteWidth, @Share("osl$blocks$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$blocks$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			spriteWidth = sprite.width();
		}

		return spriteWidth;
	}

	@Conditional(minecraftVersion = @Version(">=b1.7"))
	@ModifyConstant(
		method = {
			"tesselateBottomFace",
			"tesselateTopFace",
			"tesselateNorthFace",
			"tesselateSouthFace",
			"tesselateWestFace",
			"tesselateEastFace"
		},
		constant = {
			@Constant(
				doubleValue = BlocksAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 4
			),
			@Constant(
				doubleValue = BlocksAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 6
			),
			@Constant(
				doubleValue = BlocksAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 8
			),
			@Constant(
				doubleValue = BlocksAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 10
			),
			@Constant(
				doubleValue = BlocksAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 12
			),
			@Constant(
				doubleValue = BlocksAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 13
			)
		}
	)
	private double osl$blocks$updateSpriteWidth2(double spriteWidth, @Share("osl$blocks$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$blocks$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			spriteWidth = sprite.width();
		}

		return spriteWidth;
	}

	@ModifyConstant(
		method = {
			"tesselateBottomFace",
			"tesselateTopFace",
			"tesselateNorthFace",
			"tesselateSouthFace",
			"tesselateWestFace",
			"tesselateEastFace"
		},
		constant = {
			@Constant(
				doubleValue = BlocksAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 2
			),
			@Constant(
				doubleValue = BlocksAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 3
			)
		}
	)
	private double osl$blocks$updateSpriteHeight1(double spriteHeight, @Share("osl$blocks$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$blocks$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			spriteHeight = sprite.height();
		}

		return spriteHeight;
	}

	@Conditional(minecraftVersion = @Version(">=b1.7"))
	@ModifyConstant(
		method = {
			"tesselateBottomFace",
			"tesselateTopFace",
			"tesselateNorthFace",
			"tesselateSouthFace",
			"tesselateWestFace",
			"tesselateEastFace"
		},
		constant = {
			@Constant(
				doubleValue = BlocksAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 5
			),
			@Constant(
				doubleValue = BlocksAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 7
			),
			@Constant(
				doubleValue = BlocksAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 9
			),
			@Constant(
				doubleValue = BlocksAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 11
			),
			@Constant(
				doubleValue = BlocksAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 14
			),
			@Constant(
				doubleValue = BlocksAtlas.ORIGINAL_SPRITE_SIZE,
				ordinal = 15
			)
		}
	)
	private double osl$blocks$updateSpriteHeight2(double spriteHeight, @Share("osl$blocks$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$blocks$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null) {
			spriteHeight = sprite.height();
		}

		return spriteHeight;
	}

	@ModifyConstant(
		method = {
			"tesselateBottomFace",
			"tesselateTopFace",
			"tesselateNorthFace",
			"tesselateSouthFace",
			"tesselateWestFace",
			"tesselateEastFace"
		},
		constant = {
			@Constant(
				doubleValue = BlocksAtlas.ORIGINAL_SPRITE_SIZE_CORRECTION,
				ordinal = 0
			)
		}
	)
	private double osl$blocks$updateSpriteWidthCorrection1(double spriteWidthCorrection, @Share("osl$blocks$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$blocks$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null && sprite.width() != BlocksAtlas.ORIGINAL_SPRITE_SIZE) {
			spriteWidthCorrection = BlocksAtlas.SPRITE_SIZE_CORRECTION_FACTOR * sprite.width();
		}

		return spriteWidthCorrection;
	}

	@Conditional(minecraftVersion = @Version(">=b1.7"))
	@ModifyConstant(
		method = {
			"tesselateBottomFace",
			"tesselateTopFace",
			"tesselateNorthFace",
			"tesselateSouthFace",
			"tesselateWestFace",
			"tesselateEastFace"
		},
		constant = {
			@Constant(
				doubleValue = BlocksAtlas.ORIGINAL_SPRITE_SIZE_CORRECTION,
				ordinal = 2
			)
		}
	)
	private double osl$blocks$updateSpriteWidthCorrection2(double spriteWidthCorrection, @Share("osl$blocks$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$blocks$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null && sprite.width() != BlocksAtlas.ORIGINAL_SPRITE_SIZE) {
			spriteWidthCorrection = BlocksAtlas.SPRITE_SIZE_CORRECTION_FACTOR * sprite.width();
		}

		return spriteWidthCorrection;
	}

	@ModifyConstant(
		method = {
			"tesselateBottomFace",
			"tesselateTopFace",
			"tesselateNorthFace",
			"tesselateSouthFace",
			"tesselateWestFace",
			"tesselateEastFace"
		},
		constant = {
			@Constant(
				doubleValue = BlocksAtlas.ORIGINAL_SPRITE_SIZE_CORRECTION,
				ordinal = 1
			)
		}
	)
	private double osl$blocks$updateSpriteHeightCorrection1(double spriteHeightCorrection, @Share("osl$blocks$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$blocks$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null && sprite.height() != BlocksAtlas.ORIGINAL_SPRITE_SIZE) {
			spriteHeightCorrection = BlocksAtlas.SPRITE_SIZE_CORRECTION_FACTOR * sprite.height();
		}

		return spriteHeightCorrection;
	}

	@Conditional(minecraftVersion = @Version(">=b1.7"))
	@ModifyConstant(
		method = {
			"tesselateBottomFace",
			"tesselateTopFace",
			"tesselateNorthFace",
			"tesselateSouthFace",
			"tesselateWestFace",
			"tesselateEastFace"
		},
		constant = {
			@Constant(
				doubleValue = BlocksAtlas.ORIGINAL_SPRITE_SIZE_CORRECTION,
				ordinal = 3
			)
		}
	)
	private double osl$blocks$updateSpriteHeightCorrection2(double spriteHeightCorrection, @Share("osl$blocks$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$blocks$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null && sprite.height() != BlocksAtlas.ORIGINAL_SPRITE_SIZE) {
			spriteHeightCorrection = BlocksAtlas.SPRITE_SIZE_CORRECTION_FACTOR * sprite.height();
		}

		return spriteHeightCorrection;
	}

	@ModifyConstant(
		method = {
			"tesselateBottomFace",
			"tesselateTopFace",
			"tesselateNorthFace",
			"tesselateSouthFace",
			"tesselateWestFace",
			"tesselateEastFace"
		},
		constant = {
			@Constant(
				floatValue = BlocksAtlas.ORIGINAL_CORRECTED_SPRITE_SIZE,
				ordinal = 0
			)
		}
	)
	private float osl$blocks$updateCorrectedSpriteWidth(float correctedSpriteWidth, @Share("osl$blocks$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$blocks$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null && sprite.width() != BlocksAtlas.ORIGINAL_SPRITE_SIZE) {
			correctedSpriteWidth = sprite.width() - (float) BlocksAtlas.SPRITE_SIZE_CORRECTION_FACTOR * sprite.width();
		}

		return correctedSpriteWidth;
	}

	@ModifyConstant(
		method = {
			"tesselateBottomFace",
			"tesselateTopFace",
			"tesselateNorthFace",
			"tesselateSouthFace",
			"tesselateWestFace",
			"tesselateEastFace"
		},
		constant = {
			@Constant(
				floatValue = BlocksAtlas.ORIGINAL_CORRECTED_SPRITE_SIZE,
				ordinal = 1
			)
		}
	)
	private float osl$blocks$updateCorrectedSpriteHeight(float correctedSpriteHeight, @Share("osl$blocks$atlas") LocalRef<ExtendedTextureAtlas> atlasRef, @Share("osl$blocks$sprite") LocalRef<Sprite> spriteRef) {
		Sprite sprite = spriteRef.get();

		if (sprite != null && sprite.height() != BlocksAtlas.ORIGINAL_SPRITE_SIZE) {
			correctedSpriteHeight = sprite.height() - (float) BlocksAtlas.SPRITE_SIZE_CORRECTION_FACTOR * sprite.height();
		}

		return correctedSpriteHeight;
	}

	@WrapOperation(
		method = "*",
		require = 0,
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/client/render/vertex/Tesselator;INSTANCE:Lnet/minecraft/client/render/vertex/Tesselator;"
		)
	)
	private Tesselator osl$blocks$useScaledTextureTesselator(Operation<Tesselator> op) {
		return this.scaledTesselator;
	}

	@Override
	public void setForcedSprite(Sprite sprite) {
		this.forcedSprite = sprite;
	}
}

package net.ornithemc.osl.textures.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.render.texture.TextureManager;

import net.ornithemc.osl.textures.api.texture.atlas.TextureAtlas;
import net.ornithemc.osl.textures.impl.texture.SimpleTextureManager;

@Mixin(TextureManager.class)
public class TextureManagerMixin {

	@Unique
	private final SimpleTextureManager textureManager = SimpleTextureManager.INSTANCE;

	@Inject(
		method = "load(Ljava/lang/String;)I",
		cancellable = true,
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$textures$loadAtlas(String path, CallbackInfoReturnable<Integer> cir) {
		TextureAtlas atlas = this.textureManager.loadExtendedAtlas(path);

		if (atlas != null) {
			cir.setReturnValue(atlas.id());
		}
	}

	@Inject(
		method = "reload",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$textures$reload(CallbackInfo ci) {
		this.textureManager.reload();
	}

	@Inject(
		method = "tick",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$textures$tick(CallbackInfo ci) {
		this.textureManager.tick();
	}
}

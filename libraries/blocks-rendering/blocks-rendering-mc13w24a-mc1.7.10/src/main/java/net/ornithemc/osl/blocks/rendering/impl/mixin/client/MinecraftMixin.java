package net.ornithemc.osl.blocks.rendering.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;

import net.ornithemc.osl.blocks.rendering.api.rendering.BlockRenderingEvents;

@Mixin(Minecraft.class)
public class MinecraftMixin {

	@Inject(
		method = "init",
		at = @At(
			value = "NEW",
			target = "net/minecraft/client/render/texture/TextureManager",
			shift = Shift.AFTER
		)
	)
	private void osl$blocks$registerTextureAtlas(CallbackInfo ci) {
		BlockRenderingEvents.REGISTER_BLOCK_RENDERERS.invoker().run();
	}
}

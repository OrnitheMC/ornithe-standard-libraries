package net.ornithemc.osl.items.rendering.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;

import net.ornithemc.osl.items.rendering.impl.ItemsAtlas;
import net.ornithemc.osl.textures.impl.texture.SimpleTextureManager;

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
		SimpleTextureManager.INSTANCE.registerExtendedAtlas(ItemsAtlas.LOCATION, ItemsAtlas.INSTANCE);
	}
}

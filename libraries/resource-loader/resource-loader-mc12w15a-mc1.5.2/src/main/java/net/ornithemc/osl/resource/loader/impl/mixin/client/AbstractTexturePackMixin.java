package net.ornithemc.osl.resource.loader.impl.mixin.client;

import java.io.InputStream;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.resource.pack.AbstractTexturePack;
import net.minecraft.client.resource.pack.BuiltInTexturePack;
import net.minecraft.client.resource.pack.TexturePack;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

@Mixin(AbstractTexturePack.class)
public class AbstractTexturePackMixin {

	@Conditional(minecraftVersion = @Version(">=13w09a"))
	@ModifyVariable(
		method = "<init>",
		argsOnly = true,
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/client/resource/pack/AbstractTexturePack;defaultTextures:Lnet/minecraft/client/resource/pack/TexturePack;"
		)
	)
	private TexturePack osl$resource_loader$removeFallbackTextures(TexturePack fallbackTextures) {
		// the fallback texture pack is used in case custom
		// texture packs do not contain a resource
		// we handle this by layering multiple packs
		return null;
	}

	@Conditional(minecraftVersion = @Version("<13w09a"))
	@Inject(
		method = "getResource(Ljava/lang/String;)Ljava/io/InputStream;",
		cancellable = true,
		at = @At(
			value = "INVOKE",
			target = "Ljava/lang/Class;getResourceAsStream(Ljava/lang/String;)Ljava/io/InputStream;"
		)
	)
	private void osl$resource_loader$getResource(CallbackInfoReturnable<InputStream> cir) {
		// the call to Class::getResourceAsStream is used as a fallback
		// in case custom texture packs do not contain a resource
		// we handle this by layering multiple packs
		if (!((Object) this instanceof BuiltInTexturePack)) {
			cir.setReturnValue(null);
		}
	}
}

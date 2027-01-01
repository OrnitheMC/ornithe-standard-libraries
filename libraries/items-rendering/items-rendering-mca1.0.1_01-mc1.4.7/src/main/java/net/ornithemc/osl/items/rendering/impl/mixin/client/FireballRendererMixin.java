package net.ornithemc.osl.items.rendering.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.client.render.entity.ProjectileRenderer;
import net.minecraft.client.render.vertex.Tesselator;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.items.rendering.impl.ItemsAtlas;

@Conditional(minecraftVersion = @Version(">=a1.2.0 <=b1.8.1"))
@Mixin(ProjectileRenderer.class)
public class FireballRendererMixin {

	@Unique
	private final Tesselator scaledTesselator = ItemsAtlas.INSTANCE.getTesselator();

	@WrapOperation(
		method = "render",
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/client/render/vertex/Tesselator;INSTANCE:Lnet/minecraft/client/render/vertex/Tesselator;"
		)
	)
	private Tesselator osl$items$useScaledTextureTesselator(Operation<Tesselator> op) {
		return this.scaledTesselator;
	}
}

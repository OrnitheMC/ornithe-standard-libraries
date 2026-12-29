package net.ornithemc.osl.resource.loader.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.render.entity.layer.VillagerProfessionLayer;

@Mixin(VillagerProfessionLayer.class)
public interface VillagerProfessionLayerAccess {

	@Accessor("key")
	String osl$resource_loader$getIdentifier();

}

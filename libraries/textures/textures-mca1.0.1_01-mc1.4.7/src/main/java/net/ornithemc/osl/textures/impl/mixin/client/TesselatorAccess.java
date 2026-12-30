package net.ornithemc.osl.textures.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.client.render.vertex.Tesselator;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

@Conditional(minecraftVersion = @Version("<b1.9-pre5"))
@Mixin(Tesselator.class)
public interface TesselatorAccess {

	@Invoker("m_70070273")
	void osl$textures$end();

}

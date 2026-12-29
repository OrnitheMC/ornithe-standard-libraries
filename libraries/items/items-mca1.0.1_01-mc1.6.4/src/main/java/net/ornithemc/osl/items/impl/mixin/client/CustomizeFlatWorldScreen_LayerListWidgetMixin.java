package net.ornithemc.osl.items.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.client.gui.screen.menu.world.CustomizeFlatWorldScreen;
import net.minecraft.item.Item;
import net.minecraft.world.gen.chunk.FlatWorldLayer;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.items.impl.item.ItemUtil;

@Conditional(minecraftVersion = @Version(">=12w37a"))
@Mixin(CustomizeFlatWorldScreen.LayerListWidget.class)
public class CustomizeFlatWorldScreen_LayerListWidgetMixin {

	@WrapOperation(
		method = "renderEntry",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/gen/chunk/FlatWorldLayer;getBlock()I"
		)
	)
	private int osl$items$fixBlockItem(FlatWorldLayer layer, Operation<Item> op) {
		return ItemUtil.itemId(layer.getBlock());
	}
}

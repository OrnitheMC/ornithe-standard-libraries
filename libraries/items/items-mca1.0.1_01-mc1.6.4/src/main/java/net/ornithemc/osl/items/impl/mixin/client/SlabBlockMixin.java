package net.ornithemc.osl.items.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.block.SlabBlock;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.items.impl.item.ItemUtil;

@Conditional(minecraftVersion = @Version(">=12w50a"))
@Mixin(SlabBlock.class)
public class SlabBlockMixin {

	@WrapOperation(
		method = "getPickItem",
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/block/SlabBlock;id:I",
			ordinal= 1
		)
	)
	private int osl$items$fixBlockItem(SlabBlock block, Operation<Integer> op) {
		return ItemUtil.itemId(block);
	}
}

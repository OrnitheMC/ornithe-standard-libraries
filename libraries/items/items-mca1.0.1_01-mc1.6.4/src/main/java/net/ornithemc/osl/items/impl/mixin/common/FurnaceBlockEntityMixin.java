package net.ornithemc.osl.items.impl.mixin.common;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.block.Block;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.items.impl.access.BlockItemAccess;
import net.ornithemc.osl.items.impl.item.ItemUtil;

@Mixin(FurnaceBlockEntity.class)
public class FurnaceBlockEntityMixin {

	@ModifyExpressionValue(
		method = "getFuelTime",
		at = @At(
			value = "CONSTANT",
			args = "intValue=256"
		)
	)
	private static int osl$items$fixBlockIdCheck(int maxBlockId, @Local ItemStack item) {
		return item.getItem() instanceof BlockItem ? item.id + 1 : 0;
	}

	@Conditional(minecraftVersion = @Version(">=b1.5"))
	@WrapOperation(
		method = "getFuelTime",
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/block/Block;id:I"
		)
	)
	private static int osl$items$fixBlockItem1(Block block, Operation<Integer> op) {
		return ItemUtil.itemId(block);
	}

	@Definition(
		id = "BY_ID",
		field = "Lnet/minecraft/block/Block;BY_ID:[Lnet/minecraft/block/Block;"
	)
	@Expression("BY_ID[?]")
	@WrapOperation(
		method = "getFuelTime",
		at = @At(
			value = "MIXINEXTRAS:EXPRESSION"
		)
	)
	private static Block osl$items$fixBlockCheck(Block[] BY_ID, int id, Operation<Block> op, @Local ItemStack item) {
		return item.getItem() instanceof BlockItem ? op.call(BY_ID, ((BlockItemAccess) item.getItem()).osl$items$getBlock()) : null;
	}

	@Conditional(minecraftVersion = @Version("<b1.2"))
	@WrapOperation(
		method = "m_37310100", // getResult
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/block/Block;id:I"
		)
	)
	private int osl$items$fixBlockItem2(Block block, Operation<Integer> op) {
		return ItemUtil.itemId(block);
	}
}

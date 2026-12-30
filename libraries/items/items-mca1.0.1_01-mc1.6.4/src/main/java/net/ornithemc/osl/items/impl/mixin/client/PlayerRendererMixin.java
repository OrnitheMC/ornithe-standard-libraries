package net.ornithemc.osl.items.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.block.Block;
import net.minecraft.client.render.entity.PlayerRenderer;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.items.impl.access.BlockItemAccess;

@Conditional(minecraftVersion = @Version(">=a1.0.6"))
@Mixin(PlayerRenderer.class)
public class PlayerRendererMixin {

	@ModifyExpressionValue(
		method = "renderMore",
		at = @At(
			value = "CONSTANT",
			args = "intValue=256"
		)
	)
	private int osl$items$fixBlockIdCheck1(int maxBlockId, @Local ItemStack item) {
		return item.getItem() instanceof BlockItem ? item.id + 1 : 0;
	}

	@Conditional(minecraftVersion = @Version(">=a1.2.0"))
	@ModifyExpressionValue(
		method = "renderMore",
		at = @At(
			value = "CONSTANT",
			args = "intValue=256",
			ordinal = 1
		)
	)
	private int osl$items$fixBlockIdCheck2(int maxBlockId, @Local(ordinal = 1) ItemStack item) {
		return item.getItem() instanceof BlockItem ? item.id + 1 : 0;
	}

	@Definition(
		id = "BY_ID",
		field = "Lnet/minecraft/block/Block;BY_ID:[Lnet/minecraft/block/Block;"
	)
	@Expression("BY_ID[?]")
	@WrapOperation(
		method = "renderMore",
		at = @At(
			value = "MIXINEXTRAS:EXPRESSION"
		)
	)
	private Block osl$items$fixBlockCheck1(Block[] BY_ID, int id, Operation<Block> op, @Local ItemStack item) {
		return item.getItem() instanceof BlockItem ? op.call(BY_ID, ((BlockItemAccess) item.getItem()).osl$items$getBlock()) : null;
	}

	@Conditional(minecraftVersion = @Version(">=a1.2.0"))
	@Definition(
		id = "BY_ID",
		field = "Lnet/minecraft/block/Block;BY_ID:[Lnet/minecraft/block/Block;"
	)
	@Expression("BY_ID[?]")
	@WrapOperation(
		method = "renderMore",
		at = @At(
			value = "MIXINEXTRAS:EXPRESSION",
			ordinal = 1
		)
	)
	private Block osl$items$fixBlockCheck2(Block[] BY_ID, int id, Operation<Block> op, @Local(ordinal = 1) ItemStack item) {
		return item.getItem() instanceof BlockItem ? op.call(BY_ID, ((BlockItemAccess) item.getItem()).osl$items$getBlock()) : null;
	}
}

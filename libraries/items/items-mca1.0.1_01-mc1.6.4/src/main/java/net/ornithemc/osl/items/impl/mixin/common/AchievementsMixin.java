package net.ornithemc.osl.items.impl.mixin.common;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.stat.achievement.AchievementStat;
import net.minecraft.stat.achievement.Achievements;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.core.api.util.NamespacedIdentifiers;
import net.ornithemc.osl.items.impl.item.AchievementsIconMapper;
import net.ornithemc.osl.registries.api.registry.RegistryKeys;
import net.ornithemc.osl.registries.api.registry.SyncedRegistries;

@Conditional(minecraftVersion = @Version(">=b1.4"))
@Mixin(Achievements.class)
public class AchievementsMixin {

	@Shadow
	private static List<AchievementStat> ALL;

	@Conditional(minecraftVersion = @Version("<b1.5"))
	@Inject(
		method = "<clinit>",
		at = @At(
			value = "TAIL"
		)
	)
	private static void osl$items$registerAchievementsIconMapper1(CallbackInfo ci) {
		SyncedRegistries.registerMapper(RegistryKeys.ITEM, NamespacedIdentifiers.from("achievements/icon"), AchievementsIconMapper.of(ALL));
	}

	@Conditional(minecraftVersion = @Version(">=b1.5"))
	@Inject(
		method = "init",
		at = @At(
			value = "TAIL"
		)
	)
	private static void osl$items$registerAchievementsIconMapper2(CallbackInfo ci) {
		SyncedRegistries.registerMapper(RegistryKeys.ITEM, NamespacedIdentifiers.from("achievements/icon"), AchievementsIconMapper.of(ALL));
	}
}

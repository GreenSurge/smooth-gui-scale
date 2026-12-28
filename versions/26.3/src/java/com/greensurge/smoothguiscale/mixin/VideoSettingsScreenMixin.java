package com.greensurge.smoothguiscale.mixin;

import com.greensurge.smoothguiscale.GuiScale;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(VideoSettingsScreen.class)
abstract class VideoSettingsScreenMixin {
	@ModifyExpressionValue(
		method = "displayOptions",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;guiScale()Lnet/minecraft/client/OptionInstance;")
	)
	private static OptionInstance<Integer> smoothguiscale$slider(OptionInstance<Integer> vanilla) {
		return GuiScale.option();
	}
}

package com.greensurge.smoothguiscale.mixin;

import com.greensurge.smoothguiscale.ExactScaleWindow;
import com.greensurge.smoothguiscale.GuiScale;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
	@Shadow public abstract boolean isEnforceUnicode();

	@WrapOperation(
		method = "resizeDisplay",
		at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/Window;setGuiScale(I)V")
	)
	private void smoothguiscale$applySavedScale(Window window, int vanillaScale, Operation<Void> original) {
		int auto = window.calculateScale(0, this.isEnforceUnicode());
		((ExactScaleWindow) (Object) window).smoothguiscale$setScale(GuiScale.effective(window, auto));
	}
}

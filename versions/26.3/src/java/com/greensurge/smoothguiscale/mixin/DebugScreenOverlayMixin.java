package com.greensurge.smoothguiscale.mixin;

import com.greensurge.smoothguiscale.ExactScaleWindow;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DebugScreenOverlay.class)
abstract class DebugScreenOverlayMixin {
	@WrapOperation(
		method = "extractRenderState",
		at = @At(value = "INVOKE", target = "Lorg/joml/Matrix3x2fStack;scale(FF)Lorg/joml/Matrix3x2f;")
	)
	private Matrix3x2f smoothguiscale$exactDebugScale(Matrix3x2fStack pose, float x, float y, Operation<Matrix3x2f> original) {
		Window window = Minecraft.getInstance().getWindow();
		float correction = (float) (window.getGuiScale() / ((ExactScaleWindow) (Object) window).smoothguiscale$getScale());
		return original.call(pose, x * correction, y * correction);
	}
}

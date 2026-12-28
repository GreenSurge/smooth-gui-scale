package com.greensurge.smoothguiscale.mixin;

import com.greensurge.smoothguiscale.ExactScaleWindow;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.TextInputManager;
import com.mojang.blaze3d.platform.Window;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TextInputManager.class)
abstract class TextInputManagerMixin {
	@Shadow @Final private Window window;

	@WrapOperation(
		method = "setTextInputArea",
		at = @At(value = "INVOKE", target = "Lorg/lwjgl/glfw/GLFW;glfwSetPreeditCursorRectangle(JIIII)V")
	)
	private void smoothguiscale$exactArea(long handle, int x, int y, int width, int height, Operation<Void> original, int x0, int y0, int x1, int y1) {
		double scale = ((ExactScaleWindow) (Object) this.window).smoothguiscale$getScale();
		original.call(handle, (int) (x0 * scale), (int) (y0 * scale), (int) ((x1 - x0) * scale), (int) ((y1 - y0) * scale));
	}
}

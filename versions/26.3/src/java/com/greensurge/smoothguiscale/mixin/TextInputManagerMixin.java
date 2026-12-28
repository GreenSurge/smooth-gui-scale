package com.greensurge.smoothguiscale.mixin;

import com.greensurge.smoothguiscale.ExactScaleWindow;
import com.mojang.blaze3d.platform.TextInputManager;
import com.mojang.blaze3d.platform.Window;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(TextInputManager.class)
abstract class TextInputManagerMixin {
	@Shadow @Final private Window window;

	@ModifyVariable(method = "setTextInputArea", at = @At("STORE"), ordinal = 0)
	private double smoothguiscale$exactArea(double wholeScale) {
		return wholeScale * ((ExactScaleWindow) (Object) this.window).smoothguiscale$getScale() / this.window.getGuiScale();
	}
}

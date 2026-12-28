package com.greensurge.smoothguiscale.mixin;

import com.greensurge.smoothguiscale.ExactScaleWindow;
import com.mojang.blaze3d.platform.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Window.class)
abstract class WindowMixin implements ExactScaleWindow {
	@Shadow private int framebufferWidth;
	@Shadow private int framebufferHeight;
	@Shadow private int guiScaledWidth;
	@Shadow private int guiScaledHeight;

	@Unique private double smoothguiscale$scale = 1.0;

	@Shadow public abstract void setGuiScale(int scale);

	@Inject(method = "setGuiScale", at = @At("TAIL"))
	private void smoothguiscale$wholeScale(int scale, CallbackInfo ci) {
		this.smoothguiscale$scale = scale;
	}

	@Override
	public double smoothguiscale$getScale() {
		return this.smoothguiscale$scale > 0.0 ? this.smoothguiscale$scale : 1.0;
	}

	@Override
	public void smoothguiscale$setScale(double scale) {
		this.setGuiScale((int) Math.ceil(scale));
		this.smoothguiscale$scale = scale;
		this.guiScaledWidth = (int) Math.ceil(this.framebufferWidth / scale);
		this.guiScaledHeight = (int) Math.ceil(this.framebufferHeight / scale);
	}
}

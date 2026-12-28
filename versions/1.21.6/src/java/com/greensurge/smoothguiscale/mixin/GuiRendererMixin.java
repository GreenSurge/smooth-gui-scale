package com.greensurge.smoothguiscale.mixin;

import com.greensurge.smoothguiscale.ExactScaleWindow;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderPass;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.CachedOrthoProjectionMatrixBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.platform.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = GuiRenderer.class, priority = 900)
abstract class GuiRendererMixin {
	@Shadow private int cachedGuiScale;

	@Unique private double smoothguiscale$cachedScale;

	@Unique
	private static double smoothguiscale$scale() {
		return ((ExactScaleWindow) (Object) Minecraft.getInstance().getWindow()).smoothguiscale$getScale();
	}

	@WrapOperation(
		method = "draw",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/CachedOrthoProjectionMatrixBuffer;getBuffer(FF)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;")
	)
	private GpuBufferSlice smoothguiscale$exactProjection(CachedOrthoProjectionMatrixBuffer buffer, float width, float height, Operation<GpuBufferSlice> original) {
		Window window = Minecraft.getInstance().getWindow();
		double scale = smoothguiscale$scale();
		return original.call(buffer, (float) (window.getWidth() / scale), (float) (window.getHeight() / scale));
	}

	@Inject(method = "getGuiScaleInvalidatingItemAtlasIfChanged", at = @At("HEAD"))
	private void smoothguiscale$refreshItems(CallbackInfoReturnable<Integer> cir) {
		double scale = smoothguiscale$scale();
		if (scale != this.smoothguiscale$cachedScale) {
			this.smoothguiscale$cachedScale = scale;
			this.cachedGuiScale = -1;
		}
	}

	@ModifyVariable(method = "prepareItemElements", at = @At("STORE"), ordinal = 1)
	private int smoothguiscale$itemSize(int vanillaSize) {
		return (int) Math.round(16 * smoothguiscale$scale());
	}

	@Inject(method = "enableScissor", at = @At("HEAD"), cancellable = true)
	private void smoothguiscale$exactScissor(ScreenRectangle area, RenderPass pass, CallbackInfo ci) {
		double scale = smoothguiscale$scale();
		if (scale == Math.rint(scale)) {
			return;
		}
		Window window = Minecraft.getInstance().getWindow();
		int left = Math.clamp(Math.round(area.left() * scale), 0, window.getWidth());
		int top = Math.clamp(Math.round(area.top() * scale), 0, window.getHeight());
		int right = Math.clamp(Math.round(area.right() * scale), left, window.getWidth());
		int bottom = Math.clamp(Math.round(area.bottom() * scale), top, window.getHeight());
		pass.enableScissor(left, window.getHeight() - bottom, right - left, bottom - top);
		ci.cancel();
	}
}

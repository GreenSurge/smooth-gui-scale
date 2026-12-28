package com.greensurge.smoothguiscale.mixin;

import com.greensurge.smoothguiscale.ExactScaleWindow;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PictureInPictureRenderer.class)
abstract class PictureInPictureRendererMixin {
	@Shadow private GpuTexture texture;

	@Inject(method = "blitTexture", at = @At("HEAD"))
	private void smoothguiscale$smoothShrink(CallbackInfo ci) {
		double scale = ((ExactScaleWindow) (Object) Minecraft.getInstance().getWindow()).smoothguiscale$getScale();
		this.texture.setTextureFilter(scale == Math.rint(scale) ? FilterMode.NEAREST : FilterMode.LINEAR, false);
	}
}

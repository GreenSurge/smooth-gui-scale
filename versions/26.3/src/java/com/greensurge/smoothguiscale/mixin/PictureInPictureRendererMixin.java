package com.greensurge.smoothguiscale.mixin;

import com.greensurge.smoothguiscale.ExactScaleWindow;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(PictureInPictureRenderer.class)
abstract class PictureInPictureRendererMixin {
	@ModifyArg(
		method = "blitTexture",
		at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/SamplerCache;getRepeat(Lcom/mojang/renderpearl/api/textures/FilterMode;)Lcom/mojang/renderpearl/api/textures/GpuSampler;")
	)
	private FilterMode smoothguiscale$smoothShrink(FilterMode vanilla) {
		double scale = ((ExactScaleWindow) (Object) Minecraft.getInstance().getWindow()).smoothguiscale$getScale();
		return scale == Math.rint(scale) ? vanilla : FilterMode.LINEAR;
	}
}

package com.greensurge.smoothguiscale.mixin;

import com.greensurge.smoothguiscale.GuiScale;
import java.util.function.Function;
import net.caffeinemc.mods.sodium.client.gui.options.OptionImpl;
import net.caffeinemc.mods.sodium.client.gui.options.binding.GenericBinding;
import net.caffeinemc.mods.sodium.client.gui.options.binding.OptionBinding;
import net.caffeinemc.mods.sodium.client.gui.options.control.SliderControl;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.gui.options.OptionImpl$Builder", remap = false)
abstract class OldSodiumOptionMixin {
	@Shadow private Component name;
	@Shadow private OptionBinding<Object, Object> binding;
	@Shadow private Function<Object, Object> control;

	@Inject(method = "build", at = @At("HEAD"), remap = false)
	@SuppressWarnings({"unchecked", "rawtypes"})
	private void smoothguiscale$slider(CallbackInfoReturnable<OptionImpl<?, ?>> cir) {
		if (this.name != null && this.name.getContents() instanceof TranslatableContents text && text.getKey().equals("options.guiScale")) {
			this.binding = new GenericBinding<>((options, value) -> GuiScale.set((Integer) value), options -> GuiScale.get());
			this.control = option -> new SliderControl((OptionImpl) option, GuiScale.AUTO, GuiScale.sliderMax(), 1, GuiScale::label);
		}
	}
}

package com.greensurge.smoothguiscale;

import net.caffeinemc.mods.sodium.api.config.ConfigEntryPoint;
import net.caffeinemc.mods.sodium.api.config.ConfigState;
import net.caffeinemc.mods.sodium.api.config.option.Range;
import net.caffeinemc.mods.sodium.api.config.structure.ConfigBuilder;
import net.minecraft.resources.ResourceLocation;

public final class SodiumSettings implements ConfigEntryPoint {
	private static final ResourceLocation GUI_SCALE = ResourceLocation.parse("sodium:general.gui_scale");

	@Override
	public void registerConfigLate(ConfigBuilder builder) {
		builder.registerOwnModOptions().registerOptionOverlay(
			GUI_SCALE,
			builder.createIntegerOption(GUI_SCALE)
				.setBinding(GuiScale::set, GuiScale::get)
				.setDefaultValue(GuiScale.AUTO)
				.setValueFormatter(GuiScale::label)
				.setValidatorProvider(
					state -> new Range(GuiScale.AUTO, GuiScale.sliderMax(), 1),
					ConfigState.UPDATE_ON_REBUILD,
					ConfigState.UPDATE_ON_APPLY
				)
		);
	}
}

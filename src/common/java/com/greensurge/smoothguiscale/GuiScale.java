package com.greensurge.smoothguiscale;

import com.mojang.blaze3d.platform.Window;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Optional;
import java.util.Properties;
import com.mojang.serialization.Codec;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class GuiScale {
	public static final int AUTO = 9;
	public static final int MIN = 10;
	private static final int HARD_MAX = 1000;

	private static final Logger LOGGER = LoggerFactory.getLogger("Smooth GUI Scale");
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("smoothguiscale.properties");

	private static boolean loaded;
	private static int saved = AUTO;
	private static OptionInstance<Integer> option;

	private GuiScale() {
	}

	public static int get() {
		if (!loaded) {
			load();
		}
		return saved;
	}

	public static void set(int tenths) {
		int value = sanitize(tenths);
		if (value == get()) {
			return;
		}
		saved = value;
		save();
		Resize.now(Minecraft.getInstance());
	}

	public static double effective(Window window, int vanillaAuto) {
		int value = get();
		return value == AUTO ? vanillaAuto : Math.min(value, windowMax(window)) / 10.0;
	}

	public static int windowMax(Window window) {
		int max = (int) Math.min(window.getWidth() * 10L / 320, window.getHeight() * 10L / 240);
		return Math.clamp(max, MIN, HARD_MAX);
	}

	public static int sliderMax() {
		return Math.max(get(), windowMax(Minecraft.getInstance().getWindow()));
	}

	public static Component label(int tenths) {
		return tenths <= AUTO
			? Component.translatable("options.guiScale.auto")
			: Component.literal(String.format(Locale.ROOT, "%.1fx", tenths / 10.0));
	}

	public static OptionInstance<Integer> option() {
		if (option == null) {
			option = new OptionInstance<>(
				"options.guiScale",
				OptionInstance.noTooltip(),
				(caption, value) -> Options.genericValueLabel(caption, label(value)),
				new SliderRange(),
				AUTO,
				GuiScale::set
			);
		}
		option.set(get());
		return option;
	}

	private static int sanitize(int tenths) {
		return tenths < MIN ? AUTO : Math.min(tenths, HARD_MAX);
	}

	private static void load() {
		loaded = true;
		if (Files.exists(FILE)) {
			try (var reader = Files.newBufferedReader(FILE)) {
				Properties properties = new Properties();
				properties.load(reader);
				String value = properties.getProperty("scale", "auto").trim();
				saved = value.equalsIgnoreCase("auto") ? AUTO : sanitize((int) Math.round(Double.parseDouble(value) * 10));
			} catch (IOException | IllegalArgumentException e) {
				LOGGER.warn("Couldn't read {}, using the automatic GUI scale", FILE, e);
			}
			return;
		}

		int vanilla = Minecraft.getInstance().options.guiScale().get();
		saved = vanilla <= 0 ? AUTO : sanitize(Math.min(vanilla, HARD_MAX) * 10);
	}

	private static void save() {
		String value = saved == AUTO ? "auto" : String.format(Locale.ROOT, "%.1f", saved / 10.0);
		try {
			Files.createDirectories(FILE.getParent());
			Path temp = FILE.resolveSibling(FILE.getFileName() + ".tmp");
			Files.writeString(temp, "# GUI scale: auto, or a number such as 2.5\nscale=" + value + "\n");
			Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			LOGGER.error("Couldn't save the GUI scale to {}", FILE, e);
		}
	}

	private record SliderRange() implements OptionInstance.IntRangeBase {
		@Override
		public int minInclusive() {
			return AUTO;
		}

		@Override
		public int maxInclusive() {
			return sliderMax();
		}

		@Override
		public Optional<Integer> validateValue(Integer value) {
			return Optional.of(Math.clamp(value, AUTO, HARD_MAX));
		}

		@Override
		public Codec<Integer> codec() {
			return Codec.INT;
		}

		@Override
		public boolean applyValueImmediately() {
			return false;
		}
	}
}

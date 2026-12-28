package com.greensurge.smoothguiscale;

import net.minecraft.client.Minecraft;

final class Resize {
	private Resize() {
	}

	static void now(Minecraft minecraft) {
		minecraft.resizeDisplay();
	}
}

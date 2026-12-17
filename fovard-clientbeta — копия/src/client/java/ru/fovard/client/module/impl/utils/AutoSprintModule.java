package ru.fovard.client.module.impl.utils;

import net.minecraft.client.Minecraft;
import ru.fovard.client.module.Category;
import ru.fovard.client.module.Module;

public class AutoSprintModule extends Module {
	public AutoSprintModule() {
		super("Auto Sprint", "Автоматический бег (Toggle Sprint)", Category.UTILS);
	}

	@Override
	public void onTick(Minecraft mc) {
		if (mc.player == null || mc.screen != null) {
			return;
		}
		if (mc.options.keyUp.isDown() && !mc.player.isShiftKeyDown()) {
			mc.options.keySprint.setDown(true);
		}
	}

	@Override
	protected void onDisable() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.options != null) {
			mc.options.keySprint.setDown(false);
		}
	}
}

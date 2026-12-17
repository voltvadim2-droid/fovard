package ru.fovard.client.module.impl.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import ru.fovard.client.module.Category;
import ru.fovard.client.module.Module;
import ru.fovard.client.setting.NumberSetting;

public class AutoRespawnModule extends Module {
	private final NumberSetting delaySetting;
	private long deathDetectedAt = -1L;

	public AutoRespawnModule() {
		super("Auto Respawn", "Автоматическое возрождение после смерти", Category.UTILS);
		this.delaySetting = addSetting(new NumberSetting("Delay", 200, 0, 2000, 50, "ms"));
	}

	@Override
	public void onTick(Minecraft mc) {
		if (mc.player == null) {
			deathDetectedAt = -1L;
			return;
		}
		if (mc.screen instanceof DeathScreen) {
			long now = System.currentTimeMillis();
			if (deathDetectedAt == -1L) {
				deathDetectedAt = now;
			}
			if (now - deathDetectedAt >= delaySetting.getIntValue()) {
				mc.player.respawn();
				mc.setScreen(null);
				deathDetectedAt = -1L;
			}
		} else {
			deathDetectedAt = -1L;
		}
	}

	@Override
	protected void onDisable() {
		deathDetectedAt = -1L;
	}
}

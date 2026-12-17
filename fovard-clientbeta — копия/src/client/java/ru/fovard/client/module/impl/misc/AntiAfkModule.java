package ru.fovard.client.module.impl.misc;

import net.minecraft.client.Minecraft;
import ru.fovard.client.module.Category;
import ru.fovard.client.module.Module;
import ru.fovard.client.setting.BooleanSetting;
import ru.fovard.client.setting.NumberSetting;

public class AntiAfkModule extends Module {
	private final NumberSetting intervalSetting;
	private final BooleanSetting jumpSetting;
	private long lastActionAt = 0L;
	private int yawSign = 1;

	public AntiAfkModule() {
		super("Anti AFK", "Лёгкое действие раз в N секунд против кика за АФК", Category.MISC);
		this.intervalSetting = addSetting(new NumberSetting("Interval", 30, 10, 120, 5, "s"));
		this.jumpSetting = addSetting(new BooleanSetting("Jump", true));
	}

	@Override
	public void onTick(Minecraft mc) {
		if (mc.player == null || mc.screen != null) {
			return;
		}
		long now = System.currentTimeMillis();
		long intervalMs = intervalSetting.getIntValue() * 1000L;
		if (lastActionAt == 0L) {
			lastActionAt = now;
			return;
		}
		if (now - lastActionAt >= intervalMs) {
			lastActionAt = now;
			if (jumpSetting.getValue() && mc.player.onGround()) {
				mc.player.jumpFromGround();
			} else {
				mc.player.setYRot(mc.player.getYRot() + yawSign * 2.5f);
				yawSign = -yawSign;
			}
		}
	}

	@Override
	protected void onDisable() {
		lastActionAt = 0L;
	}
}

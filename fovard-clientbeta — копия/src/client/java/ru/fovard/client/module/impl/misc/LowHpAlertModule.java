package ru.fovard.client.module.impl.misc;

import ru.fovard.client.util.FovardFont;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import ru.fovard.client.gui.GuiRenderer;
import ru.fovard.client.hud.HudPositionManager;
import ru.fovard.client.module.Category;
import ru.fovard.client.module.Module;
import ru.fovard.client.setting.BooleanSetting;
import ru.fovard.client.setting.NumberSetting;

public class LowHpAlertModule extends Module {
	private static LowHpAlertModule instance;

	private final NumberSetting thresholdSetting;
	private final BooleanSetting soundSetting;
	private boolean wasLow = false;

	public LowHpAlertModule() {
		super("Low HP Alert", "Предупреждение на экране при низком здоровье", Category.MISC);
		instance = this;
		this.thresholdSetting = addSetting(new NumberSetting("Threshold", 10, 2, 18, 1, "HP"));
		this.soundSetting = addSetting(new BooleanSetting("Sound", true));
	}

	@Override
	public void onTick(Minecraft mc) {
		if (mc.player == null || !mc.player.isAlive()) {
			wasLow = false;
			return;
		}
		float hp = mc.player.getHealth() + mc.player.getAbsorptionAmount();
		boolean isLow = hp <= thresholdSetting.getIntValue();
		if (isLow && !wasLow && soundSetting.getValue() && mc.getSoundManager() != null) {
			mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_PLING.value(), 1.4f, 0.7f));
		}
		wasLow = isLow;
	}

	public static void renderAlert(GuiGraphics g, DeltaTracker deltaTracker) {
		if (instance == null || !instance.isEnabled()) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || !mc.player.isAlive() || mc.options.hideGui) {
			return;
		}
		float hp = mc.player.getHealth() + mc.player.getAbsorptionAmount();
		if (hp > instance.thresholdSetting.getIntValue()) {
			return;
		}

		int sw = mc.getWindow().getGuiScaledWidth();
		int sh = mc.getWindow().getGuiScaledHeight();
		int alpha = (int) (140 + 80 * Math.sin(System.currentTimeMillis() / 120.0));
		int border = (alpha << 24) | 0xFF3355;
		String text = String.format("! НИЗКОЕ HP (%.1f) !", hp);
		int boxW = FovardFont.width(text) + 18;
		var pos = HudPositionManager.getOrCreate(HudPositionManager.LOW_HP, (sw - boxW) / 2, sh / 2 - 48, boxW, 18);
		int x = pos.x;
		int y = pos.y;
		GuiRenderer.drawRoundedBox(g, x, y, boxW, 18, 4, 0x88280610, border);
		GuiRenderer.drawCenteredText(g, null, text, x + boxW / 2, y + 5, 0xFFFF6677);
	}

	@Override
	protected void onDisable() {
		wasLow = false;
	}
}

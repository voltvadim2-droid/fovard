package ru.fovard.client.module.impl.visuals;

import ru.fovard.client.util.FovardFont;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import ru.fovard.client.FovardClient;
import ru.fovard.client.gui.GuiRenderer;
import ru.fovard.client.hud.HudPositionManager;
import ru.fovard.client.module.Category;
import ru.fovard.client.module.Module;
import ru.fovard.client.setting.BooleanSetting;
import ru.fovard.client.setting.ModeSetting;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class HudModule extends Module {
	private static HudModule instance;

	private final ModeSetting themeSetting;
	private final BooleanSetting watermarkSetting;
	private final BooleanSetting moduleListSetting;
	private final BooleanSetting coordsSetting;
	private final BooleanSetting armorHudSetting;
	private final BooleanSetting potionsSetting;
	private final BooleanSetting keystrokesSetting;
	private final BooleanSetting cooldownsSetting;
	private final BooleanSetting notificationsSetting;

	private final Map<Module, Float> moduleSlideAnim = new HashMap<>();
	private final List<Toast> toasts = new ArrayList<>();

	private static final ItemStack[] COOLDOWN_TRACKED = {
			new ItemStack(Items.ENDER_PEARL),
			new ItemStack(Items.GOLDEN_APPLE),
			new ItemStack(Items.ENCHANTED_GOLDEN_APPLE),
			new ItemStack(Items.CHORUS_FRUIT),
			new ItemStack(Items.SHIELD),
			new ItemStack(Items.WIND_CHARGE),
			new ItemStack(Items.SNOWBALL),
			new ItemStack(Items.TOTEM_OF_UNDYING)
	};

	private static class Toast {
		final String text;
		final boolean enabled;
		final long createdAt;

		Toast(String text, boolean enabled) {
			this.text = text;
			this.enabled = enabled;
			this.createdAt = System.currentTimeMillis();
		}
	}

	public HudModule() {
		super("HUD", "Неоновый оверлей fovard client на экране", Category.VISUALS);
		instance = this;
		this.themeSetting = addSetting(new ModeSetting("Theme", "Neon", "Neon", "Aurora", "Astolfo", "Pulse"));
		this.watermarkSetting = addSetting(new BooleanSetting("Watermark", true));
		this.moduleListSetting = addSetting(new BooleanSetting("Module List", true));
		this.coordsSetting = addSetting(new BooleanSetting("Coords", true));
		this.armorHudSetting = addSetting(new BooleanSetting("Armor HUD", true));
		this.potionsSetting = addSetting(new BooleanSetting("Potions", true));
		this.keystrokesSetting = addSetting(new BooleanSetting("Keystrokes", true));
		this.cooldownsSetting = addSetting(new BooleanSetting("Cooldowns", true));
		this.notificationsSetting = addSetting(new BooleanSetting("Notifications", true));
		setEnabled(true);
	}

	public static void pushNotification(String moduleName, boolean enabled) {
		if (instance == null || !instance.isEnabled() || !instance.notificationsSetting.getValue()) {
			return;
		}
		instance.toasts.add(new Toast(moduleName + (enabled ? " включен" : " выключен"), enabled));
		if (instance.toasts.size() > 5) {
			instance.toasts.remove(0);
		}
	}

	public static String getTheme() {
		return instance == null ? "Neon" : instance.themeSetting.getMode();
	}

	public static void renderHud(GuiGraphics g, DeltaTracker deltaTracker) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null || mc.options.hideGui) {
			return;
		}
		if (instance == null || !instance.isEnabled()) {
			return;
		}

		int sw = mc.getWindow().getGuiScaledWidth();
		int sh = mc.getWindow().getGuiScaledHeight();
		String theme = instance.themeSetting.getMode();

		if (instance.watermarkSetting.getValue()) {
			renderWatermark(g, mc, theme);
		}
		if (instance.moduleListSetting.getValue()) {
			instance.renderModuleList(g, mc, sw, theme);
		}
		if (instance.coordsSetting.getValue()) {
			renderCoords(g, mc, sh, theme);
		}
		if (instance.armorHudSetting.getValue()) {
			renderArmor(g, mc, sw, sh);
		}
		if (instance.potionsSetting.getValue()) {
			renderPotions(g, mc, sw, sh, theme);
		}
		if (instance.keystrokesSetting.getValue()) {
			renderKeystrokes(g, mc, theme);
		}
		if (instance.cooldownsSetting.getValue()) {
			renderCooldowns(g, mc, deltaTracker.getGameTimeDeltaPartialTick(true), theme);
		}
		if (instance.notificationsSetting.getValue()) {
			instance.renderNotifications(g, mc, sw, sh, theme);
		}
	}

	private static void renderWatermark(GuiGraphics g, Minecraft mc, String theme) {
		int fps = mc.getFps();
		int ping = 0;
		if (mc.getConnection() != null && mc.player != null) {
			PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
			if (info != null) {
				ping = info.getLatency();
			}
		}
		double dx = mc.player.getX() - mc.player.xo;
		double dz = mc.player.getZ() - mc.player.zo;
		double bps = Math.hypot(dx, dz) * 20.0;
		String bpsStr = String.format(Locale.ROOT, "%.1f", bps);

		String stats = "fovard  |  " + fps + " fps  |  " + ping + "ms  |  " + bpsStr + " b/s";
		int badgeW = 20;
		int w = badgeW + FovardFont.width(stats) + 16;
		int h = 18;
		var pos = HudPositionManager.getOrCreate(HudPositionManager.WATERMARK, 7, 7, w, h);
		int x = pos.x;
		int y = pos.y;
		int c1 = GuiRenderer.getThemeColor(theme, 0);
		int c2 = GuiRenderer.getThemeColor(theme, 4);

		GuiRenderer.drawGlowBox(g, x, y, w, h, 5, c1);
		GuiRenderer.drawRoundedBox(g, x, y, w, h, 5, 0xAA081020, GuiRenderer.withAlpha(c1, 190));
		GuiRenderer.drawGradientH(g, x + 4, y, w - 8, 2, c1, c2);

		// Glowing FC badge
		GuiRenderer.drawRoundedBox(g, x + 3, y + 3, 16, 12, 3, GuiRenderer.withAlpha(c1, 60), c1);
		GuiRenderer.drawCenteredText(g, null, "fc", x + 11, y + 5, 0xFFFFFFFF);
		FovardFont.draw(g, stats, x + 24, y + 5, 0xFFEAF7FF);
	}

	private void renderModuleList(GuiGraphics g, Minecraft mc, int sw, String theme) {
		List<Module> all = new ArrayList<>();
		for (Module mod : FovardClient.getInstance().getModuleManager().getModules()) {
			if (mod == this) {
				continue;
			}
			float cur = moduleSlideAnim.getOrDefault(mod, mod.isEnabled() ? 1.0f : 0.0f);
			float target = mod.isEnabled() ? 1.0f : 0.0f;
			float next = cur + (target - cur) * 0.22f;
			if (Math.abs(next - target) < 0.01f) {
				next = target;
			}
			moduleSlideAnim.put(mod, next);
			if (next > 0.02f) {
				all.add(mod);
			}
		}

		all.sort(Comparator.comparingInt((Module m) -> FovardFont.width(m.getName())).reversed());
		if (all.isEmpty()) {
			return;
		}

		int maxW = FovardFont.width(all.get(0).getName()) + 12;
		int totalH = all.size() * 13;
		var pos = HudPositionManager.getOrCreate(HudPositionManager.MODULE_LIST, sw - maxW - 7, 7, maxW, totalH);

		int y = pos.y;
		int idx = 0;
		for (Module mod : all) {
			float anim = moduleSlideAnim.getOrDefault(mod, 1.0f);
			String name = mod.getName();
			int textW = FovardFont.width(name);
			int boxW = textW + 12;
			int targetX = pos.x + pos.w - boxW;
			int x = Math.round(targetX + (1.0f - anim) * (boxW + 14));
			int color = GuiRenderer.getThemeColor(theme, idx * 2);

			int bgAlpha = Math.round(145 * anim);
			g.fill(x, y, x + boxW, y + 13, GuiRenderer.withAlpha(0x091122, bgAlpha));
			g.fill(x + boxW - 2, y, x + boxW, y + 13, GuiRenderer.withAlpha(color, Math.round(255 * anim)));
			FovardFont.draw(g, name, x + 5, y + 3, GuiRenderer.withAlpha(color, Math.round(255 * anim)));
			y += Math.round(13 * anim);
			idx++;
		}
	}

	private static void renderCoords(GuiGraphics g, Minecraft mc, int sh, String theme) {
		int x = (int) Math.floor(mc.player.getX());
		int y = (int) Math.floor(mc.player.getY());
		int z = (int) Math.floor(mc.player.getZ());
		String dim = mc.level.dimension().identifier().getPath();

		String extra;
		if ("the_nether".equals(dim)) {
			extra = "OW: " + (x * 8) + " " + (z * 8);
		} else if ("overworld".equals(dim)) {
			extra = "Nether: " + Math.floorDiv(x, 8) + " " + Math.floorDiv(z, 8);
		} else {
			extra = dim;
		}

		String text = "XYZ: " + x + " " + y + " " + z + "  |  " + extra;
		int boxW = FovardFont.width(text) + 14;
		var pos = HudPositionManager.getOrCreate(HudPositionManager.COORDS, 7, sh - 22, boxW, 15);
		int accent = GuiRenderer.getThemeColor(theme, 3);
		GuiRenderer.drawRoundedBox(g, pos.x, pos.y, boxW, 15, 4, 0x99081020, GuiRenderer.withAlpha(accent, 165));
		FovardFont.draw(g, text, pos.x + 7, pos.y + 4, 0xFFE2F4FF);
	}

	private static void renderArmor(GuiGraphics g, Minecraft mc, int sw, int sh) {
		EquipmentSlot[] slots = {
				EquipmentSlot.HEAD,
				EquipmentSlot.CHEST,
				EquipmentSlot.LEGS,
				EquipmentSlot.FEET
		};
		var pos = HudPositionManager.getOrCreate(HudPositionManager.ARMOR, sw / 2 + 12, sh - 58, 78, 18);
		int startX = pos.x;
		int y = pos.y;
		for (int i = 0; i < slots.length; i++) {
			ItemStack stack = mc.player.getItemBySlot(slots[i]);
			if (!stack.isEmpty()) {
				int ix = startX + i * 20;
				g.renderItem(stack, ix, y);
				g.renderItemDecorations(mc.font, stack, ix, y);
				if (stack.isDamageableItem()) {
					int max = stack.getMaxDamage();
					int rem = max - stack.getDamageValue();
					float pct = Math.max(0.0f, Math.min(1.0f, (float) rem / max));
					int barColor = pct > 0.5f
							? GuiRenderer.lerpColor(0xFFFFD83B, 0xFF3BFF8A, (pct - 0.5f) * 2.0f)
							: GuiRenderer.lerpColor(0xFFFF3B5C, 0xFFFFD83B, pct * 2.0f);
					g.fill(ix + 1, y + 16, ix + 15, y + 18, 0x99060A12);
					g.fill(ix + 1, y + 16, ix + 1 + Math.round(14 * pct), y + 18, barColor);
				}
			}
		}
	}

	private static void renderPotions(GuiGraphics g, Minecraft mc, int sw, int sh, String theme) {
		var effects = mc.player.getActiveEffects();
		if (effects.isEmpty()) {
			return;
		}
		int maxW = 90;
		int totalH = effects.size() * 16;
		var pos = HudPositionManager.getOrCreate(HudPositionManager.POTIONS, sw - maxW - 7, sh - totalH - 6, maxW, totalH);
		int y = pos.y + totalH - 14;
		int idx = 0;
		for (MobEffectInstance eff : effects) {
			String name = eff.getEffect().value().getDisplayName().getString();
			int amp = eff.getAmplifier() + 1;
			String lvl = amp > 1 ? " " + amp : "";
			int secs = Math.max(0, eff.getDuration() / 20);
			String time = String.format("%d:%02d", secs / 60, secs % 60);
			String line = name + lvl + "  " + time;
			int textW = FovardFont.width(line);
			int boxW = textW + 12;
			int x = pos.x + pos.w - boxW;
			int accent = GuiRenderer.getThemeColor(theme, idx + 2);
			GuiRenderer.drawRoundedBox(g, x, y, boxW, 14, 4, 0x88081020, GuiRenderer.withAlpha(accent, 140));
			g.drawString(mc.font, line, x + 6, y + 3, 0xFFE4F4FF, false);
			y -= 16;
			idx++;
		}
	}

	private static void renderKeystrokes(GuiGraphics g, Minecraft mc, String theme) {
		int keySize = 18;
		int gap = 2;
		int totalW = keySize * 3 + gap * 2;
		int totalH = keySize * 2 + gap * 3 + 14 + 12;
		var pos = HudPositionManager.getOrCreate(HudPositionManager.KEYSTROKES, 7, 32, totalW, totalH);
		int baseX = pos.x;
		int baseY = pos.y;
		int accent = GuiRenderer.getThemeColor(theme, 1);

		drawKeyBox(g, mc, "W", baseX + keySize + gap, baseY, keySize, keySize, mc.options.keyUp.isDown(), accent);
		drawKeyBox(g, mc, "A", baseX, baseY + keySize + gap, keySize, keySize, mc.options.keyLeft.isDown(), accent);
		drawKeyBox(g, mc, "S", baseX + keySize + gap, baseY + keySize + gap, keySize, keySize, mc.options.keyDown.isDown(), accent);
		drawKeyBox(g, mc, "D", baseX + (keySize + gap) * 2, baseY + keySize + gap, keySize, keySize, mc.options.keyRight.isDown(), accent);

		int row2Y = baseY + (keySize + gap) * 2;
		int halfW = (keySize * 3 + gap * 2 - gap) / 2;
		drawKeyBox(g, mc, "LMB", baseX, row2Y, halfW, 14, mc.options.keyAttack.isDown(), accent);
		drawKeyBox(g, mc, "RMB", baseX + halfW + gap, row2Y, halfW + 1, 14, mc.options.keyUse.isDown(), accent);

		int row3Y = row2Y + 14 + gap;
		drawKeyBox(g, mc, "SPACE", baseX, row3Y, keySize * 3 + gap * 2, 12, mc.options.keyJump.isDown(), accent);
	}

	private static void renderCooldowns(GuiGraphics g, Minecraft mc, float partialTick, String theme) {
		List<ItemStack> active = new ArrayList<>();
		List<Float> pcts = new ArrayList<>();
		for (ItemStack stack : COOLDOWN_TRACKED) {
			float pct = mc.player.getCooldowns().getCooldownPercent(stack, partialTick);
			if (pct > 0.01f) {
				active.add(stack);
				pcts.add(pct);
			}
		}
		if (active.isEmpty()) {
			return;
		}

		int w = 104;
		int h = 16 + active.size() * 18;
		var pos = HudPositionManager.getOrCreate(HudPositionManager.COOLDOWNS, 7, 110, w, h);
		int x = pos.x;
		int y = pos.y;
		int accent = GuiRenderer.getThemeColor(theme, 2);
		GuiRenderer.drawRoundedBox(g, x, y, w, h, 5, 0x88081020, GuiRenderer.withAlpha(accent, 175));
		FovardFont.draw(g, "Cooldowns", x + 6, y + 4, 0xFFEAF7FF);

		int cy = y + 15;
		for (int i = 0; i < active.size(); i++) {
			ItemStack stack = active.get(i);
			float pct = pcts.get(i);
			g.renderItem(stack, x + 5, cy);
			int barX = x + 24;
			int barW = w - 30;
			int barY = cy + 6;
			GuiRenderer.drawRoundedBox(g, barX, barY, barW, 4, 2, 0x9912203A, 0x00000000);
			GuiRenderer.drawGradientH(g, barX, barY, Math.max(2, Math.round(barW * pct)), 4, accent, GuiRenderer.getThemeColor(theme, 6));
			cy += 18;
		}
	}

	private void renderNotifications(GuiGraphics g, Minecraft mc, int sw, int sh, String theme) {
		long now = System.currentTimeMillis();
		toasts.removeIf(t -> now - t.createdAt > 2200L);
		if (toasts.isEmpty()) {
			return;
		}

		int y = sh - 44;
		for (int i = toasts.size() - 1; i >= 0; i--) {
			Toast t = toasts.get(i);
			long age = now - t.createdAt;
			float slide = age < 180L ? (age / 180.0f) : (age > 1900L ? Math.max(0.0f, (2200L - age) / 300.0f) : 1.0f);
			int boxW = FovardFont.width(t.text) + 20;
			int x = Math.round(sw - (boxW + 8) * slide);
			int accent = t.enabled ? GuiRenderer.getThemeColor(theme, i) : 0xFFFF5277;
			int alpha = Math.round(220 * slide);
			GuiRenderer.drawRoundedBox(g, x, y, boxW, 16, 4, GuiRenderer.withAlpha(0x091122, alpha), GuiRenderer.withAlpha(accent, alpha));
			g.fill(x + 2, y + 3, x + 4, y + 13, GuiRenderer.withAlpha(accent, alpha));
			FovardFont.draw(g, t.text, x + 9, y + 4, GuiRenderer.withAlpha(0xFFFFFFFF, Math.round(255 * slide)));
			y -= 20;
		}
	}

	private static void drawKeyBox(GuiGraphics g, Minecraft mc, String label, int x, int y, int w, int h, boolean pressed, int accent) {
		int fill = pressed ? GuiRenderer.withAlpha(accent, 130) : 0x77081020;
		int border = pressed ? accent : 0x66446690;
		GuiRenderer.drawRoundedBox(g, x, y, w, h, 3, fill, border);
		int textY = y + (h - 7) / 2;
		GuiRenderer.drawCenteredText(g, null, label, x + w / 2, textY, pressed ? 0xFFFFFFFF : 0xFFADC4E0);
	}
}

package ru.fovard.client.module.impl.visuals;

import ru.fovard.client.util.FovardFont;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import ru.fovard.client.gui.GuiRenderer;
import ru.fovard.client.gui.MenushkaScreen;
import ru.fovard.client.hud.HudPositionManager;
import ru.fovard.client.module.Category;
import ru.fovard.client.module.Module;
import ru.fovard.client.module.impl.misc.NameProtectModule;
import ru.fovard.client.setting.BooleanSetting;
import ru.fovard.client.setting.ModeSetting;

import java.util.Locale;

public class TargetHudModule extends Module {
	private static TargetHudModule instance;

	private final ModeSetting styleSetting;
	private final BooleanSetting showHeadSetting;
	private final BooleanSetting distanceSetting;
	private final BooleanSetting onlyPlayersSetting;

	private LivingEntity currentTarget;
	private long lastTargetSeenAt = 0L;
	private float hpAnim = 0.0f;
	private float trailAnim = 0.0f;
	private float absAnim = 0.0f;
	private float openAnim = 0.0f;

	public TargetHudModule() {
		super("Target HUD", "Карточка цели с плавной полоской HP и головой игрока", Category.VISUALS);
		instance = this;
		this.styleSetting = addSetting(new ModeSetting("Style", "Neon", "Neon", "Glass"));
		this.showHeadSetting = addSetting(new BooleanSetting("Show Head", true));
		this.distanceSetting = addSetting(new BooleanSetting("Distance", true));
		this.onlyPlayersSetting = addSetting(new BooleanSetting("Only Players", false));
		setEnabled(true);
	}

	public static LivingEntity getCurrentTarget() {
		if (instance == null || !instance.isEnabled()) {
			return null;
		}
		if ((System.currentTimeMillis() - instance.lastTargetSeenAt) >= 4000L) {
			return null;
		}
		return instance.currentTarget;
	}

	public static void onAttackEntity(LivingEntity target) {
		if (instance == null || !instance.isEnabled() || target == null) {
			return;
		}
		if (instance.onlyPlayersSetting.getValue() && !(target instanceof Player)) {
			return;
		}
		instance.currentTarget = target;
		instance.lastTargetSeenAt = System.currentTimeMillis();
	}

	public static void renderTargetHud(GuiGraphics g, DeltaTracker deltaTracker) {
		if (instance == null || !instance.isEnabled()) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null || mc.options.hideGui) {
			return;
		}

		long now = System.currentTimeMillis();
		if (mc.crosshairPickEntity instanceof LivingEntity aimed && aimed.isAlive() && aimed != mc.player) {
			if (!instance.onlyPlayersSetting.getValue() || aimed instanceof Player) {
				instance.currentTarget = aimed;
				instance.lastTargetSeenAt = now;
			}
		} else if (mc.screen instanceof ChatScreen || mc.screen instanceof MenushkaScreen) {
			instance.currentTarget = mc.player;
			instance.lastTargetSeenAt = now;
		}

		boolean active = instance.currentTarget != null
				&& instance.currentTarget.isAlive()
				&& (now - instance.lastTargetSeenAt) < 4000L;

		float targetOpen = active ? 1.0f : 0.0f;
		instance.openAnim += (targetOpen - instance.openAnim) * 0.22f;
		if (instance.openAnim < 0.03f) {
			if (!active) {
				instance.currentTarget = null;
			}
			return;
		}

		LivingEntity target = instance.currentTarget;
		if (target == null) {
			return;
		}

		int sw = mc.getWindow().getGuiScaledWidth();
		int sh = mc.getWindow().getGuiScaledHeight();
		int cardW = 148;
		int cardH = 44;
		var pos = HudPositionManager.getOrCreate(HudPositionManager.TARGET_HUD, sw / 2 + 18, sh / 2 + 18, cardW, cardH);
		int x = pos.x;
		int y = pos.y;

		String theme = HudModule.getTheme();
		int accent1 = GuiRenderer.getThemeColor(theme, 0);
		int accent2 = GuiRenderer.getThemeColor(theme, 4);
		int alpha = Math.round(255 * instance.openAnim);

		g.pose().pushMatrix();
		float cx = x + cardW / 2.0f;
		float cy = y + cardH / 2.0f;
		float s = 0.85f + 0.15f * instance.openAnim;
		g.pose().translate(cx, cy);
		g.pose().scale(s, s);
		g.pose().translate(-cx, -cy);

		if (instance.styleSetting.is("Neon")) {
			GuiRenderer.drawGlowBox(g, x, y, cardW, cardH, 6, GuiRenderer.withAlpha(accent1, Math.round(140 * instance.openAnim)));
			GuiRenderer.drawRoundedBox(g, x, y, cardW, cardH, 6,
					GuiRenderer.withAlpha(0x091122, Math.round(205 * instance.openAnim)),
					GuiRenderer.withAlpha(accent1, Math.round(215 * instance.openAnim)));
			GuiRenderer.drawGradientH(g, x + 5, y, cardW - 10, 2,
					GuiRenderer.withAlpha(accent1, alpha),
					GuiRenderer.withAlpha(accent2, alpha));
		} else {
			GuiRenderer.drawRoundedBox(g, x, y, cardW, cardH, 6,
					GuiRenderer.withAlpha(0x0B1324, Math.round(165 * instance.openAnim)),
					GuiRenderer.withAlpha(0x7098C8, Math.round(150 * instance.openAnim)));
		}

		int contentX = x + 8;
		if (instance.showHeadSetting.getValue()) {
			int headSize = 28;
			int headY = y + 8;
			if (target instanceof Player player && mc.getConnection() != null) {
				PlayerInfo info = mc.getConnection().getPlayerInfo(player.getUUID());
				if (info != null) {
					PlayerFaceRenderer.draw(g, info.getSkin(), contentX, headY, headSize);
				} else {
					drawFallbackAvatar(g, mc, target, contentX, headY, headSize, accent1, alpha);
				}
			} else {
				drawFallbackAvatar(g, mc, target, contentX, headY, headSize, accent1, alpha);
			}
			GuiRenderer.drawOutline(g, contentX - 1, headY - 1, headSize + 2, headSize + 2, GuiRenderer.withAlpha(accent1, Math.round(170 * instance.openAnim)));
			contentX += headSize + 8;
		}

		String rawName = target.getName().getString();
		if (target == mc.player) {
			rawName = NameProtectModule.protect(rawName);
		}
		int maxNameW = (x + cardW - 8) - contentX;
		String name = FovardFont.width(rawName) > maxNameW
				? FovardFont.substrByWidth(rawName, maxNameW - 6) + ".."
				: rawName;
		FovardFont.draw(g, name, contentX, y + 8, GuiRenderer.withAlpha(0xFFFFFFFF, alpha));

		float maxHp = Math.max(1.0f, target.getMaxHealth());
		float hp = Math.max(0.0f, target.getHealth());
		float abs = Math.max(0.0f, target.getAbsorptionAmount());

		float hpRatio = Math.min(1.0f, hp / maxHp);
		float absRatio = Math.min(1.0f, abs / maxHp);
		instance.hpAnim += (hpRatio - instance.hpAnim) * 0.25f;
		instance.trailAnim += (hpRatio - instance.trailAnim) * 0.08f;
		instance.absAnim += (absRatio - instance.absAnim) * 0.25f;

		String hpText = String.format(Locale.ROOT, "%.1f HP", hp + abs);
		if (instance.distanceSetting.getValue() && target != mc.player) {
			double dist = mc.player.distanceTo(target);
			hpText += String.format(Locale.ROOT, "  %.1fm", dist);
		}
		FovardFont.draw(g, hpText, contentX, y + 19, GuiRenderer.withAlpha(0xFFA8C8E8, alpha));

		int barX = contentX;
		int barY = y + 31;
		int barW = (x + cardW - 8) - barX;
		int barH = 5;
		GuiRenderer.drawRoundedBox(g, barX, barY, barW, barH, 2, GuiRenderer.withAlpha(0x111C34, Math.round(210 * instance.openAnim)), 0x00000000);

		int trailW = Math.round(barW * instance.trailAnim);
		if (trailW > 1) {
			GuiRenderer.drawRoundedBox(g, barX, barY, trailW, barH, 2, GuiRenderer.withAlpha(0xFFFF5E88, Math.round(170 * instance.openAnim)), 0x00000000);
		}

		int hpW = Math.round(barW * instance.hpAnim);
		if (hpW > 1) {
			GuiRenderer.drawGradientH(g, barX, barY, hpW, barH,
					GuiRenderer.withAlpha(accent1, alpha),
					GuiRenderer.withAlpha(accent2, alpha));
		}

		int absW = Math.round(barW * instance.absAnim);
		if (absW > 1) {
			g.fill(barX, barY + barH - 2, barX + absW, barY + barH, GuiRenderer.withAlpha(0xFFFFD84A, alpha));
		}

		g.pose().popMatrix();
	}

	private static void drawFallbackAvatar(GuiGraphics g, Minecraft mc, LivingEntity entity, int x, int y, int size, int accent, int alpha) {
		GuiRenderer.drawRoundedBox(g, x, y, size, size, 4,
				GuiRenderer.withAlpha(0x13223E, Math.round(200 * (alpha / 255.0f))),
				GuiRenderer.withAlpha(accent, Math.round(160 * (alpha / 255.0f))));
		String letter = entity.getName().getString().isEmpty() ? "?" : entity.getName().getString().substring(0, 1).toUpperCase();
		GuiRenderer.drawCenteredText(g, null, letter, x + size / 2, y + (size - 7) / 2, GuiRenderer.withAlpha(0xFFFFFFFF, alpha));
	}
}

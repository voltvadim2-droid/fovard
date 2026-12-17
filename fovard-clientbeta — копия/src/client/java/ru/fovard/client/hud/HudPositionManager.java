package ru.fovard.client.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import ru.fovard.client.FovardClient;
import ru.fovard.client.gui.GuiRenderer;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Manages draggable screen positions for all HUD elements.
 */
public final class HudPositionManager {
	public static final String WATERMARK = "watermark";
	public static final String MODULE_LIST = "module_list";
	public static final String COORDS = "coords";
	public static final String ARMOR = "armor";
	public static final String POTIONS = "potions";
	public static final String KEYSTROKES = "keystrokes";
	public static final String COOLDOWNS = "cooldowns";
	public static final String TARGET_HUD = "target_hud";
	public static final String LOW_HP = "low_hp";

	public static class ElementPos {
		public int x;
		public int y;
		public int w;
		public int h;
		public boolean initialized;

		public ElementPos(int x, int y, int w, int h, boolean initialized) {
			this.x = x;
			this.y = y;
			this.w = w;
			this.h = h;
			this.initialized = initialized;
		}
	}

	private static final Map<String, ElementPos> ELEMENTS = new LinkedHashMap<>();
	private static String draggingId = null;
	private static int dragOffsetX = 0;
	private static int dragOffsetY = 0;

	private HudPositionManager() {
	}

	public static Map<String, ElementPos> getElements() {
		return ELEMENTS;
	}

	public static ElementPos getOrCreate(String id, int defaultX, int defaultY, int w, int h) {
		ElementPos pos = ELEMENTS.get(id);
		if (pos == null) {
			pos = new ElementPos(defaultX, defaultY, w, h, true);
			ELEMENTS.put(id, pos);
		} else if (!pos.initialized) {
			pos.x = defaultX;
			pos.y = defaultY;
			pos.w = w;
			pos.h = h;
			pos.initialized = true;
		} else {
			pos.w = w;
			pos.h = h;
		}

		Minecraft mc = Minecraft.getInstance();
		int sw = mc.getWindow().getGuiScaledWidth();
		int sh = mc.getWindow().getGuiScaledHeight();
		pos.x = Math.max(2, Math.min(Math.max(2, sw - pos.w - 2), pos.x));
		pos.y = Math.max(2, Math.min(Math.max(2, sh - pos.h - 2), pos.y));
		return pos;
	}

	public static void setSavedPos(String id, int x, int y) {
		ElementPos pos = ELEMENTS.get(id);
		if (pos == null) {
			ELEMENTS.put(id, new ElementPos(x, y, 40, 16, true));
		} else {
			pos.x = x;
			pos.y = y;
			pos.initialized = true;
		}
	}

	public static boolean isDragging() {
		return draggingId != null;
	}

	public static boolean startDrag(double mouseX, double mouseY) {
		String hit = null;
		for (Map.Entry<String, ElementPos> entry : ELEMENTS.entrySet()) {
			ElementPos p = entry.getValue();
			if (p.initialized && p.w > 0 && p.h > 0
					&& mouseX >= p.x && mouseX <= p.x + p.w
					&& mouseY >= p.y && mouseY <= p.y + p.h) {
				hit = entry.getKey();
			}
		}
		if (hit == null) {
			return false;
		}
		ElementPos p = ELEMENTS.get(hit);
		draggingId = hit;
		dragOffsetX = (int) mouseX - p.x;
		dragOffsetY = (int) mouseY - p.y;
		return true;
	}

	public static void drag(double mouseX, double mouseY, int screenW, int screenH) {
		if (draggingId == null) {
			return;
		}
		ElementPos p = ELEMENTS.get(draggingId);
		if (p == null) {
			draggingId = null;
			return;
		}
		int nx = (int) mouseX - dragOffsetX;
		int ny = (int) mouseY - dragOffsetY;
		p.x = Math.max(2, Math.min(Math.max(2, screenW - p.w - 2), nx));
		p.y = Math.max(2, Math.min(Math.max(2, screenH - p.h - 2), ny));
	}

	public static void stopDrag() {
		if (draggingId != null) {
			draggingId = null;
			FovardClient.getInstance().saveConfig();
		}
	}

	public static void renderDragOutlines(GuiGraphics g, Font font, int mouseX, int mouseY) {
		for (Map.Entry<String, ElementPos> entry : ELEMENTS.entrySet()) {
			ElementPos p = entry.getValue();
			if (!p.initialized || p.w <= 0 || p.h <= 0) {
				continue;
			}
			boolean active = entry.getKey().equals(draggingId);
			boolean hovered = mouseX >= p.x && mouseX <= p.x + p.w && mouseY >= p.y && mouseY <= p.y + p.h;
			if (active || hovered) {
				int border = active ? 0xFF4BE4FF : 0xAA6ED8FF;
				GuiRenderer.drawOutline(g, p.x - 1, p.y - 1, p.w + 2, p.h + 2, border);
			}
		}
	}
}

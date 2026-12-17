package ru.fovard.client.gui;

import ru.fovard.client.util.FovardFont;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * 2D drawing helpers for neon glassmorphic panels, gradients, glow, and animated toggles.
 */
public final class GuiRenderer {
	private GuiRenderer() {
	}

	public static int lerpColor(int c1, int c2, float t) {
		t = Math.max(0.0f, Math.min(1.0f, t));
		int a1 = (c1 >>> 24) & 0xFF, r1 = (c1 >>> 16) & 0xFF, g1 = (c1 >>> 8) & 0xFF, b1 = c1 & 0xFF;
		int a2 = (c2 >>> 24) & 0xFF, r2 = (c2 >>> 16) & 0xFF, g2 = (c2 >>> 8) & 0xFF, b2 = c2 & 0xFF;
		int a = Math.round(a1 + (a2 - a1) * t);
		int r = Math.round(r1 + (r2 - r1) * t);
		int g = Math.round(g1 + (g2 - g1) * t);
		int b = Math.round(b1 + (b2 - b1) * t);
		return (a << 24) | (r << 16) | (g << 8) | b;
	}

	public static int withAlpha(int color, int alpha) {
		return ((alpha & 0xFF) << 24) | (color & 0x00FFFFFF);
	}

	/**
	 * Returns an animated theme color based on time and spatial offset.
	 */
	public static int getThemeColor(String theme, int indexOffset) {
		double time = (System.currentTimeMillis() % 60000L) / 1000.0;
		float wave = (float) (0.5 + 0.5 * Math.sin(time * 2.4 + indexOffset * 0.45));
		return switch (theme.toLowerCase()) {
			case "aurora" -> lerpColor(0xFF39F2C6, 0xFF6E6BFF, wave);
			case "astolfo" -> {
				float hue = (float) (((time * 0.25 + indexOffset * 0.05) % 1.0 + 1.0) % 1.0);
				yield 0xFF000000 | (java.awt.Color.HSBtoRGB(hue, 0.58f, 1.0f) & 0x00FFFFFF);
			}
			case "pulse" -> lerpColor(0xFFFF4EC6, 0xFF3CE2FF, wave);
			default -> lerpColor(0xFF3CE2FF, 0xFF9E62FF, wave); // Neon
		};
	}

	public static void drawGradientH(GuiGraphics g, int x, int y, int w, int h, int leftColor, int rightColor) {
		if (w <= 0 || h <= 0) {
			return;
		}
		int steps = Math.max(1, Math.min(w, 24));
		float stepW = (float) w / steps;
		for (int i = 0; i < steps; i++) {
			int sx = x + Math.round(i * stepW);
			int ex = (i == steps - 1) ? (x + w) : (x + Math.round((i + 1) * stepW));
			float t = steps == 1 ? 0.0f : (float) i / (steps - 1);
			g.fill(sx, y, ex, y + h, lerpColor(leftColor, rightColor, t));
		}
	}

	public static void drawGlowBox(GuiGraphics g, int x, int y, int w, int h, int radius, int glowColor) {
		drawRoundedBox(g, x - 3, y - 3, w + 6, h + 6, radius + 3, withAlpha(glowColor, 18), 0x00000000);
		drawRoundedBox(g, x - 2, y - 2, w + 4, h + 4, radius + 2, withAlpha(glowColor, 32), 0x00000000);
		drawRoundedBox(g, x - 1, y - 1, w + 2, h + 2, radius + 1, withAlpha(glowColor, 48), 0x00000000);
	}

	/**
	 * Draws a rounded-corner box with fill and 1px outline using clipped corner pixels.
	 */
	public static void drawRoundedBox(GuiGraphics g, int x, int y, int w, int h, int radius, int fillColor, int borderColor) {
		if (w <= 2 || h <= 2) {
			return;
		}
		int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
		if (r == 0) {
			g.fill(x, y, x + w, y + h, fillColor);
			drawOutline(g, x, y, w, h, borderColor);
			return;
		}

		g.fill(x + r, y, x + w - r, y + h, fillColor);
		g.fill(x, y + r, x + r, y + h - r, fillColor);
		g.fill(x + w - r, y + r, x + w, y + h - r, fillColor);

		for (int i = 1; i < r; i++) {
			int inset = r - i;
			g.fill(x + inset, y + i, x + r, y + i + 1, fillColor);
			g.fill(x + w - r, y + i, x + w - inset, y + i + 1, fillColor);
			g.fill(x + inset, y + h - i - 1, x + r, y + h - i, fillColor);
			g.fill(x + w - r, y + h - i - 1, x + w - inset, y + h - i, fillColor);
		}

		if ((borderColor >>> 24) == 0) {
			return;
		}

		g.fill(x + r, y, x + w - r, y + 1, borderColor);
		g.fill(x + r, y + h - 1, x + w - r, y + h, borderColor);
		g.fill(x, y + r, x + 1, y + h - r, borderColor);
		g.fill(x + w - 1, y + r, x + w, y + h - r, borderColor);

		for (int i = 0; i < r; i++) {
			int cx = r - i;
			int cy = i;
			g.fill(x + cx - 1, y + cy, x + cx, y + cy + 1, borderColor);
			g.fill(x + w - cx, y + cy, x + w - cx + 1, y + cy + 1, borderColor);
			g.fill(x + cx - 1, y + h - cy - 1, x + cx, y + h - cy, borderColor);
			g.fill(x + w - cx, y + h - cy - 1, x + w - cx + 1, y + h - cy, borderColor);
		}
	}

	public static void drawOutline(GuiGraphics g, int x, int y, int w, int h, int color) {
		g.fill(x, y, x + w, y + 1, color);
		g.fill(x, y + h - 1, x + w, y + h, color);
		g.fill(x, y, x + 1, y + h, color);
		g.fill(x + w - 1, y, x + w, y + h, color);
	}

	public static void drawToggleSwitch(GuiGraphics g, int x, int y, int w, int h, boolean enabled) {
		drawToggleSwitch(g, x, y, w, h, enabled ? 1.0f : 0.0f);
	}

	/**
	 * Draws a smoothly animated neon pill toggle switch (progress 0.0f = OFF, 1.0f = ON).
	 */
	public static void drawToggleSwitch(GuiGraphics g, int x, int y, int w, int h, float progress) {
		float p = Math.max(0.0f, Math.min(1.0f, progress));
		if (p > 0.05f) {
			drawRoundedBox(g, x - 1, y - 1, w + 2, h + 2, h / 2 + 1, withAlpha(0xFF38D8FF, Math.round(52 * p)), 0x00000000);
		}
		int bgFill = lerpColor(0x88131D34, 0xFF28C8FF, p);
		int bgBorder = lerpColor(0x66405D80, 0xFF66E4FF, p);
		drawRoundedBox(g, x, y, w, h, h / 2, bgFill, bgBorder);
		if (p > 0.1f) {
			g.fill(x + w / 2, y + 1, x + w - 3, y + h - 1, withAlpha(0xFF9A5BFF, Math.round(200 * p)));
		}

		int knobSize = h - 4;
		int minX = x + 2;
		int maxX = x + w - knobSize - 2;
		int knobX = Math.round(minX + (maxX - minX) * p);
		int knobY = y + 2;
		int knobFill = lerpColor(0xFF4C6485, 0xFFE8FAFF, p);
		int knobBorder = lerpColor(0xFF6985AB, 0xFFFFFFFF, p);
		drawRoundedBox(g, knobX, knobY, knobSize, knobSize, knobSize / 2, knobFill, knobBorder);
	}

	public static void drawRadioDot(GuiGraphics g, int cx, int cy, int r, boolean active) {
		int size = r * 2;
		if (active) {
			drawRoundedBox(g, cx - r - 1, cy - r - 1, size + 2, size + 2, r + 1, 0x4436D8FF, 0x00000000);
			drawRoundedBox(g, cx - r, cy - r, size, size, r, 0x5522B8FF, 0xFF4BE4FF);
			g.fill(cx - 1, cy - 1, cx + 1, cy + 1, 0xFFFFFFFF);
		} else {
			drawRoundedBox(g, cx - r, cy - r, size, size, r, 0x220D1629, 0xAA6A87A8);
		}
	}

	public static void drawCenteredText(GuiGraphics g, Font font, String text, int centerX, int y, int color) {
		FovardFont.drawCentered(g, text, centerX, y, color);
	}

	public static boolean isHovered(double mouseX, double mouseY, int x, int y, int w, int h) {
		return mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
	}
}

package ru.fovard.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import ru.fovard.FovardMod;

import java.util.List;

/** Единый шрифт меню и оверлеев (Fira Sans, есть кириллица). Отключается через setEnabled(false). */
public final class FovardFont {
	private static final Style STYLE = Style.EMPTY.withFont(new FontDescription.Resource(FovardMod.id("main")));
	private static boolean enabled = true;

	private FovardFont() {
	}

	public static void setEnabled(boolean value) {
		enabled = value;
	}

	public static boolean isEnabled() {
		return enabled;
	}

	public static Component text(String s) {
		Component c = Component.literal(s);
		return enabled ? c.copy().withStyle(STYLE) : c;
	}

	public static int width(String s) {
		return Minecraft.getInstance().font.width(text(s));
	}

	public static void draw(GuiGraphics g, String s, int x, int y, int color) {
		g.drawString(Minecraft.getInstance().font, text(s), x, y, color, false);
	}

	public static void drawCentered(GuiGraphics g, String s, int centerX, int y, int color) {
		draw(g, s, centerX - width(s) / 2, y, color);
	}

	/** Обрезка строки по ширине (замена Font.plainSubstrByWidth). */
	public static String substrByWidth(String s, int maxWidth) {
		if (width(s) <= maxWidth) {
			return s;
		}
		int end = s.length();
		while (end > 0 && width(s.substring(0, end)) > maxWidth) {
			end--;
		}
		return s.substring(0, end);
	}

	public static List<FormattedCharSequence> split(String s, int maxWidth) {
		return Minecraft.getInstance().font.split(text(s), maxWidth);
	}
}

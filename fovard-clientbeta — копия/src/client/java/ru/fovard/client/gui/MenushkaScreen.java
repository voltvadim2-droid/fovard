package ru.fovard.client.gui;

import ru.fovard.client.util.FovardFont;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;
import ru.fovard.FovardMod;
import ru.fovard.client.FovardClient;
import ru.fovard.client.module.Category;
import ru.fovard.client.module.Module;
import ru.fovard.client.module.impl.misc.ClientSoundsModule;
import ru.fovard.client.module.impl.pvp.ItemSwapModule;
import ru.fovard.client.module.impl.visuals.HudModule;
import ru.fovard.client.setting.BindToggleSetting;
import ru.fovard.client.setting.BooleanSetting;
import ru.fovard.client.setting.KeybindSetting;
import ru.fovard.client.setting.ModeSetting;
import ru.fovard.client.setting.NumberSetting;
import ru.fovard.client.setting.Setting;
import ru.fovard.client.setting.StringSetting;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ClickGUI screen ("Менюшка") for fovard client (fc).
 */
public class MenushkaScreen extends Screen {
	private static final Identifier MENU_BG = FovardMod.id("textures/gui/menushka.png");

	private static final int WIN_W = 440;
	private static final int WIN_H = 275;
	private static final int TOP_BAR_H = 42;

	private int winX;
	private int winY;
	private boolean initializedPos = false;

	private Category activeCategory = Category.PVP;
	private Module selectedModule;

	private boolean draggingWindow = false;
	private int dragOffsetX;
	private int dragOffsetY;

	private NumberSetting draggingSlider = null;
	private int sliderBarX;
	private int sliderBarW;

	private Setting listeningBind = null;
	private StringSetting editingText = null;

	private long openedAtMs = 0L;
	private double leftScroll = 0.0;
	private double rightScroll = 0.0;
	private final Map<Module, Float> toggleAnims = new HashMap<>();

	public MenushkaScreen() {
		super(Component.literal("Менюшка"));
	}

	@Override
	protected void init() {
		if (!initializedPos) {
			winX = (this.width - WIN_W) / 2;
			winY = (this.height - WIN_H) / 2;
			initializedPos = true;
		} else {
			winX = Math.max(8, Math.min(this.width - WIN_W - 8, winX));
			winY = Math.max(8, Math.min(this.height - WIN_H - 8, winY));
		}
		openedAtMs = System.currentTimeMillis();
		ensureSelectedModule();
	}

	private void ensureSelectedModule() {
		List<Module> modules = FovardClient.getInstance().getModuleManager().getByCategory(activeCategory);
		if (modules.isEmpty()) {
			selectedModule = null;
		} else if (selectedModule == null || selectedModule.getCategory() != activeCategory) {
			selectedModule = modules.get(0);
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void onClose() {
		FovardClient.getInstance().saveConfig();
		super.onClose();
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		long elapsed = System.currentTimeMillis() - openedAtMs;
		float openT = Math.min(1.0f, elapsed / 160.0f);
		float eased = 1.0f - (float) Math.pow(1.0f - openT, 3);
		float scale = 0.90f + 0.10f * eased;

		// Subtle dark backdrop behind the floating window
		g.fill(0, 0, this.width, this.height, GuiRenderer.withAlpha(0x04060E, Math.round(95 * eased)));

		float cx = winX + WIN_W / 2.0f;
		float cy = winY + WIN_H / 2.0f;
		g.pose().pushMatrix();
		g.pose().translate(cx, cy);
		g.pose().scale(scale, scale);
		g.pose().translate(-cx, -cy);

		// Outer neon aura
		int themeAccent = GuiRenderer.getThemeColor(HudModule.getTheme(), 0);
		GuiRenderer.drawGlowBox(g, winX, winY, WIN_W, WIN_H, 8, GuiRenderer.withAlpha(themeAccent, Math.round(110 * eased)));

		// Main background texture ("Менюшка")
		g.blit(RenderPipelines.GUI_TEXTURED, MENU_BG, winX, winY, 0.0f, 0.0f, WIN_W, WIN_H, WIN_W, WIN_H);

		// Subtle glass tint + outer frame
		GuiRenderer.drawRoundedBox(g, winX, winY, WIN_W, WIN_H, 8, 0x26050B18, GuiRenderer.withAlpha(themeAccent, 210));

		renderTabs(g, mouseX, mouseY);
		renderBody(g, mouseX, mouseY);

		g.pose().popMatrix();

		super.render(g, mouseX, mouseY, partialTick);
	}

	private void renderTabs(GuiGraphics g, int mouseX, int mouseY) {
		Category[] categories = Category.values();
		int tabW = 84;
		int tabH = 22;
		int gap = 22;
		int totalW = categories.length * tabW + (categories.length - 1) * gap;
		int startX = winX + (WIN_W - totalW) / 2;
		int tabY = winY + 11;

		for (int i = 0; i < categories.length; i++) {
			Category cat = categories[i];
			int tx = startX + i * (tabW + gap);
			boolean active = cat == activeCategory;
			boolean hovered = GuiRenderer.isHovered(mouseX, mouseY, tx, tabY, tabW, tabH);

			int fill = active ? 0x66163C68 : (hovered ? 0x44122542 : 0x330B1426);
			int border = active ? 0xFF44E2FF : (hovered ? 0x995296CC : 0x55405B7D);
			if (active) {
				GuiRenderer.drawRoundedBox(g, tx - 1, tabY - 1, tabW + 2, tabH + 2, 6, 0x263CE0FF, 0x00000000);
			}
			GuiRenderer.drawRoundedBox(g, tx, tabY, tabW, tabH, 5, fill, border);
			int textColor = active ? 0xFFFFFFFF : (hovered ? 0xFFD0E6FF : 0xFF91A8C6);
			GuiRenderer.drawCenteredText(g, null, cat.getTitle(), tx + tabW / 2, tabY + 7, textColor);
		}
	}

	private void renderBody(GuiGraphics g, int mouseX, int mouseY) {
		List<Module> modules = FovardClient.getInstance().getModuleManager().getByCategory(activeCategory);
		if (modules.isEmpty()) {
			int boxX = winX + 18;
			int boxY = winY + TOP_BAR_H + 6;
			int boxW = WIN_W - 36;
			int boxH = WIN_H - TOP_BAR_H - 20;
			GuiRenderer.drawRoundedBox(g, boxX, boxY, boxW, boxH, 8, 0x440A1226, 0x664A72A8);
			GuiRenderer.drawCenteredText(g, this.font,
					activeCategory.getTitle() + " — раздел в разработке",
					boxX + boxW / 2, boxY + boxH / 2 - 10, 0xFFD4E8FF);
			GuiRenderer.drawCenteredText(g, this.font,
					"Функции этого блока скоро появятся в fovard client (fc)",
					boxX + boxW / 2, boxY + boxH / 2 + 6, 0xFF8AA4C8);
			return;
		}

		// Left column: module list with smooth toggle & scrolling
		int leftX = winX + 16;
		int leftY = winY + TOP_BAR_H + 8;
		int leftW = 166;
		int leftH = WIN_H - TOP_BAR_H - 22;
		int cardH = 31;
		int cardGap = 8;
		int totalLeftH = modules.size() * cardH + Math.max(0, modules.size() - 1) * cardGap;
		leftScroll = Math.max(0.0, Math.min(Math.max(0, totalLeftH - leftH), leftScroll));

		g.enableScissor(leftX - 2, leftY - 2, leftX + leftW + 2, leftY + leftH + 2);
		for (int i = 0; i < modules.size(); i++) {
			Module mod = modules.get(i);
			int cy = (int) Math.round(leftY + i * (cardH + cardGap) - leftScroll);
			if (cy + cardH < leftY - 4 || cy > leftY + leftH + 4) {
				continue;
			}
			boolean selected = mod == selectedModule;
			boolean hovered = GuiRenderer.isHovered(mouseX, mouseY, leftX, cy, leftW, cardH)
					&& GuiRenderer.isHovered(mouseX, mouseY, leftX, leftY, leftW, leftH);

			int fill = selected ? 0x5A13284A : (hovered ? 0x44101C36 : 0x330B1428);
			int border = selected ? 0xCC48D8FF : (hovered ? 0x885684B8 : 0x553A5272);
			if (selected) {
				GuiRenderer.drawRoundedBox(g, leftX - 1, cy - 1, leftW + 2, cardH + 2, 7, 0x2236C8FF, 0x00000000);
			}
			GuiRenderer.drawRoundedBox(g, leftX, cy, leftW, cardH, 6, fill, border);

			int nameColor = mod.isEnabled() ? 0xFFFFFFFF : 0xFFB8CCE4;
			FovardFont.draw(g, mod.getName(), leftX + 12, cy + 11, nameColor);

			float curAnim = toggleAnims.getOrDefault(mod, mod.isEnabled() ? 1.0f : 0.0f);
			float targetAnim = mod.isEnabled() ? 1.0f : 0.0f;
			curAnim += (targetAnim - curAnim) * 0.25f;
			toggleAnims.put(mod, curAnim);

			int switchW = 30;
			int switchH = 14;
			int switchX = leftX + leftW - switchW - 10;
			int switchY = cy + (cardH - switchH) / 2;
			GuiRenderer.drawToggleSwitch(g, switchX, switchY, switchW, switchH, curAnim);
		}
		g.disableScissor();

		// Right column: selected module settings card
		if (selectedModule != null) {
			int rightX = winX + 198;
			int rightY = winY + TOP_BAR_H + 8;
			int rightW = WIN_W - 198 - 16;
			int rightH = WIN_H - TOP_BAR_H - 22;

			GuiRenderer.drawRoundedBox(g, rightX, rightY, rightW, rightH, 8, 0x44091124, 0xAA6874D8);

			// Header: module title + animated toggle switch
			FovardFont.draw(g, selectedModule.getName(), rightX + 14, rightY + 12, 0xFFFFFFFF);
			float headAnim = toggleAnims.getOrDefault(selectedModule, selectedModule.isEnabled() ? 1.0f : 0.0f);
			GuiRenderer.drawToggleSwitch(g, rightX + rightW - 44, rightY + 9, 30, 14, headAnim);

			if (selectedModule instanceof ItemSwapModule itemSwap) {
				renderItemSwapSettings(g, itemSwap, rightX, rightY, rightW, rightH, mouseX, mouseY);
			} else {
				renderGenericSettings(g, selectedModule, rightX, rightY, rightW, rightH, mouseX, mouseY);
			}
		}
	}

	private void renderItemSwapSettings(GuiGraphics g, ItemSwapModule mod, int rx, int ry, int rw, int rh, int mouseX, int mouseY) {
		int curY = ry + 34;

		// Bind: [R]
		KeybindSetting bind = mod.getBindSetting();
		FovardFont.draw(g, "Bind:", rx + 14, curY + 3, 0xFFBFD4EE);
		String bindLabel = listeningBind == bind ? "[...]" : "[" + bind.getKeyName() + "]";
		int bindBoxX = rx + 46;
		int bindBoxW = Math.max(28, FovardFont.width(bindLabel) + 10);
		boolean bindHover = GuiRenderer.isHovered(mouseX, mouseY, bindBoxX, curY, bindBoxW, 14);
		GuiRenderer.drawRoundedBox(g, bindBoxX, curY, bindBoxW, 14, 3,
				listeningBind == bind ? 0x662488CC : (bindHover ? 0x441B355B : 0x330E1A30),
				listeningBind == bind ? 0xFF56E6FF : 0x88488AB8);
		GuiRenderer.drawCenteredText(g, null, bindLabel, bindBoxX + bindBoxW / 2, curY + 3, 0xFF8BE8FF);
		curY += 20;

		// Mode: Inv / ● Hotbar
		int swapRows = renderInlineModeRow(g, mod.getModeSetting(), rx + 14, curY, rx + rw - 14, mouseX, mouseY);
		curY += swapRows * MODE_ROW_STEP + 6;

		// Delay: 50ms + slider
		NumberSetting delay = mod.getDelaySetting();
		FovardFont.draw(g, "Delay: " + delay.getIntValue() + delay.getSuffix(), rx + 14, curY, 0xFFBFD4EE);
		curY += 13;

		sliderBarX = rx + 14;
		sliderBarW = rw - 28;
		int barY = curY + 4;
		GuiRenderer.drawRoundedBox(g, sliderBarX, barY, sliderBarW, 4, 2, 0x9912203A, 0x663A557A);
		double ratio = (delay.getValue() - delay.getMin()) / (delay.getMax() - delay.getMin());
		int fillW = (int) Math.round(sliderBarW * ratio);
		if (fillW > 1) {
			GuiRenderer.drawRoundedBox(g, sliderBarX, barY, fillW, 4, 2, 0xFF5B6CFF, 0xFF39D8FF);
		}
		int thumbX = sliderBarX + fillW;
		GuiRenderer.drawRadioDot(g, thumbX, barY + 2, 4, true);

		FovardFont.draw(g, (int) delay.getMin() + delay.getSuffix(), sliderBarX, curY + 11, 0xFF89A2C4);
		String maxStr = (int) delay.getMax() + delay.getSuffix();
		FovardFont.draw(g, maxStr, sliderBarX + sliderBarW - FovardFont.width(maxStr), curY + 11, 0xFF89A2C4);
		curY += 25;

		// "с" selector
		renderSegmentedRow(g, "с", mod.getFromSetting(), rx + 14, curY, rw - 28, mouseX, mouseY);
		curY += 32;

		// "на" selector
		renderSegmentedRow(g, "на", mod.getToSetting(), rx + 14, curY, rw - 28, mouseX, mouseY);
		curY += 30;

		// Optional Custom item input row when Custom is active
		StringSetting custom = mod.getCustomItemSetting();
		if (custom.isVisible()) {
			int boxW = rw - 78;
			boolean activeEdit = editingText == custom;
			String val = custom.getValue();
			String display = val.isEmpty() ? "id или имя..." : val;
			if (FovardFont.width(display) > boxW - 10) {
				display = FovardFont.substrByWidth(display, boxW - 16) + "..";
			}
			GuiRenderer.drawRoundedBox(g, rx + 14, curY, boxW, 15, 3,
					activeEdit ? 0x6616385E : 0x440D192E,
					activeEdit ? 0xFF4BE4FF : 0x775278A8);
			FovardFont.draw(g, display + (activeEdit ? "_" : ""), rx + 18, curY + 4,
					val.isEmpty() ? 0xFF7B93B2 : 0xFFE5F4FF);

			int handBtnX = rx + 14 + boxW + 4;
			int handBtnW = 46;
			boolean handHover = GuiRenderer.isHovered(mouseX, mouseY, handBtnX, curY, handBtnW, 15);
			GuiRenderer.drawRoundedBox(g, handBtnX, curY, handBtnW, 15, 3,
					handHover ? 0x661A466E : 0x44122642, 0xAA48B8E8);
			GuiRenderer.drawCenteredText(g, null, "Из руки", handBtnX + handBtnW / 2, curY + 4, 0xFFDDF4FF);
		}
	}

	private void renderSegmentedRow(GuiGraphics g, String label, ModeSetting setting, int x, int y, int w, int mouseX, int mouseY) {
		FovardFont.draw(g, label, x, y, 0xFF6CD6FF);
		int boxY = y + 10;
		int boxH = 18;
		GuiRenderer.drawRoundedBox(g, x, boxY, w, boxH, 4, 0x330C162C, 0x774C74A8);

		List<String> modes = setting.getModes();
		int segW = w / modes.size();
		for (int i = 0; i < modes.size(); i++) {
			String m = modes.get(i);
			int sx = x + i * segW;
			int sw = (i == modes.size() - 1) ? (x + w - sx) : segW;
			boolean active = setting.is(m);
			boolean hover = GuiRenderer.isHovered(mouseX, mouseY, sx, boxY, sw, boxH);
			if (active) {
				GuiRenderer.drawRoundedBox(g, sx, boxY, sw, boxH, 4, 0x5518406E, 0xFF4BE2FF);
			} else if (hover) {
				GuiRenderer.drawRoundedBox(g, sx, boxY, sw, boxH, 4, 0x33162D4E, 0x554C74A8);
			}
			int color = active ? 0xFFFFFFFF : 0xFF9FB6D4;
			GuiRenderer.drawCenteredText(g, null, m, sx + sw / 2, boxY + 5, color);
		}
	}

	private void renderGenericSettings(GuiGraphics g, Module mod, int rx, int ry, int rw, int rh, int mouseX, int mouseY) {
		ModeSetting bottomMode = null;
		int totalH = 0;
		for (Setting setting : mod.getSettings()) {
			if (!setting.isVisible()) continue;
			if (setting instanceof ModeSetting && setting.getName().equals("Mode")) {
				bottomMode = (ModeSetting) setting;
			} else if (setting instanceof ModeSetting generic) {
				totalH += modeRowHeight(generic, rx + 14, rx + rw - 14);
			} else if (setting instanceof BindToggleSetting) {
				totalH += 25;
			} else if (setting instanceof NumberSetting) {
				totalH += 36;
			} else {
				totalH += 22;
			}
		}

		int bottomRows = bottomMode != null ? layoutModeRow(bottomMode, rx + 24, rx + rw - 14).rows : 0;
		int viewTop = ry + 32;
		int viewBottom = bottomMode != null ? (ry + rh - 12 - bottomRows * MODE_ROW_STEP) : (ry + rh - 6);
		int viewH = Math.max(10, viewBottom - viewTop);
		rightScroll = Math.max(0.0, Math.min(Math.max(0, totalH - viewH), rightScroll));

		int curY = (int) Math.round(ry + 36 - rightScroll);
		boolean hasVisibleSettings = false;

		g.enableScissor(rx + 4, viewTop, rx + rw - 4, viewBottom);
		for (Setting setting : mod.getSettings()) {
			if (!setting.isVisible()) {
				continue;
			}
			hasVisibleSettings = true;
			if (setting instanceof BindToggleSetting bt) {
				boolean rowHover = GuiRenderer.isHovered(mouseX, mouseY, rx + 10, curY - 2, rw - 78, 18);
				GuiRenderer.drawRadioDot(g, rx + 18, curY + 7, 4, bt.isEnabled());
				int textColor = bt.isEnabled() ? 0xFFFFFFFF : (rowHover ? 0xFFD8EBFF : 0xFFBDD2EC);
				FovardFont.draw(g, bt.getName(), rx + 29, curY + 3, textColor);

				String btnText = listeningBind == bt
						? "..."
						: (bt.isBound() ? "key: [" + bt.getKeyName() + "]" : "key");
				int btnW = 58;
				int btnX = rx + rw - btnW - 12;
				boolean btnHover = GuiRenderer.isHovered(mouseX, mouseY, btnX, curY - 1, btnW, 16);
				GuiRenderer.drawRoundedBox(g, btnX, curY - 1, btnW, 16, 4,
						listeningBind == bt ? 0x662272AA : (btnHover ? 0x55193458 : 0x33102038),
						listeningBind == bt ? 0xFF55E8FF : (bt.isBound() ? 0xAA4BB8E8 : 0x774C74A8));
				GuiRenderer.drawCenteredText(g, null, btnText, btnX + btnW / 2, curY + 3,
						bt.isBound() || listeningBind == bt ? 0xFFE8FAFF : 0xFF9CB5D6);
				curY += 25;
			} else if (setting instanceof ModeSetting modeSetting && setting.getName().equals("Mode")) {
				bottomMode = modeSetting;
			} else if (setting instanceof ModeSetting modeSetting) {
				int rows = renderInlineModeRow(g, modeSetting, rx + 14, curY, rx + rw - 14, mouseX, mouseY);
				curY += rows * MODE_ROW_STEP + 8;
			} else if (setting instanceof KeybindSetting keySetting) {
				FovardFont.draw(g, keySetting.getName() + ":", rx + 14, curY + 3, 0xFFBFD4EE);
				String label = listeningBind == keySetting ? "[...]" : "[" + keySetting.getKeyName() + "]";
				int boxX = rx + 14 + FovardFont.width(keySetting.getName() + ": ") + 4;
				int boxW = Math.max(32, FovardFont.width(label) + 10);
				boolean hover = GuiRenderer.isHovered(mouseX, mouseY, boxX, curY, boxW, 14);
				GuiRenderer.drawRoundedBox(g, boxX, curY, boxW, 14, 3,
						listeningBind == keySetting ? 0x662488CC : (hover ? 0x441B355B : 0x330E1A30),
						listeningBind == keySetting ? 0xFF56E6FF : 0x88488AB8);
				GuiRenderer.drawCenteredText(g, null, label, boxX + boxW / 2, curY + 3, 0xFF8BE8FF);
				curY += 22;
			} else if (setting instanceof NumberSetting numSetting) {
				renderSliderRow(g, numSetting, rx + 14, curY, rw - 28);
				curY += 36;
			} else if (setting instanceof BooleanSetting boolSetting) {
				boolean hover = GuiRenderer.isHovered(mouseX, mouseY, rx + 10, curY - 2, rw - 24, 18);
				GuiRenderer.drawRadioDot(g, rx + 18, curY + 7, 4, boolSetting.getValue());
				FovardFont.draw(g, boolSetting.getName(), rx + 29, curY + 3,
						boolSetting.getValue() ? 0xFFFFFFFF : (hover ? 0xFFD8EBFF : 0xFFBDD2EC));
				curY += 22;
			} else if (setting instanceof StringSetting strSetting) {
				FovardFont.draw(g, strSetting.getName() + ":", rx + 14, curY + 3, 0xFFBFD4EE);
				int boxX = rx + 14 + FovardFont.width(strSetting.getName() + ": ") + 4;
				int boxW = rw - (boxX - rx) - 14;
				boolean activeEdit = editingText == strSetting;
				String val = strSetting.getValue();
				String display = val.isEmpty() ? "..." : val;
				if (FovardFont.width(display) > boxW - 10) {
					display = FovardFont.substrByWidth(display, boxW - 14) + "..";
				}
				GuiRenderer.drawRoundedBox(g, boxX, curY, boxW, 15, 3,
						activeEdit ? 0x6616385E : 0x440D192E,
						activeEdit ? 0xFF4BE4FF : 0x775278A8);
				FovardFont.draw(g, display + (activeEdit ? "_" : ""), boxX + 4, curY + 4, 0xFFE5F4FF);
				curY += 22;
			}
		}

		if (!hasVisibleSettings) {
			List<net.minecraft.util.FormattedCharSequence> lines = FovardFont.split(mod.getDescription(), rw - 28);
			int descY = ry + 42;
			for (var line : lines) {
				g.drawString(this.font, line, rx + 14, descY, 0xFF9CB4D4, false);
				descY += 12;
			}
		}
		g.disableScissor();

		if (bottomMode != null) {
			renderInlineModeRow(g, bottomMode, rx + 24, ry + rh - 8 - bottomRows * MODE_ROW_STEP, rx + rw - 14, mouseX, mouseY);
		}
	}

	private void renderSliderRow(GuiGraphics g, NumberSetting num, int x, int y, int w) {
		String valStr = formatNumber(num.getValue(), num.getStep()) + num.getSuffix();
		FovardFont.draw(g, num.getName() + ": " + valStr, x, y, 0xFFBFD4EE);

		int barY = y + 15;
		GuiRenderer.drawRoundedBox(g, x, barY, w, 4, 2, 0x9912203A, 0x663A557A);
		double ratio = (num.getValue() - num.getMin()) / (num.getMax() - num.getMin());
		int fillW = (int) Math.round(w * ratio);
		if (fillW > 1) {
			GuiRenderer.drawRoundedBox(g, x, barY, fillW, 4, 2, 0xFF5B6CFF, 0xFF39D8FF);
		}
		GuiRenderer.drawRadioDot(g, x + fillW, barY + 2, 4, true);

		String minStr = formatNumber(num.getMin(), num.getStep()) + num.getSuffix();
		String maxStr = formatNumber(num.getMax(), num.getStep()) + num.getSuffix();
		FovardFont.draw(g, minStr, x, y + 22, 0xFF89A2C4);
		FovardFont.draw(g, maxStr, x + w - FovardFont.width(maxStr), y + 22, 0xFF89A2C4);
	}

	private String formatNumber(double value, double step) {
		if (step >= 1.0 && Math.abs(value - Math.rint(value)) < 1e-6) {
			return Integer.toString((int) Math.round(value));
		}
		return String.format(java.util.Locale.ROOT, "%.2f", value).replaceAll("0+$", "").replaceAll("\\.$", "");
	}

	private static final int MODE_ROW_STEP = 14;

	private static final class ModeItem {
		final String name;
		final int x;
		final int row;
		final int textW;
		final boolean active;
		boolean separatorAfter = true;

		ModeItem(String name, int x, int row, int textW, boolean active) {
			this.name = name;
			this.x = x;
			this.row = row;
			this.textW = textW;
			this.active = active;
		}
	}

	private static final class ModeLayout {
		final List<ModeItem> items = new java.util.ArrayList<>();
		int rows = 1;
	}

	/** Раскладка вариантов режима с переносом на новые строки, если не влезают до rightEdge. */
	private ModeLayout layoutModeRow(ModeSetting mode, int x, int rightEdge) {
		ModeLayout layout = new ModeLayout();
		int startX = x + FovardFont.width(mode.getName() + ":") + 8;
		int sepW = FovardFont.width(" / ");
		int curX = startX;
		int row = 0;
		ModeItem prev = null;
		List<String> modes = mode.getModes();
		for (String m : modes) {
			boolean active = mode.is(m);
			int textW = FovardFont.width(m);
			int itemW = textW + (active ? 11 : 0);
			if (curX > startX && curX + itemW > rightEdge) {
				row++;
				curX = startX;
				if (prev != null) {
					prev.separatorAfter = false;
				}
			}
			ModeItem item = new ModeItem(m, curX, row, textW, active);
			layout.items.add(item);
			prev = item;
			curX += itemW + sepW;
		}
		if (prev != null) {
			prev.separatorAfter = false;
		}
		layout.rows = row + 1;
		return layout;
	}

	private int modeRowHeight(ModeSetting mode, int x, int rightEdge) {
		return layoutModeRow(mode, x, rightEdge).rows * MODE_ROW_STEP + 8;
	}

	/** Рисует строку режимов; возвращает количество строк. */
	private int renderInlineModeRow(GuiGraphics g, ModeSetting mode, int x, int y, int rightEdge, int mouseX, int mouseY) {
		ModeLayout layout = layoutModeRow(mode, x, rightEdge);
		FovardFont.draw(g, mode.getName() + ":", x, y + 3, 0xFFBFD4EE);
		int sepW = FovardFont.width(" / ");
		for (ModeItem item : layout.items) {
			int iy = y + item.row * MODE_ROW_STEP;
			int tx = item.x;
			if (item.active) {
				GuiRenderer.drawRadioDot(g, tx + 4, iy + 7, 3, true);
				tx += 11;
			}
			boolean hover = GuiRenderer.isHovered(mouseX, mouseY, tx - 2, iy, item.textW + 4, MODE_ROW_STEP);
			FovardFont.draw(g, item.name, tx, iy + 3,
					item.active ? 0xFFFFFFFF : (hover ? 0xFFD0E8FF : 0xFF95AECB));
			if (item.separatorAfter) {
				FovardFont.draw(g, " / ", tx + item.textW, iy + 3, 0xFF6B85A8);
			}
		}
		return layout.rows;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
		double mouseX = event.x();
		double mouseY = event.y();
		int button = event.button();

		if (button != 0 && button != 1) {
			return super.mouseClicked(event, doubled);
		}

		// Cancel text focus if clicking elsewhere
		editingText = null;

		// Top bar tab clicks or window drag
		Category[] categories = Category.values();
		int tabW = 84;
		int tabH = 22;
		int gap = 22;
		int totalW = categories.length * tabW + (categories.length - 1) * gap;
		int startX = winX + (WIN_W - totalW) / 2;
		int tabY = winY + 11;

		for (int i = 0; i < categories.length; i++) {
			int tx = startX + i * (tabW + gap);
			if (GuiRenderer.isHovered(mouseX, mouseY, tx, tabY, tabW, tabH)) {
				activeCategory = categories[i];
				listeningBind = null;
				leftScroll = 0.0;
				rightScroll = 0.0;
				ensureSelectedModule();
				return true;
			}
		}

		if (GuiRenderer.isHovered(mouseX, mouseY, winX, winY, WIN_W, TOP_BAR_H) && button == 0) {
			draggingWindow = true;
			dragOffsetX = (int) mouseX - winX;
			dragOffsetY = (int) mouseY - winY;
			return true;
		}

		List<Module> modules = FovardClient.getInstance().getModuleManager().getByCategory(activeCategory);
		if (modules.isEmpty()) {
			return super.mouseClicked(event, doubled);
		}

		// Left column module clicks
		int leftX = winX + 16;
		int leftY = winY + TOP_BAR_H + 8;
		int leftW = 166;
		int leftH = WIN_H - TOP_BAR_H - 22;
		int cardH = 31;
		int cardGap = 8;

		if (GuiRenderer.isHovered(mouseX, mouseY, leftX, leftY, leftW, leftH)) {
			for (int i = 0; i < modules.size(); i++) {
				Module mod = modules.get(i);
				int cy = (int) Math.round(leftY + i * (cardH + cardGap) - leftScroll);
				if (GuiRenderer.isHovered(mouseX, mouseY, leftX, cy, leftW, cardH)) {
					int switchW = 30;
					int switchH = 14;
					int switchX = leftX + leftW - switchW - 10;
					int switchY = cy + (cardH - switchH) / 2;
					if (GuiRenderer.isHovered(mouseX, mouseY, switchX - 2, switchY - 2, switchW + 4, switchH + 4) || button == 1) {
						mod.toggle();
						ClientSoundsModule.playToggleSound(mod.isEnabled());
						HudModule.pushNotification(mod.getName(), mod.isEnabled());
						FovardClient.getInstance().saveConfig();
					}
					if (selectedModule != mod) {
						rightScroll = 0.0;
					}
					selectedModule = mod;
					listeningBind = null;
					return true;
				}
			}
		}

		// Right column settings clicks
		if (selectedModule != null) {
			int rightX = winX + 198;
			int rightY = winY + TOP_BAR_H + 8;
			int rightW = WIN_W - 198 - 16;
			int rightH = WIN_H - TOP_BAR_H - 22;

			// Header toggle switch
			if (GuiRenderer.isHovered(mouseX, mouseY, rightX + rightW - 46, rightY + 7, 34, 18)) {
				selectedModule.toggle();
				ClientSoundsModule.playToggleSound(selectedModule.isEnabled());
				HudModule.pushNotification(selectedModule.getName(), selectedModule.isEnabled());
				FovardClient.getInstance().saveConfig();
				return true;
			}

			if (selectedModule instanceof ItemSwapModule itemSwap) {
				if (handleItemSwapClick(itemSwap, rightX, rightY, rightW, rightH, mouseX, mouseY)) {
					return true;
				}
			} else {
				if (handleGenericSettingsClick(selectedModule, rightX, rightY, rightW, rightH, mouseX, mouseY)) {
					return true;
				}
			}
		}

		return super.mouseClicked(event, doubled);
	}

	private boolean handleItemSwapClick(ItemSwapModule mod, int rx, int ry, int rw, int rh, double mouseX, double mouseY) {
		int curY = ry + 34;

		// Bind button
		KeybindSetting bind = mod.getBindSetting();
		String bindLabel = listeningBind == bind ? "[...]" : "[" + bind.getKeyName() + "]";
		int bindBoxX = rx + 46;
		int bindBoxW = Math.max(28, FovardFont.width(bindLabel) + 10);
		if (GuiRenderer.isHovered(mouseX, mouseY, bindBoxX, curY, bindBoxW, 14)) {
			listeningBind = (listeningBind == bind) ? null : bind;
			return true;
		}
		curY += 20;

		// Mode row
		if (handleInlineModeClick(mod.getModeSetting(), rx + 14, curY, rx + rw - 14, mouseX, mouseY)) {
			return true;
		}
		curY += modeRowHeight(mod.getModeSetting(), rx + 14, rx + rw - 14) - 2;

		// Delay slider
		int barX = rx + 14;
		int barW = rw - 28;
		int barY = curY + 13;
		if (GuiRenderer.isHovered(mouseX, mouseY, barX - 4, barY, barW + 8, 14)) {
			draggingSlider = mod.getDelaySetting();
			updateSliderFromMouse(mouseX);
			return true;
		}
		curY += 38;

		// "с" segmented row
		if (handleSegmentedClick(mod.getFromSetting(), rx + 14, curY, rw - 28, mouseX, mouseY)) {
			return true;
		}
		curY += 32;

		// "на" segmented row
		if (handleSegmentedClick(mod.getToSetting(), rx + 14, curY, rw - 28, mouseX, mouseY)) {
			return true;
		}
		curY += 30;

		// Custom item input + "Из руки" button
		StringSetting custom = mod.getCustomItemSetting();
		if (custom.isVisible()) {
			int boxW = rw - 78;
			if (GuiRenderer.isHovered(mouseX, mouseY, rx + 14, curY, boxW, 15)) {
				editingText = custom;
				return true;
			}
			int handBtnX = rx + 14 + boxW + 4;
			if (GuiRenderer.isHovered(mouseX, mouseY, handBtnX, curY, 46, 15)) {
				Minecraft mc = Minecraft.getInstance();
				if (mc.player != null) {
					ItemStack held = mc.player.getMainHandItem();
					if (!held.isEmpty()) {
						String id = BuiltInRegistries.ITEM.getKey(held.getItem()).toString();
						custom.setValue(id);
						FovardClient.getInstance().saveConfig();
					}
				}
				return true;
			}
		}

		return false;
	}

	private boolean handleSegmentedClick(ModeSetting setting, int x, int y, int w, double mouseX, double mouseY) {
		int boxY = y + 10;
		int boxH = 18;
		if (!GuiRenderer.isHovered(mouseX, mouseY, x, boxY, w, boxH)) {
			return false;
		}
		List<String> modes = setting.getModes();
		int segW = w / modes.size();
		for (int i = 0; i < modes.size(); i++) {
			int sx = x + i * segW;
			int sw = (i == modes.size() - 1) ? (x + w - sx) : segW;
			if (GuiRenderer.isHovered(mouseX, mouseY, sx, boxY, sw, boxH)) {
				setting.setMode(modes.get(i));
				FovardClient.getInstance().saveConfig();
				return true;
			}
		}
		return false;
	}

	private boolean handleGenericSettingsClick(Module mod, int rx, int ry, int rw, int rh, double mouseX, double mouseY) {
		int curY = (int) Math.round(ry + 36 - rightScroll);
		ModeSetting bottomMode = null;
		for (Setting s : mod.getSettings()) {
			if (s.isVisible() && s instanceof ModeSetting && s.getName().equals("Mode")) {
				bottomMode = (ModeSetting) s;
			}
		}

		int bottomRows = bottomMode != null ? layoutModeRow(bottomMode, rx + 24, rx + rw - 14).rows : 0;
		if (bottomMode != null && handleInlineModeClick(bottomMode, rx + 24, ry + rh - 8 - bottomRows * MODE_ROW_STEP, rx + rw - 14, mouseX, mouseY)) {
			return true;
		}

		int viewTop = ry + 32;
		int viewBottom = bottomMode != null ? (ry + rh - 12 - bottomRows * MODE_ROW_STEP) : (ry + rh - 6);
		if (mouseY < viewTop || mouseY > viewBottom) {
			return false;
		}

		for (Setting setting : mod.getSettings()) {
			if (!setting.isVisible()) {
				continue;
			}
			if (setting instanceof BindToggleSetting bt) {
				int btnW = 58;
				int btnX = rx + rw - btnW - 12;
				if (GuiRenderer.isHovered(mouseX, mouseY, btnX, curY - 1, btnW, 16)) {
					listeningBind = (listeningBind == bt) ? null : bt;
					return true;
				}
				if (GuiRenderer.isHovered(mouseX, mouseY, rx + 10, curY - 2, rw - btnW - 24, 18)) {
					bt.toggle();
					FovardClient.getInstance().saveConfig();
					return true;
				}
				curY += 25;
			} else if (setting instanceof ModeSetting modeSetting && setting.getName().equals("Mode")) {
				bottomMode = modeSetting;
			} else if (setting instanceof ModeSetting modeSetting) {
				if (handleInlineModeClick(modeSetting, rx + 14, curY, rx + rw - 14, mouseX, mouseY)) {
					return true;
				}
				curY += modeRowHeight(modeSetting, rx + 14, rx + rw - 14);
			} else if (setting instanceof KeybindSetting keySetting) {
				String label = listeningBind == keySetting ? "[...]" : "[" + keySetting.getKeyName() + "]";
				int boxX = rx + 14 + FovardFont.width(keySetting.getName() + ": ") + 4;
				int boxW = Math.max(32, FovardFont.width(label) + 10);
				if (GuiRenderer.isHovered(mouseX, mouseY, boxX, curY, boxW, 14)) {
					listeningBind = (listeningBind == keySetting) ? null : keySetting;
					return true;
				}
				curY += 22;
			} else if (setting instanceof NumberSetting numSetting) {
				int barX = rx + 14;
				int barW = rw - 28;
				int barY = curY + 11;
				if (GuiRenderer.isHovered(mouseX, mouseY, barX - 4, barY, barW + 8, 14)) {
					sliderBarX = barX;
					sliderBarW = barW;
					draggingSlider = numSetting;
					updateSliderFromMouse(mouseX);
					return true;
				}
				curY += 36;
			} else if (setting instanceof BooleanSetting boolSetting) {
				if (GuiRenderer.isHovered(mouseX, mouseY, rx + 10, curY - 2, rw - 24, 18)) {
					boolSetting.toggle();
					FovardClient.getInstance().saveConfig();
					return true;
				}
				curY += 22;
			} else if (setting instanceof StringSetting strSetting) {
				int boxX = rx + 14 + FovardFont.width(strSetting.getName() + ": ") + 4;
				int boxW = rw - (boxX - rx) - 14;
				if (GuiRenderer.isHovered(mouseX, mouseY, boxX, curY, boxW, 15)) {
					editingText = strSetting;
					return true;
				}
				curY += 22;
			}
		}

		return false;
	}

	private boolean handleInlineModeClick(ModeSetting mode, int x, int y, int rightEdge, double mouseX, double mouseY) {
		ModeLayout layout = layoutModeRow(mode, x, rightEdge);
		for (ModeItem item : layout.items) {
			int iy = y + item.row * MODE_ROW_STEP;
			int tx = item.x + (item.active ? 11 : 0);
			if (GuiRenderer.isHovered(mouseX, mouseY, tx - 3, iy, item.textW + 6, MODE_ROW_STEP + 1)) {
				mode.setMode(item.name);
				FovardClient.getInstance().saveConfig();
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		int leftX = winX + 16;
		int leftY = winY + TOP_BAR_H + 8;
		int leftW = 166;
		int leftH = WIN_H - TOP_BAR_H - 22;
		if (GuiRenderer.isHovered(mouseX, mouseY, leftX, leftY, leftW, leftH)) {
			leftScroll = Math.max(0.0, leftScroll - scrollY * 18.0);
			return true;
		}
		int rightX = winX + 198;
		int rightY = winY + TOP_BAR_H + 8;
		int rightW = WIN_W - 198 - 16;
		int rightH = WIN_H - TOP_BAR_H - 22;
		if (GuiRenderer.isHovered(mouseX, mouseY, rightX, rightY, rightW, rightH)) {
			rightScroll = Math.max(0.0, rightScroll - scrollY * 18.0);
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
		if (draggingWindow) {
			winX = Math.max(4, Math.min(this.width - WIN_W - 4, (int) event.x() - dragOffsetX));
			winY = Math.max(4, Math.min(this.height - WIN_H - 4, (int) event.y() - dragOffsetY));
			return true;
		}
		if (draggingSlider != null) {
			updateSliderFromMouse(event.x());
			return true;
		}
		return super.mouseDragged(event, deltaX, deltaY);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		draggingWindow = false;
		if (draggingSlider != null) {
			draggingSlider = null;
			FovardClient.getInstance().saveConfig();
			return true;
		}
		return super.mouseReleased(event);
	}

	private void updateSliderFromMouse(double mouseX) {
		if (draggingSlider == null || sliderBarW <= 0) {
			return;
		}
		double t = Math.max(0.0, Math.min(1.0, (mouseX - sliderBarX) / (double) sliderBarW));
		double val = draggingSlider.getMin() + t * (draggingSlider.getMax() - draggingSlider.getMin());
		draggingSlider.setValue(val);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		int keyCode = event.key();

		if (listeningBind != null) {
			int newKey = (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_BACKSPACE || keyCode == GLFW.GLFW_KEY_DELETE)
					? GLFW.GLFW_KEY_UNKNOWN
					: keyCode;
			if (listeningBind instanceof KeybindSetting ks) {
				ks.setKeyCode(newKey);
			} else if (listeningBind instanceof BindToggleSetting bt) {
				bt.setKeyCode(newKey);
			}
			listeningBind = null;
			FovardClient.getInstance().saveConfig();
			return true;
		}

		if (editingText != null) {
			if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_ENTER) {
				editingText = null;
				FovardClient.getInstance().saveConfig();
				return true;
			}
			if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !editingText.getValue().isEmpty()) {
				String cur = editingText.getValue();
				editingText.setValue(cur.substring(0, cur.length() - 1));
				return true;
			}
			return true;
		}

		if (FovardClient.getInstance().getMenuKey().matches(event)) {
			this.onClose();
			return true;
		}

		return super.keyPressed(event);
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		if (editingText != null && event.isAllowedChatCharacter()) {
			editingText.setValue(editingText.getValue() + event.codepointAsString());
			return true;
		}
		return super.charTyped(event);
	}
}

package ru.fovard.client.module.impl.pvp;

import net.minecraft.client.Minecraft;
import ru.fovard.client.module.Category;
import ru.fovard.client.module.Module;
import ru.fovard.client.setting.BindToggleSetting;
import ru.fovard.client.setting.ModeSetting;
import ru.fovard.client.setting.Setting;
import ru.fovard.client.util.InputTracker;
import ru.fovard.client.util.InventoryHelper;

/**
 * Shared base for server-specific PvP helper modules (FT, RW, HW).
 */
public abstract class ServerHelperModule extends Module {
	protected final ModeSetting modeSetting;
	private final InputTracker inputTracker = new InputTracker();

	protected ServerHelperModule(String name, String description, boolean includeModeSetting) {
		super(name, description, Category.PVP);
		this.modeSetting = includeModeSetting
				? new ModeSetting("Mode", "Hotbar", "Inv", "Hotbar")
				: null;
	}

	protected void finalizeSettings() {
		if (modeSetting != null) {
			addSetting(modeSetting);
		}
	}

	@Override
	public void onTick(Minecraft mc) {
		if (mc.player == null || mc.screen != null) {
			return;
		}

		boolean allowInventory = modeSetting != null && modeSetting.is("Inv");
		for (Setting setting : getSettings()) {
			if (setting instanceof BindToggleSetting itemBind && itemBind.isEnabled() && itemBind.isBound()) {
				if (inputTracker.isJustPressed(mc, itemBind.getKeyCode())) {
					InventoryHelper.useHelperItem(
							mc,
							mc.player,
							allowInventory,
							itemBind.getMatchKeywords(),
							itemBind.getFallbackItems()
					);
				}
			}
		}
	}
}

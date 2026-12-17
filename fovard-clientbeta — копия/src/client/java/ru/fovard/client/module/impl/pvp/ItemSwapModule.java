package ru.fovard.client.module.impl.pvp;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;
import ru.fovard.client.module.Category;
import ru.fovard.client.module.Module;
import ru.fovard.client.setting.KeybindSetting;
import ru.fovard.client.setting.ModeSetting;
import ru.fovard.client.setting.NumberSetting;
import ru.fovard.client.setting.StringSetting;
import ru.fovard.client.util.InputTracker;
import ru.fovard.client.util.InventoryHelper;

public class ItemSwapModule extends Module {
	private final KeybindSetting bindSetting;
	private final ModeSetting modeSetting;
	private final NumberSetting delaySetting;
	private final ModeSetting fromSetting;
	private final ModeSetting toSetting;
	private final StringSetting customItemSetting;
	private final InputTracker inputTracker = new InputTracker();
	private long cooldownUntilMs = 0L;

	public ItemSwapModule() {
		super("Item Swap", "Быстрая перестановка предметов (Totem / Ball / Custom) в левую руку", Category.PVP);
		this.bindSetting = addSetting(new KeybindSetting("Bind", GLFW.GLFW_KEY_R));
		this.modeSetting = addSetting(new ModeSetting("Mode", "Hotbar", "Inv", "Hotbar"));
		this.delaySetting = addSetting(new NumberSetting("Delay", 50, 0, 200, 5, "ms"));
		this.fromSetting = addSetting(new ModeSetting("с", "Totem", "Totem", "Ball", "Custom"));
		this.toSetting = addSetting(new ModeSetting("на", "Ball", "Totem", "Ball", "Custom"));
		this.customItemSetting = addSetting((StringSetting) new StringSetting("Custom Item", "minecraft:golden_apple")
				.visibleWhen(() -> fromSetting.is("Custom") || toSetting.is("Custom")));
	}

	public KeybindSetting getBindSetting() {
		return bindSetting;
	}

	public ModeSetting getModeSetting() {
		return modeSetting;
	}

	public NumberSetting getDelaySetting() {
		return delaySetting;
	}

	public ModeSetting getFromSetting() {
		return fromSetting;
	}

	public ModeSetting getToSetting() {
		return toSetting;
	}

	public StringSetting getCustomItemSetting() {
		return customItemSetting;
	}

	@Override
	public void onTick(Minecraft mc) {
		if (mc.player == null || mc.screen != null) {
			return;
		}
		if (!inputTracker.isJustPressed(mc, bindSetting.getKeyCode())) {
			return;
		}
		long now = System.currentTimeMillis();
		if (now < cooldownUntilMs) {
			return;
		}

		boolean hotbarOnly = modeSetting.is("Hotbar");
		String custom = customItemSetting.getValue();
		ItemStack offhand = mc.player.getOffhandItem();

		// Determine target item to equip: if offhand currently holds "from", swap to "to", otherwise swap to "from".
		String targetPreset = InventoryHelper.matchesPreset(offhand, fromSetting.getMode(), custom)
				? toSetting.getMode()
				: fromSetting.getMode();

		int slot = InventoryHelper.findSlot(
				mc.player,
				hotbarOnly,
				stack -> InventoryHelper.matchesPreset(stack, targetPreset, custom)
		);

		if (slot == -1 && targetPreset.equals(toSetting.getMode())) {
			// Fallback to "from" if "to" wasn't found.
			slot = InventoryHelper.findSlot(
					mc.player,
					hotbarOnly,
					stack -> InventoryHelper.matchesPreset(stack, fromSetting.getMode(), custom)
			);
		}

		if (slot != -1) {
			long delayMs = delaySetting.getIntValue();
			cooldownUntilMs = now + Math.max(60L, delayMs * 2L);
			InventoryHelper.swapToOffhand(mc, mc.player, slot, delayMs);
		}
	}
}

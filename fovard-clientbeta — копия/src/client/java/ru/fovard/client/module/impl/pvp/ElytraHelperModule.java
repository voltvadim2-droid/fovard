package ru.fovard.client.module.impl.pvp;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;
import ru.fovard.client.module.Category;
import ru.fovard.client.module.Module;
import ru.fovard.client.setting.KeybindSetting;
import ru.fovard.client.setting.ModeSetting;
import ru.fovard.client.util.InputTracker;
import ru.fovard.client.util.InventoryHelper;

public class ElytraHelperModule extends Module {
	private final KeybindSetting swapBindSetting;
	private final KeybindSetting fireworkBindSetting;
	private final ModeSetting modeSetting;
	private final InputTracker inputTracker = new InputTracker();

	public ElytraHelperModule() {
		super("Elytra Helper", "Быстрая смена Нагрудник <-> Элитры и запуск фейерверка", Category.PVP);
		this.swapBindSetting = addSetting(new KeybindSetting("Swap Bind", GLFW.GLFW_KEY_UNKNOWN));
		this.fireworkBindSetting = addSetting(new KeybindSetting("Firework", GLFW.GLFW_KEY_UNKNOWN));
		this.modeSetting = addSetting(new ModeSetting("Mode", "Hotbar", "Inv", "Hotbar"));
	}

	@Override
	public void onTick(Minecraft mc) {
		if (mc.player == null || mc.screen != null || mc.gameMode == null) {
			return;
		}
		boolean allowInv = modeSetting.is("Inv");

		if (swapBindSetting.isBound() && inputTracker.isJustPressed(mc, swapBindSetting.getKeyCode())) {
			swapChestplateAndElytra(mc, mc.player, allowInv);
		}

		if (fireworkBindSetting.isBound() && inputTracker.isJustPressed(mc, fireworkBindSetting.getKeyCode())) {
			InventoryHelper.useHelperItem(
					mc,
					mc.player,
					allowInv,
					new String[]{"firework_rocket", "фейерверк"},
					Items.FIREWORK_ROCKET
			);
		}
	}

	private void swapChestplateAndElytra(Minecraft mc, LocalPlayer player, boolean allowInv) {
		ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
		boolean wearingElytra = chest.is(Items.ELYTRA);

		int slot = InventoryHelper.findSlot(player, !allowInv, stack -> {
			if (wearingElytra) {
				return isChestplate(stack);
			}
			return stack.is(Items.ELYTRA);
		});

		if (slot == -1) {
			return;
		}

		int menuSlot = InventoryHelper.toMenuSlot(slot);
		int containerId = player.inventoryMenu.containerId;
		// Container slot 6 is the chest armor slot in InventoryMenu.
		mc.gameMode.handleInventoryMouseClick(containerId, menuSlot, 0, ClickType.PICKUP, player);
		mc.gameMode.handleInventoryMouseClick(containerId, 6, 0, ClickType.PICKUP, player);
		mc.gameMode.handleInventoryMouseClick(containerId, menuSlot, 0, ClickType.PICKUP, player);
	}

	private boolean isChestplate(ItemStack stack) {
		return stack.is(Items.NETHERITE_CHESTPLATE)
				|| stack.is(Items.DIAMOND_CHESTPLATE)
				|| stack.is(Items.IRON_CHESTPLATE)
				|| stack.is(Items.GOLDEN_CHESTPLATE)
				|| stack.is(Items.CHAINMAIL_CHESTPLATE)
				|| stack.is(Items.LEATHER_CHESTPLATE);
	}
}

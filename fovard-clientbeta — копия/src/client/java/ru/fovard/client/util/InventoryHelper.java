package ru.fovard.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Shared inventory and hotbar lookup/interaction helper for Pvp modules.
 */
public final class InventoryHelper {
	private static final ScheduledExecutorService SCHEDULER = Executors.newSingleThreadScheduledExecutor(r -> {
		Thread t = new Thread(r, "fovard-delay-worker");
		t.setDaemon(true);
		return t;
	});

	private InventoryHelper() {
	}

	public static void runDelayedOnClient(Minecraft mc, long delayMs, Runnable action) {
		if (delayMs <= 0) {
			mc.execute(action);
			return;
		}
		SCHEDULER.schedule(() -> mc.execute(action), delayMs, TimeUnit.MILLISECONDS);
	}

	public static boolean matches(ItemStack stack, String[] keywords, Item... fallbackItems) {
		if (stack.isEmpty()) {
			return false;
		}
		String displayName = stack.getHoverName().getString().toLowerCase(Locale.ROOT);
		String itemId = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().toLowerCase(Locale.ROOT);

		if (keywords != null) {
			for (String keyword : keywords) {
				if (keyword == null || keyword.isBlank()) {
					continue;
				}
				String needle = keyword.toLowerCase(Locale.ROOT).trim();
				if (displayName.contains(needle) || itemId.contains(needle)) {
					return true;
				}
			}
		}

		if (fallbackItems != null) {
			for (Item fallback : fallbackItems) {
				if (fallback != null && fallback != Items.AIR && stack.is(fallback)) {
					return true;
				}
			}
		}
		return false;
	}

	public static boolean matchesPreset(ItemStack stack, String preset, String customFilter) {
		if (stack.isEmpty()) {
			return false;
		}
		return switch (preset.toLowerCase(Locale.ROOT)) {
			case "totem" -> stack.is(Items.TOTEM_OF_UNDYING);
			case "ball" -> stack.is(Items.PLAYER_HEAD)
					|| matches(stack, new String[]{"шар", "ball", "сфера", "sphere"});
			case "custom" -> {
				if (customFilter == null || customFilter.isBlank()) {
					yield false;
				}
				String needle = customFilter.toLowerCase(Locale.ROOT).trim();
				Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
				yield id.toString().toLowerCase(Locale.ROOT).contains(needle)
						|| stack.getHoverName().getString().toLowerCase(Locale.ROOT).contains(needle);
			}
			default -> false;
		};
	}

	/**
	 * Finds a matching slot index in player inventory (0-8 hotbar, 9-35 main inventory).
	 * Returns -1 if not found.
	 */
	public static int findSlot(LocalPlayer player, boolean hotbarOnly, java.util.function.Predicate<ItemStack> predicate) {
		Inventory inv = player.getInventory();
		int limit = hotbarOnly ? 9 : 36;
		for (int i = 0; i < limit; i++) {
			if (predicate.test(inv.getItem(i))) {
				return i;
			}
		}
		return -1;
	}

	/**
	 * Converts player inventory index (0..35) to container slot id in InventoryMenu.
	 */
	public static int toMenuSlot(int invIndex) {
		if (invIndex >= 0 && invIndex < 9) {
			return 36 + invIndex;
		}
		return invIndex;
	}

	/**
	 * Swaps an inventory slot (0..35) into the player's offhand (menu slot 45).
	 */
	public static void swapToOffhand(Minecraft mc, LocalPlayer player, int invSlot, long delayMs) {
		if (mc.gameMode == null || invSlot < 0 || invSlot >= 36) {
			return;
		}
		int menuSlot = toMenuSlot(invSlot);
		int containerId = player.inventoryMenu.containerId;

		if (delayMs <= 0) {
			mc.gameMode.handleInventoryMouseClick(containerId, menuSlot, 40, ClickType.SWAP, player);
			return;
		}

		// Two-step pickup & place with configurable delay for natural timing.
		mc.gameMode.handleInventoryMouseClick(containerId, menuSlot, 0, ClickType.PICKUP, player);
		runDelayedOnClient(mc, delayMs, () -> {
			if (mc.player == null || mc.gameMode == null) {
				return;
			}
			mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, 45, 0, ClickType.PICKUP, mc.player);
			if (!mc.player.inventoryMenu.getCarried().isEmpty()) {
				runDelayedOnClient(mc, Math.max(10L, delayMs / 2), () -> {
					if (mc.player != null && mc.gameMode != null) {
						mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, menuSlot, 0, ClickType.PICKUP, mc.player);
					}
				});
			}
		});
	}

	/**
	 * Uses an item from hotbar (or temporarily moves it from inventory in Inv mode),
	 * then restores the previous slot.
	 */
	public static void useHelperItem(Minecraft mc, LocalPlayer player, boolean allowInventory,
									 String[] keywords, Item... fallbackItems) {
		if (mc.gameMode == null) {
			return;
		}
		int hotbarSlot = findSlot(player, true, stack -> matches(stack, keywords, fallbackItems));
		Inventory inv = player.getInventory();
		int previousSlot = inv.getSelectedSlot();

		if (hotbarSlot != -1) {
			inv.setSelectedSlot(hotbarSlot);
			mc.gameMode.useItem(player, InteractionHand.MAIN_HAND);
			inv.setSelectedSlot(previousSlot);
			return;
		}

		if (!allowInventory) {
			return;
		}

		int invSlot = findSlot(player, false, stack -> matches(stack, keywords, fallbackItems));
		if (invSlot < 9) {
			return;
		}

		int containerId = player.inventoryMenu.containerId;
		int menuSlot = toMenuSlot(invSlot);
		mc.gameMode.handleInventoryMouseClick(containerId, menuSlot, previousSlot, ClickType.SWAP, player);
		mc.gameMode.useItem(player, InteractionHand.MAIN_HAND);
		runDelayedOnClient(mc, 40L, () -> {
			if (mc.player != null && mc.gameMode != null) {
				mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, menuSlot, previousSlot, ClickType.SWAP, mc.player);
			}
		});
	}
}

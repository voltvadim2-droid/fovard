package ru.fovard.client.module.impl.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import ru.fovard.client.module.Category;
import ru.fovard.client.module.Module;
import ru.fovard.client.setting.BooleanSetting;

public class AutoToolModule extends Module {
	private final BooleanSetting returnSlotSetting;
	private int savedSlot = -1;

	public AutoToolModule() {
		super("Auto Tool", "Выбирает лучший инструмент с хотбара при копании", Category.UTILS);
		this.returnSlotSetting = addSetting(new BooleanSetting("Return Slot", true));
	}

	@Override
	public void onTick(Minecraft mc) {
		if (mc.player == null || mc.level == null) {
			savedSlot = -1;
			return;
		}

		if (mc.screen == null && mc.options.keyAttack.isDown() && mc.hitResult instanceof BlockHitResult bhr
				&& bhr.getType() == HitResult.Type.BLOCK) {
			BlockState state = mc.level.getBlockState(bhr.getBlockPos());
			if (!state.isAir()) {
				int bestSlot = findBestToolSlot(mc, state);
				Inventory inv = mc.player.getInventory();
				if (bestSlot != -1 && bestSlot != inv.getSelectedSlot()) {
					if (savedSlot == -1) {
						savedSlot = inv.getSelectedSlot();
					}
					inv.setSelectedSlot(bestSlot);
				}
				return;
			}
		}

		if (savedSlot != -1) {
			if (returnSlotSetting.getValue()) {
				mc.player.getInventory().setSelectedSlot(savedSlot);
			}
			savedSlot = -1;
		}
	}

	private int findBestToolSlot(Minecraft mc, BlockState state) {
		Inventory inv = mc.player.getInventory();
		int current = inv.getSelectedSlot();
		float bestSpeed = Math.max(1.0f, inv.getItem(current).getDestroySpeed(state));
		int bestSlot = -1;

		for (int i = 0; i < 9; i++) {
			ItemStack stack = inv.getItem(i);
			if (stack.isEmpty()) {
				continue;
			}
			float speed = stack.getDestroySpeed(state);
			if (speed > bestSpeed) {
				bestSpeed = speed;
				bestSlot = i;
			}
		}
		return bestSlot;
	}

	@Override
	protected void onDisable() {
		savedSlot = -1;
	}
}

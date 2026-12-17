package ru.fovard.client.module.impl.misc;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.network.chat.Component;
import ru.fovard.client.module.Category;
import ru.fovard.client.module.Module;

public class DeathCoordsModule extends Module {
	private boolean reportedThisDeath = false;

	public DeathCoordsModule() {
		super("Death Coords", "Пишет точные координаты смерти в локальный чат", Category.MISC);
	}

	@Override
	public void onTick(Minecraft mc) {
		if (mc.player == null || mc.level == null) {
			reportedThisDeath = false;
			return;
		}
		boolean dead = !mc.player.isAlive() || mc.screen instanceof DeathScreen;
		if (dead && !reportedThisDeath) {
			reportedThisDeath = true;
			int x = (int) Math.floor(mc.player.getX());
			int y = (int) Math.floor(mc.player.getY());
			int z = (int) Math.floor(mc.player.getZ());
			String dim = mc.level.dimension().identifier().getPath();
			mc.player.displayClientMessage(
					Component.literal("§b[fc] §fКоординаты смерти: §b" + x + " " + y + " " + z + " §7(" + dim + ")"),
					false
			);
		} else if (!dead) {
			reportedThisDeath = false;
		}
	}

	@Override
	protected void onDisable() {
		reportedThisDeath = false;
	}
}

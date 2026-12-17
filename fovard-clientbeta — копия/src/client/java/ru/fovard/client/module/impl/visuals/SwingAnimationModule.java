package ru.fovard.client.module.impl.visuals;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import ru.fovard.client.module.Category;
import ru.fovard.client.module.Module;
import ru.fovard.client.setting.BooleanSetting;
import ru.fovard.client.setting.ModeSetting;
import ru.fovard.client.setting.NumberSetting;

public class SwingAnimationModule extends Module {
	private static SwingAnimationModule instance;

	private final ModeSetting styleSetting;
	private final NumberSetting scaleSetting;
	private final NumberSetting speedSetting;
	private final NumberSetting offsetYSetting;
	private final BooleanSetting onlySwordSetting;

	public SwingAnimationModule() {
		super("Swing Animation", "Крутые анимации удара, размер и позиция руки", Category.VISUALS);
		instance = this;
		this.styleSetting = addSetting(new ModeSetting("Style", "Smooth", "Smooth", "Spin", "Block", "Tap", "Low", "Default"));
		this.scaleSetting = addSetting(new NumberSetting("Scale", 0.85, 0.5, 1.3, 0.05, "x"));
		this.speedSetting = addSetting(new NumberSetting("Speed", 1.0, 0.5, 2.0, 0.1, "x"));
		this.offsetYSetting = addSetting(new NumberSetting("Offset Y", -0.04, -0.30, 0.20, 0.02, ""));
		this.onlySwordSetting = addSetting(new BooleanSetting("Only Sword", false));
	}

	public static void applyTransform(PoseStack poseStack, float swingProgress, boolean mainHand) {
		if (instance == null || !instance.isEnabled()) {
			return;
		}
		float yOff = (float) instance.offsetYSetting.getValue();
		float scale = (float) instance.scaleSetting.getValue();
		if (yOff != 0.0f) {
			poseStack.translate(0.0f, yOff, 0.0f);
		}

		boolean applySwing = mainHand;
		if (applySwing && instance.onlySwordSetting.getValue()) {
			Minecraft mc = Minecraft.getInstance();
			if (mc.player != null) {
				ItemStack held = mc.player.getMainHandItem();
				String key = held.getItem().toString().toLowerCase();
				applySwing = key.contains("sword") || key.contains("axe");
			}
		}

		if (applySwing) {
			float speed = (float) instance.speedSetting.getValue();
			float prog = Math.min(1.0f, swingProgress * speed);
			float sin = (float) Math.sin(prog * Math.PI);
			String style = instance.styleSetting.getMode();

			switch (style) {
				case "Smooth" -> {
					if (prog > 0.0f) {
						poseStack.mulPose(Axis.XP.rotationDegrees(sin * -32.0f));
						poseStack.mulPose(Axis.YP.rotationDegrees(sin * -14.0f));
					}
				}
				case "Spin" -> {
					if (prog > 0.0f) {
						poseStack.mulPose(Axis.ZP.rotationDegrees(prog * 360.0f));
						poseStack.mulPose(Axis.XP.rotationDegrees(sin * -25.0f));
					}
				}
				case "Block" -> {
					poseStack.translate(0.04f, 0.02f, -0.04f);
					poseStack.mulPose(Axis.YP.rotationDegrees(26.0f));
					poseStack.mulPose(Axis.ZP.rotationDegrees(18.0f));
					if (prog > 0.0f) {
						poseStack.mulPose(Axis.XP.rotationDegrees(sin * -34.0f));
					}
				}
				case "Tap" -> {
					if (prog > 0.0f) {
						poseStack.translate(0.0f, sin * -0.08f, sin * -0.10f);
						poseStack.mulPose(Axis.XP.rotationDegrees(sin * -40.0f));
					}
				}
				case "Low" -> {
					poseStack.translate(0.0f, -0.09f, 0.0f);
					if (prog > 0.0f) {
						poseStack.mulPose(Axis.ZP.rotationDegrees(sin * -22.0f));
					}
				}
				default -> {
				}
			}
		}

		if (scale != 1.0f) {
			poseStack.scale(scale, scale, scale);
		}
	}
}

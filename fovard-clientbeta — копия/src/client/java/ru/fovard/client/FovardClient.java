package ru.fovard.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import org.lwjgl.glfw.GLFW;
import ru.fovard.FovardMod;
import ru.fovard.client.config.ConfigManager;
import ru.fovard.client.gui.MenushkaScreen;
import ru.fovard.client.hud.HudPositionManager;
import ru.fovard.client.module.ModuleManager;
import ru.fovard.client.module.impl.misc.LowHpAlertModule;
import ru.fovard.client.module.impl.visuals.HitEffectsModule;
import ru.fovard.client.module.impl.visuals.HudModule;
import ru.fovard.client.module.impl.utils.PerformanceModule;
import ru.fovard.client.module.impl.visuals.DeathEffectsModule;
import ru.fovard.client.module.impl.visuals.TargetEspModule;
import ru.fovard.client.module.impl.visuals.TargetHudModule;
import ru.fovard.client.module.impl.visuals.WingsModule;
import ru.fovard.client.render.fx.FxPipelines;
import ru.fovard.client.render.lightning.LightningLinesPipeline;

public class FovardClient implements ClientModInitializer {
	private static FovardClient instance;

	public static final KeyMapping.Category KEY_CATEGORY =
			KeyMapping.Category.register(FovardMod.id("general"));

	private KeyMapping menuKey;
	private ModuleManager moduleManager;
	private ConfigManager configManager;

	@Override
	public void onInitializeClient() {
		instance = this;
		this.moduleManager = new ModuleManager();
		this.configManager = new ConfigManager();
		this.configManager.load(moduleManager);

		this.menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.fovardclient.menu",
				InputConstants.Type.KEYSYM,
				GLFW.GLFW_KEY_RIGHT_SHIFT,
				KEY_CATEGORY
		));

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			while (menuKey.consumeClick()) {
				if (mc.screen instanceof MenushkaScreen) {
					mc.screen.onClose();
				} else if (mc.screen == null) {
					mc.setScreen(new MenushkaScreen());
				}
			}
			moduleManager.onTick(mc);
		});

		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> PerformanceModule.shutdown());
		ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
			LightningLinesPipeline.init();
			FxPipelines.init();
		});
		WorldRenderEvents.AFTER_ENTITIES.register(context -> {
			TargetEspModule.render(context.matrices());
			DeathEffectsModule.render(context.matrices());
			WingsModule.render(context.matrices());
		});

		HudElementRegistry.attachElementBefore(
				VanillaHudElements.CHAT,
				FovardMod.id("hud"),
				HudModule::renderHud
		);
		HudElementRegistry.attachElementBefore(
				VanillaHudElements.CHAT,
				FovardMod.id("target_hud"),
				TargetHudModule::renderTargetHud
		);
		HudElementRegistry.attachElementBefore(
				VanillaHudElements.CHAT,
				FovardMod.id("low_hp_alert"),
				LowHpAlertModule::renderAlert
		);

		AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
			if (world.isClientSide()) {
				HitEffectsModule.onHit(net.minecraft.client.Minecraft.getInstance(), entity);
				if (entity instanceof LivingEntity living) {
					TargetHudModule.onAttackEntity(living);
				}
			}
			return InteractionResult.PASS;
		});

		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (screen instanceof ChatScreen) {
				ScreenMouseEvents.allowMouseClick(screen).register((s, event) ->
						!(event.button() == 0 && HudPositionManager.startDrag(event.x(), event.y())));
				ScreenMouseEvents.allowMouseRelease(screen).register((s, event) -> {
					if (HudPositionManager.isDragging()) {
						HudPositionManager.stopDrag();
						return false;
					}
					return true;
				});
				ScreenEvents.afterRender(screen).register((s, graphics, mouseX, mouseY, tickDelta) -> {
					if (HudPositionManager.isDragging()) {
						if (GLFW.glfwGetMouseButton(client.getWindow().handle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS) {
							HudPositionManager.drag(mouseX, mouseY, scaledWidth, scaledHeight);
						} else {
							HudPositionManager.stopDrag();
						}
					}
					HudPositionManager.renderDragOutlines(graphics, client.font, mouseX, mouseY);
				});
			}
		});
	}

	public static FovardClient getInstance() {
		return instance;
	}

	public KeyMapping getMenuKey() {
		return menuKey;
	}

	public ModuleManager getModuleManager() {
		return moduleManager;
	}

	public void saveConfig() {
		if (configManager != null && moduleManager != null) {
			configManager.save(moduleManager);
		}
	}
}

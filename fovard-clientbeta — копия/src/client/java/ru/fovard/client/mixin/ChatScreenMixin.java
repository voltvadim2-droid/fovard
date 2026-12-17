package ru.fovard.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.fovard.client.hud.HudPositionManager;

@Mixin(ChatScreen.class)
public class ChatScreenMixin {
	@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
	private void fovard$onChatMouseClicked(MouseButtonEvent event, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
		if (event.button() == 0 && HudPositionManager.startDrag(event.x(), event.y())) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
	private void fovard$onChatMouseDragged(MouseButtonEvent event, double deltaX, double deltaY, CallbackInfoReturnable<Boolean> cir) {
		if (HudPositionManager.isDragging()) {
			Minecraft mc = Minecraft.getInstance();
			HudPositionManager.drag(event.x(), event.y(),
					mc.getWindow().getGuiScaledWidth(),
					mc.getWindow().getGuiScaledHeight());
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "mouseReleased", at = @At("HEAD"), cancellable = true)
	private void fovard$onChatMouseReleased(MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {
		if (HudPositionManager.isDragging()) {
			HudPositionManager.stopDrag();
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "render", at = @At("TAIL"))
	private void fovard$onChatRender(GuiGraphics g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		HudPositionManager.renderDragOutlines(g, Minecraft.getInstance().font, mouseX, mouseY);
	}
}

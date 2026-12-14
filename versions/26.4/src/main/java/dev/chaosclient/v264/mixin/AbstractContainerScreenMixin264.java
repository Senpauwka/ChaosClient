package dev.chaosclient.v264.mixin;

import dev.chaosclient.v264.ChaosClient264;
import dev.chaosclient.v264.modules.ShulkerPeek264;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.ItemTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin264 extends Screen {
    @Shadow
    protected Slot hoveredSlot;

    protected AbstractContainerScreenMixin264(Component title) {
        super(title);
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void chaos$renderShulkerPreview(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || hoveredSlot == null
                || !client.player.containerMenu.getCarried().isEmpty()) return;

        ItemStack hoveredStack = hoveredSlot.getItem();
        if (hoveredStack.isEmpty() || !hoveredStack.is(ItemTags.SHULKER_BOXES)
                || !hoveredStack.has(DataComponents.CONTAINER)) return;

        if (ChaosClient264.MODULES.get("ShulkerPeek") instanceof ShulkerPeek264 module
                && module.isEnabled()) {
            double scaleX = client.getWindow().getGuiScaledWidth() / (double) client.getWindow().getWidth();
            double scaleY = client.getWindow().getGuiScaledHeight() / (double) client.getWindow().getHeight();
            int mouseX = (int) (client.mouseHandler.xpos() * scaleX);
            int mouseY = (int) (client.mouseHandler.ypos() * scaleY);
            module.renderHovered(graphics, client, hoveredStack, mouseX, mouseY,
                    client.getWindow().getGuiScaledWidth(), client.getWindow().getGuiScaledHeight());
        }
    }
}

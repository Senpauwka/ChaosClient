package dev.chaosclient.mixin.client;

import dev.chaosclient.ChaosClient;
import dev.chaosclient.modules.world.ShulkerPeekModule;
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
public abstract class AbstractContainerScreenMixin extends Screen {
    @Shadow
    protected Slot hoveredSlot;

    protected AbstractContainerScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void chaos$renderShulkerPreview(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float delta,
            CallbackInfo ci
    ) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || hoveredSlot == null
                || !client.player.containerMenu.getCarried().isEmpty()) {
            return;
        }

        ItemStack hoveredStack = hoveredSlot.getItem();
        if (hoveredStack.isEmpty() || !hoveredStack.is(ItemTags.SHULKER_BOXES)
                || !hoveredStack.has(DataComponents.CONTAINER)) {
            return;
        }

        if (ChaosClient.MODULES.getModule("ShulkerPeek") instanceof ShulkerPeekModule module
                && module.isEnabled()) {
            module.renderHovered(
                    graphics,
                    client,
                    hoveredStack,
                    mouseX,
                    mouseY,
                    this.width,
                    this.height
            );
        }
    }
}

package dev.chaosclient.legacy.mixin;

import dev.chaosclient.legacy.ChaosClient119;
import dev.chaosclient.legacy.core.LegacyModule;
import dev.chaosclient.legacy.modules.ShulkerPeek119;
import net.minecraft.block.Block;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin119 {
    @Shadow
    protected Slot focusedSlot;

    @Inject(method = "render", at = @At("TAIL"))
    private void chaos$renderShulkerPreview(
            MatrixStack matrices,
            int mouseX,
            int mouseY,
            float delta,
            CallbackInfo ci
    ) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || focusedSlot == null
                || !client.player.currentScreenHandler.getCursorStack().isEmpty()) {
            return;
        }

        ItemStack hoveredStack = focusedSlot.getStack();
        if (hoveredStack.isEmpty()
                || !(Block.getBlockFromItem(hoveredStack.getItem()) instanceof ShulkerBoxBlock)) {
            return;
        }

        LegacyModule module = ChaosClient119.MODULES.get("ShulkerPeek");
        if (module instanceof ShulkerPeek119 shulkerPeek && module.isEnabled()) {
            shulkerPeek.renderHovered(
                    client,
                    matrices,
                    hoveredStack,
                    mouseX,
                    mouseY,
                    client.getWindow().getScaledWidth(),
                    client.getWindow().getScaledHeight()
            );
        }
    }
}

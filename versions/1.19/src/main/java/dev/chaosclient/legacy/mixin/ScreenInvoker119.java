package dev.chaosclient.legacy.mixin;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Screen.class)
public interface ScreenInvoker119 {
    @Invoker("renderTooltip")
    void chaos$renderTooltip(MatrixStack matrices, ItemStack stack, int x, int y);
}

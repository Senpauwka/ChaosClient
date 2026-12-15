package dev.chaosclient.v264.mixin;

import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MouseHandler.class)
public interface MouseHandlerAccessor264 {
    @Accessor("isLeftPressed")
    boolean chaosclient$isLeftPressed();

    @Accessor("isMiddlePressed")
    boolean chaosclient$isMiddlePressed();

    @Accessor("isRightPressed")
    boolean chaosclient$isRightPressed();
}

package dev.chaosclient.mixin.client;

import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MouseHandler.class)
public interface MouseHandlerAccessor {
    @Accessor("isLeftPressed")
    boolean chaosclient$isLeftPressed();

    @Accessor("isMiddlePressed")
    boolean chaosclient$isMiddlePressed();

    @Accessor("isRightPressed")
    boolean chaosclient$isRightPressed();
}

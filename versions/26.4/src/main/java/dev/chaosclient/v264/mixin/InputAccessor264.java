package dev.chaosclient.v264.mixin;

import net.minecraft.client.input.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Input.class)
public interface InputAccessor264 {
    @Accessor("moveVector")
    void chaos$setMoveVector(Vec2 movement);
}

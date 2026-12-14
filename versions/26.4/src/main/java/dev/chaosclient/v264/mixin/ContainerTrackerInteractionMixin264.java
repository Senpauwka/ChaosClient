package dev.chaosclient.v264.mixin;

import dev.chaosclient.v264.modules.ContainerTracker264;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public abstract class ContainerTrackerInteractionMixin264 {
    @Inject(method = "useItemOn", at = @At("HEAD"))
    private void chaos$captureContainerClick(LocalPlayer player, InteractionHand hand,
                                             BlockHitResult blockHit,
                                             CallbackInfoReturnable<InteractionResult> cir) {
        ContainerTracker264 tracker = ContainerTracker264.getInstance();
        Minecraft client = Minecraft.getInstance();
        if (tracker != null && client.level != null) {
            tracker.capturePendingOpen(client.level, blockHit.getBlockPos());
        }
    }
}

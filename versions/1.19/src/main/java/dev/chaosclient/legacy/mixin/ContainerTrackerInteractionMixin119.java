package dev.chaosclient.legacy.mixin;

import dev.chaosclient.legacy.modules.ContainerTracker119;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class ContainerTrackerInteractionMixin119 {
    @Inject(method = "interactBlock", at = @At("HEAD"))
    private void chaos$rememberContainerClick(ClientPlayerEntity player, Hand hand,
                                                BlockHitResult hitResult,
                                                CallbackInfoReturnable<ActionResult> callbackInfo) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != player || client.world == null) {
            return;
        }

        ContainerTracker119.noteContainerInteraction(
                client, hitResult.getBlockPos(),
                client.world.getBlockState(hitResult.getBlockPos()));
    }
}

package dev.chaosclient.legacy.mixin;

import dev.chaosclient.legacy.modules.ContainerTracker119;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ContainerTrackerNetworkMixin119 {
    @Inject(method = "onBlockUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/NetworkThreadUtils;forceMainThread(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/listener/PacketListener;Lnet/minecraft/util/thread/ThreadExecutor;)V", shift = At.Shift.AFTER))
    private void chaos$captureServerBlockUpdate(BlockUpdateS2CPacket packet, CallbackInfo callbackInfo) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) {
            return;
        }

        BlockPos position = packet.getPos();
        BlockState previousState = client.world.getBlockState(position);
        ContainerTracker119.onServerBlockUpdate(
                client, position, previousState, packet.getState());
    }

    @Inject(method = "onChunkDeltaUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/NetworkThreadUtils;forceMainThread(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/listener/PacketListener;Lnet/minecraft/util/thread/ThreadExecutor;)V", shift = At.Shift.AFTER))
    private void chaos$captureServerChunkDelta(ChunkDeltaUpdateS2CPacket packet, CallbackInfo callbackInfo) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) {
            return;
        }

        packet.visitUpdates((position, newState) -> {
            BlockState previousState = client.world.getBlockState(position);
            ContainerTracker119.onServerBlockUpdate(
                    client, position, previousState, newState);
        });
    }

    @Inject(method = "onOpenScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/NetworkThreadUtils;forceMainThread(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/listener/PacketListener;Lnet/minecraft/util/thread/ThreadExecutor;)V", shift = At.Shift.AFTER))
    private void chaos$confirmContainerOpened(OpenScreenS2CPacket packet, CallbackInfo callbackInfo) {
        ContainerTracker119.onOpenScreenPacket(MinecraftClient.getInstance());
    }
}

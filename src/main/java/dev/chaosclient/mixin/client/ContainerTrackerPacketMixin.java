package dev.chaosclient.mixin.client;

import dev.chaosclient.modules.world.ContainerTrackerModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ContainerTrackerPacketMixin {
    @Inject(method = "handleBlockUpdate", at = @At("HEAD"))
    private void chaos$observeBlockUpdate(ClientboundBlockUpdatePacket packet, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        if (!client.isSameThread()) return;
        ClientLevel level = client.level;
        ContainerTrackerModule tracker = ContainerTrackerModule.getInstance();
        if (level == null || tracker == null) return;

        BlockPos pos = packet.getPos();
        BlockState oldState = level.getBlockState(pos);
        tracker.observeBlockUpdate(level, pos, oldState, packet.getBlockState());
    }

    @Inject(method = "handleChunkBlocksUpdate", at = @At("HEAD"))
    private void chaos$observeSectionUpdates(ClientboundSectionBlocksUpdatePacket packet, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        if (!client.isSameThread()) return;
        ClientLevel level = client.level;
        ContainerTrackerModule tracker = ContainerTrackerModule.getInstance();
        if (level == null || tracker == null) return;

        packet.runUpdates((pos, newState) -> {
            BlockState oldState = level.getBlockState(pos);
            tracker.observeBlockUpdate(level, pos, oldState, newState);
        });
    }

    @Inject(method = "handleOpenScreen", at = @At("TAIL"))
    private void chaos$confirmContainerOpen(ClientboundOpenScreenPacket packet, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        if (!client.isSameThread()) return;
        ContainerTrackerModule tracker = ContainerTrackerModule.getInstance();
        if (tracker != null) tracker.confirmOpenScreen(client);
    }
}

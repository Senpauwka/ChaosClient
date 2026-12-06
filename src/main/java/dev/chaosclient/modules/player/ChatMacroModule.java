package dev.chaosclient.modules.player;

import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import net.minecraft.client.Minecraft;

public final class ChatMacroModule extends ClientModule {
    private static final String[] MESSAGES = {
            "Кто-нибудь видел подозрительного крипера?",
            "Мне кажется, этот чанк только что моргнул.",
            "Кто поставил табличку «не смотреть вверх»?"
    };

    private int messageIndex;
    private int cooldownTicks;

    public ChatMacroModule() {
        super("ChatMacro", "Send a real, harmless public chat message with H", ModuleCategory.PLAYER);
    }

    @Override
    protected void onTick(Minecraft client) {
        if (cooldownTicks > 0) {
            cooldownTicks--;
        }
    }

    public void sendNextMessage(Minecraft client) {
        if (!isEnabled() || client.player == null || client.getConnection() == null || cooldownTicks > 0) {
            return;
        }

        client.getConnection().sendChat(MESSAGES[messageIndex]);
        messageIndex = (messageIndex + 1) % MESSAGES.length;
        cooldownTicks = 40;
    }
}

package dev.chaosclient.modules.trolling;

import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import net.minecraft.client.Minecraft;

public final class FakeChatModule extends ClientModule {
    private static final String[] MESSAGES = {
            "[Chaos] The creepers are discussing your location.",
            "[Chaos] Reality check: everything is probably fine.",
            "[Chaos] A suspicious potato has joined the game.",
            "[Chaos] Your luck has been temporarily relocated.",
            "[Chaos] The server is powered by miniature hamsters."
    };

    private int ticks;
    private int messageIndex;

    public FakeChatModule() {
        super("FakeChat", "Show harmless fake chat lines locally (not sent to the server)", ModuleCategory.TROLLING);
    }

    @Override
    protected void onEnable() {
        ticks = 0;
        messageIndex = 0;
    }

    @Override
    protected void onTick(Minecraft client) {
        if (client.player == null) {
            return;
        }

        ticks++;
        if (ticks >= 100) {
            ticks = 0;
            messageIndex = (messageIndex + 1) % MESSAGES.length;
        }
    }

    public String getCurrentMessage() {
        return MESSAGES[messageIndex];
    }
}

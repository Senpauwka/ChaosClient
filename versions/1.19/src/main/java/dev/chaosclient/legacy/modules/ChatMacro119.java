package dev.chaosclient.legacy.modules;

import dev.chaosclient.legacy.core.LegacyModule;
import net.minecraft.client.MinecraftClient;

public final class ChatMacro119 extends LegacyModule {
    private static final String[] MESSAGES = {
            "Кто-нибудь видел подозрительного крипера? Я ему не доверяю.",
            "Мне кажется, этот чанк только что моргнул.",
            "Кто поставил табличку «не смотреть вверх»?",
            "Технический перерыв: проверяю, не украли ли у меня удачу.",
            "Если я сейчас пропаду, считайте это тактическим отступлением.",
            "У меня есть план. Он пока не знает об этом.",
            "Всё идёт по плану. План просто секретный.",
            "Кто-нибудь видел мои блоки? Они были буквально здесь.",
            "Я не заблудился. Я исследую альтернативный маршрут.",
            "Проверка связи: криперы, не взрывайтесь.",
            "Этот сервер определённо хранит какие-то тайны.",
            "Мой инвентарь — это не хаос, а система хранения.",
            "Если услышите взрыв — это была проверка прочности.",
            "Сейчас будет очень умное действие. Наверное.",
            "Не отвлекайте, я пытаюсь выглядеть профессионально.",
            "У кого-нибудь есть запасной запасной план?"
    };

    private int index;
    private int cooldown;

    public ChatMacro119() {
        super("ChatMacro", false);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        if (cooldown > 0) {
            cooldown--;
        }
    }

    public void sendNextMessage(MinecraftClient client) {
        if (!isEnabled() || client.player == null || client.getNetworkHandler() == null
                || client.currentScreen != null || cooldown > 0) {
            return;
        }

        client.getNetworkHandler().sendChatMessage(MESSAGES[index]);
        index = (index + 1) % MESSAGES.length;
        cooldown = 40;
    }
}

package dev.chaosclient.v264.modules;

import dev.chaosclient.v264.core.ClientModule264;
import dev.chaosclient.v264.core.ModuleCategory264;
import net.minecraft.client.Minecraft;

public final class ChatMacro264 extends ClientModule264 {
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

    public ChatMacro264() {
        super("ChatMacro", "Send plain public chat lines with H", ModuleCategory264.PLAYER);
    }

    @Override
    protected void onTick(Minecraft client) {
        if (cooldown > 0) cooldown--;
    }

    public void sendNextMessage(Minecraft client) {
        if (!isEnabled() || client.player == null || client.getConnection() == null || cooldown > 0) return;
        client.getConnection().sendChat(MESSAGES[index]);
        index = (index + 1) % MESSAGES.length;
        cooldown = 40;
    }
}

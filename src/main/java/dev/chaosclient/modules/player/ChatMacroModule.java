package dev.chaosclient.modules.player;
import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import net.minecraft.client.Minecraft;
public final class ChatMacroModule extends ClientModule {
 private static final String[] MESSAGES={
  "§cКто-нибудь видел подозрительного крипера? §7Я ему не доверяю.","§bМне кажется, этот чанк только что моргнул.",
  "§dКто поставил табличку §f«не смотреть вверх»§d?","§6Технический перерыв: проверяю, не украли ли у меня удачу.",
  "§aЕсли я сейчас пропаду, считайте это тактическим отступлением.","§eУ меня есть план. §7Он пока не знает об этом.",
  "§5Всё идёт по плану. §8План просто секретный.","§bКто-нибудь видел мои блоки? §3Они были буквально здесь.",
  "§cЯ не заблудился. §7Я исследую альтернативный маршрут.","§aПроверка связи: §fкриперы, не взрывайтесь.",
  "§dЭтот сервер определённо хранит какие-то тайны.","§6Мой инвентарь — это не хаос, а система хранения.",
  "§3Если услышите взрыв — это была проверка прочности.","§eСейчас будет очень умное действие. §7Наверное.",
  "§cНе отвлекайте, я пытаюсь выглядеть профессионально.","§bУ кого-нибудь есть запасной запасной план?"
 };
 private int index,cooldown;
 public ChatMacroModule(){super("ChatMacro","Send colorful, harmless public chat lines with H",ModuleCategory.PLAYER);}
 @Override protected void onTick(Minecraft c){if(cooldown>0)cooldown--;}
 public void sendNextMessage(Minecraft c){
  if(!isEnabled()||c.player==null||c.getConnection()==null||cooldown>0)return;
  c.getConnection().sendChat(MESSAGES[index]);index=(index+1)%MESSAGES.length;cooldown=40;
 }
}
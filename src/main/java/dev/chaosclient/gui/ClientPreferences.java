package dev.chaosclient.gui;

import net.fabricmc.loader.api.FabricLoader;
import dev.chaosclient.core.ClientModule;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public final class ClientPreferences {
    private static final Properties DATA = new Properties();
    private static final List<Integer> TEMPLATES = new ArrayList<>();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("chaosclient.properties");
    private static String language = "en";
    private static int accent = 0xFFFF304F;
    private static int pendingAccent = accent;
    private static boolean minimapEnabled = true;

    static { load(); }
    private ClientPreferences() {}

    public static String text(String english, String russian) {
        return "ru".equals(language) ? russian : english;
    }
    public static String getLanguage() { return language; }
    public static void setLanguage(String value) {
        language = "ru".equals(value) ? "ru" : "en";
        save();
    }
    public static int getAccent() { return accent; }
    public static int getPendingAccent() { return pendingAccent; }
    public static void setPendingAccent(int color) { pendingAccent = 0xFF000000 | (color & 0xFFFFFF); }
    public static void adjustChannel(int channel, int amount) {
        int r=(pendingAccent>>16)&255, g=(pendingAccent>>8)&255, b=pendingAccent&255;
        if(channel==0)r=clamp(r+amount); else if(channel==1)g=clamp(g+amount); else b=clamp(b+amount);
        pendingAccent=0xFF000000|(r<<16)|(g<<8)|b;
    }
    public static void saveAccent() { accent=pendingAccent; save(); }
    public static void saveTemplate() {
        if(TEMPLATES.size()>=8)TEMPLATES.remove(0);
        TEMPLATES.add(pendingAccent); accent=pendingAccent; save();
    }
    public static void applyTemplate(int index) {
        if(index<0||index>=TEMPLATES.size())return;
        pendingAccent=TEMPLATES.get(index);accent=pendingAccent;save();
    }
    public static List<Integer> getTemplates() { return List.copyOf(TEMPLATES); }
    public static boolean isMinimapEnabled() { return minimapEnabled; }
    public static void setMinimapEnabled(boolean enabled) { minimapEnabled = enabled; save(); }

    public static String category(String key) {
        return switch(key) {
            case "Combat" -> text("Combat","Бой");
            case "Movement" -> text("Movement","Движение");
            case "World" -> text("World","Мир");
            case "Player" -> text("Player","Игрок");
            case "Trolling" -> text("Trolling","Троллинг");
            default -> key;
        };
    }
    public static String description(ClientModule module) {
        if (!"ru".equals(language)) return module.getDescription();
        return switch(module.getName()) {
            case "ProjectileAim" -> "Упреждение цели при стрельбе снарядами";
            case "TriggerBot" -> "Автоматическая атака цели в небольшом секторе прицела";
            case "AutoShield" -> "Автоматически поднимает щит при угрозе рядом";
            case "AutoSprint" -> "Автоматический бег при движении вперёд";
            case "AutoJump" -> "Автоматический прыжок при движении";
            case "WaterWalk" -> "Подъём к поверхности и движение по воде";
            case "MomentumRoll" -> "Направленный рывок с настраиваемой силой и перезарядкой";
            case "WallCling" -> "Удерживай Shift у стены, пробел — подъём";
            case "Coordinates" -> "Показывает текущие координаты";
            case "Direction" -> "Показывает направление взгляда";
            case "Scaffold" -> "Автоматически устанавливает блоки под ногами";
            case "AutoTool" -> "Выбирает лучший инструмент для добычи блока";
            case "ShulkerPeek" -> "Показывает содержимое шалкера без установки";
            case "ChatMacro" -> "Отправляет цветные реплики в игровой чат";
            case "Minimap" -> "Мини-карта местности и полноэкранный режим карты";
            case "Freecam" -> "Свободная камера без перемещения игрока";
            default -> module.getDescription();
        };
    }

    private static int clamp(int value) { return Math.max(0,Math.min(255,value)); }
    private static void load() {
        try {
            if(Files.exists(FILE))try(InputStream in=Files.newInputStream(FILE)){DATA.load(in);}
            language=DATA.getProperty("language","en");
            minimapEnabled=Boolean.parseBoolean(DATA.getProperty("minimap.enabled","true"));
            accent=(int)Long.parseLong(DATA.getProperty("accent","FFFF304F"),16);
            pendingAccent=accent;
            int count=Integer.parseInt(DATA.getProperty("template.count","0"));
            for(int i=0;i<Math.min(8,count);i++)TEMPLATES.add((int)Long.parseLong(DATA.getProperty("template."+i,"FFE53945"),16));
        } catch(Exception ignored) { language="en";accent=0xFFE53945;pendingAccent=accent;TEMPLATES.clear(); }
    }
    private static void save() {
        DATA.setProperty("language",language);
        DATA.setProperty("minimap.enabled",Boolean.toString(minimapEnabled));
        DATA.setProperty("accent",String.format("%08X",accent));
        DATA.setProperty("template.count",Integer.toString(TEMPLATES.size()));
        for(int i=0;i<TEMPLATES.size();i++)DATA.setProperty("template."+i,String.format("%08X",TEMPLATES.get(i)));
        try {
            Files.createDirectories(FILE.getParent());
            try(OutputStream out=Files.newOutputStream(FILE)){DATA.store(out,"Chaos Client preferences");}
        } catch(IOException ignored) {}
    }
}
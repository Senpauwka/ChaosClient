package dev.chaosclient.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ClientSettingsScreen extends Screen {
    private static final int[] PALETTE = {
            0xFFE53945,0xFFFF5252,0xFFFF7043,0xFFFFA726,
            0xFFFFD54F,0xFF9CCC65,0xFF26A69A,0xFF26C6DA,
            0xFF42A5F5,0xFF5C6BC0,0xFF7E57C2,0xFFAB47BC,
            0xFFEC407A,0xFFEEEEEE,0xFF9E9E9E,0xFF546E7A
    };
    private final Screen parent;

    public ClientSettingsScreen(Screen parent) {
        super(Component.literal("Chaos Client Settings"));
        this.parent=parent;
    }

    @Override protected void init() {
        int x=width/2-220, y=height/2-160;
        addRenderableWidget(Button.builder(Component.literal(ClientPreferences.text("Language: English","Язык: Русский")),b->{
            ClientPreferences.setLanguage(ClientPreferences.getLanguage().equals("en")?"ru":"en");refresh();
        }).bounds(x+14,y+42,190,22).build());
        addRenderableWidget(Button.builder(Component.literal(ClientPreferences.text("Accent: save color","Акцент: сохранить цвет")),b->{
            ClientPreferences.saveAccent();refresh();
        }).bounds(x+252,y+42,174,22).build());

        for(int i=0;i<PALETTE.length;i++){
            final int color=PALETTE[i];int px=x+16+(i%8)*51,py=y+82+(i/8)*35;
            addRenderableWidget(Button.builder(Component.literal("■").withStyle(style->style.withColor(color & 0xFFFFFF)),b->{ClientPreferences.setPendingAccent(color);refresh();})
                    .bounds(px,py,43,27).build());
        }

        for(int channel=0;channel<3;channel++){
            final int ch=channel;int row=y+164+channel*27;
            String name=channel==0?"R":channel==1?"G":"B";
            addRenderableWidget(Button.builder(Component.literal(name+" −"),b->{ClientPreferences.adjustChannel(ch,-16);refresh();})
                    .bounds(x+16,row,58,21).build());
            addRenderableWidget(Button.builder(Component.literal(name+" +"),b->{ClientPreferences.adjustChannel(ch,16);refresh();})
                    .bounds(x+84,row,58,21).build());
        }
        addRenderableWidget(Button.builder(Component.literal(ClientPreferences.text("Save as template","Сохранить шаблон")),b->{
            ClientPreferences.saveTemplate();refresh();
        }).bounds(x+252,y+164,174,24).build());

        var templates=ClientPreferences.getTemplates();
        for(int i=0;i<templates.size();i++){
            final int index=i;final int templateColor=templates.get(i);int tx=x+252+(i%2)*89,ty=y+196+(i/2)*25;
            addRenderableWidget(Button.builder(Component.literal("■ "+ClientPreferences.text("Theme "+(i+1),"Тема "+(i+1))).withStyle(style->style.withColor(templateColor & 0xFFFFFF)),b->{
                ClientPreferences.applyTemplate(index);refresh();
            }).bounds(tx,ty,82,21).build());
        }
        addRenderableWidget(Button.builder(Component.literal(ClientPreferences.text("Back","Назад")),b->onClose())
                .bounds(x+340,y+294,86,22).build());
    }

    private void refresh(){clearWidgets();init();}

    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta){
        int x=width/2-220,y=height/2-160;int accent=ClientPreferences.getAccent(),pending=ClientPreferences.getPendingAccent();
        g.fill(x,y,x+440,y+320,0xF0111117);g.fill(x,y,x+440,y+3,accent);
        super.extractRenderState(g,mx,my,delta);
        g.text(font,"⚙  "+ClientPreferences.text("CLIENT SETTINGS","НАСТРОЙКИ КЛИЕНТА"),x+14,y+14,0xFFFFFFFF,true);
        g.text(font,ClientPreferences.text("LANGUAGE","ЯЗЫК"),x+14,y+31,0xFFB8B8C0,false);
        g.text(font,ClientPreferences.text("ACCENT PALETTE","ПАЛИТРА АКЦЕНТА"),x+16,y+70,accent,true);
        g.fill(x+16,y+146,x+426,y+148,0xFF393941);
        g.text(font,ClientPreferences.text("CUSTOM RGB","СВОЙ ЦВЕТ RGB"),x+16,y+153,0xFFB8B8C0,true);
        g.text(font,String.format("#%06X",pending&0xFFFFFF),x+158,y+178,pending,true);
        g.fill(x+252,y+82,x+426,y+154,0xFF22222A);g.fill(x+252,y+82,x+426,y+85,pending);
        g.text(font,ClientPreferences.text("PREVIEW","ПРЕДПРОСМОТР"),x+264,y+99,0xFFFFFFFF,true);
        g.text(font,ClientPreferences.text("SAVED THEMES","СОХРАНЁННЫЕ ТЕМЫ"),x+252,y+184,0xFFB8B8C0,true);
        g.text(font,ClientPreferences.text("Up to 8 templates","До 8 шаблонов"),x+16,y+264,0xFF85858F,false);
    }

    @Override public void onClose(){Minecraft.getInstance().setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
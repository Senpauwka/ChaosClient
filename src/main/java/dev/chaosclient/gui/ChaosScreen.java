package dev.chaosclient.gui;

import dev.chaosclient.ChaosClient;
import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.List;

public final class ChaosScreen extends Screen {
    private ModuleCategory selectedCategory=ModuleCategory.PLAYER;
    private static final int PANEL_WIDTH=540,PANEL_HEIGHT=390;

    public ChaosScreen(){super(Component.literal("Chaos Client"));}

    @Override protected void init(){
        int left=(width-PANEL_WIDTH)/2,top=(height-PANEL_HEIGHT)/2;
        ModuleCategory[] categories=ModuleCategory.values();
        for(int i=0;i<categories.length;i++){
            ModuleCategory category=categories[i];
            addRenderableWidget(Button.builder(Component.literal(ClientPreferences.category(category.getDisplayName())),b->{
                selectedCategory=category;refresh();
            }).bounds(left+12+i*103,top+54,96,23).build());
        }
        addRenderableWidget(Button.builder(Component.literal("⚙"),b->Minecraft.getInstance().setScreen(new ClientSettingsScreen(this)))
                .bounds(left+492,top+12,32,25).build());
        List<ClientModule> modules=ChaosClient.MODULES.getModules(selectedCategory);
        int rowY=top+126;
        for(ClientModule module:modules){
            addRenderableWidget(Button.builder(Component.literal(module.getName()+"  "+(module.isEnabled()?"ON":"OFF")),b->{
                module.toggle();b.setMessage(Component.literal(module.getName()+"  "+(module.isEnabled()?"ON":"OFF")));
            }).bounds(left+14,rowY,158,26).build());
            rowY+=42;
        }
        addRenderableWidget(Button.builder(Component.literal(ClientPreferences.text("Module tuning","Настройка модулей")),b->
                Minecraft.getInstance().setScreen(new ModuleSettingsScreen(this)))
                .bounds(left+14,top+PANEL_HEIGHT-38,150,24).build());
        addRenderableWidget(Button.builder(Component.literal(ClientPreferences.text("Close","Закрыть")),b->onClose())
                .bounds(left+PANEL_WIDTH-104,top+PANEL_HEIGHT-38,90,24).build());
    }

    private void refresh(){clearWidgets();init();}

    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta){
        int left=(width-PANEL_WIDTH)/2,top=(height-PANEL_HEIGHT)/2,accent=ClientPreferences.getAccent();
        g.fill(left,top,left+PANEL_WIDTH,top+PANEL_HEIGHT,0xF0101016);
        g.fill(left,top,left+PANEL_WIDTH,top+4,accent);
        g.fill(left+12,top+88,left+PANEL_WIDTH-12,top+89,0xFF35353D);
        super.extractRenderState(g,mx,my,delta);
        g.text(font,"CHAOS CLIENT",left+16,top+15,0xFFFFFFFF,true);
        g.text(font,"2.2.0  /  BLACK-RED CLIENT",left+16,top+33,0xFFB5B5BE,false);
        g.text(font,ClientPreferences.text("CATEGORY: ","КАТЕГОРИЯ: ")+ClientPreferences.category(selectedCategory.getDisplayName()).toUpperCase(),left+16,top+101,accent,true);
        List<ClientModule> modules=ChaosClient.MODULES.getModules(selectedCategory);
        if(modules.isEmpty()){
            g.text(font,ClientPreferences.text("Nothing here yet.","Здесь пока пусто."),left+16,top+126,0xFFE0E0E0,false);
        }else{
            int y=top+132;
            for(ClientModule module:modules){
                String description=ClientPreferences.description(module);
                int maxWidth=PANEL_WIDTH-204;
                while(font.width(description)>maxWidth&&description.length()>4)description=description.substring(0,description.length()-2);
                if(!description.equals(ClientPreferences.description(module)))description+="…";
                g.text(font,description,left+184,y+7,0xFFE2E2E8,false);
                g.fill(left+14,y+33,left+PANEL_WIDTH-14,y+34,0xFF292930);
                y+=42;
            }
        }
        g.text(font,ClientPreferences.text("Right Shift: open/close","Right Shift: открыть/закрыть"),left+16,top+PANEL_HEIGHT-15,0xFF85858F,false);
    }

    @Override public boolean isPauseScreen(){return false;}
}
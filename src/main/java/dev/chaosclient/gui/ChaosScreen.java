package dev.chaosclient.gui;

import dev.chaosclient.ChaosClient;
import dev.chaosclient.analysis.SeedObservationStore;
import dev.chaosclient.modules.world.MinimapModule;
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
    private static final int MAX_WIDTH=540,MAX_HEIGHT=390;

    public ChaosScreen(){super(Component.literal("Chaos Client"));}
    private int panelWidth(){return Math.min(MAX_WIDTH,Math.max(360,width-12));}
    private int panelHeight(){return Math.min(MAX_HEIGHT,Math.max(320,height-12));}

    @Override protected void init(){
        int pw=panelWidth(),ph=panelHeight(),left=(width-pw)/2,top=(height-ph)/2;
        ModuleCategory[] categories=ModuleCategory.values();
        int categoryWidth=(pw-24-24)/5;
        for(int i=0;i<categories.length;i++){
            ModuleCategory category=categories[i];
            addRenderableWidget(Button.builder(Component.literal(ClientPreferences.category(category.getDisplayName())),b->{
                selectedCategory=category;refresh();
            }).bounds(left+12+i*(categoryWidth+6),top+54,categoryWidth,23).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Seed Analysis"),b->{
            Minecraft client = Minecraft.getInstance();
            if (client.level != null && client.player != null) {
                String worldIdentity = MinimapModule.seedWorldIdentity(client);
                if (worldIdentity != null) {
                    SeedObservationStore store = SeedObservationStore.open(
                            worldIdentity, client.level.dimension().toString());
                    client.setScreen(new SeedAnalysisScreen(this, store));
                }
            }
        }).bounds(left+pw-190,top+12,132,25).build());
        addRenderableWidget(Button.builder(Component.literal("⚙"),b->Minecraft.getInstance().setScreen(new ClientSettingsScreen(this)))
                .bounds(left+pw-48,top+12,32,25).build());
        List<ClientModule> modules=ChaosClient.MODULES.getModules(selectedCategory);
        int rowStep=Math.min(42,Math.max(27,(ph-166)/Math.max(1,modules.size())));
        int rowY=top+122;
        for(ClientModule module:modules){
            addRenderableWidget(Button.builder(Component.literal(module.getName()+"  "+(module.isEnabled()?"ON":"OFF")),b->{
                module.toggle();
                if (module.getName().equals("Minimap")) {
                    ClientPreferences.setMinimapEnabled(module.isEnabled());
                } else if (module.getName().equals("ContainerTracker")) {
                    ClientPreferences.setContainerTrackerEnabled(module.isEnabled());
                }
                b.setMessage(Component.literal(module.getName()+"  "+(module.isEnabled()?"ON":"OFF")));
            }).bounds(left+14,rowY,158,Math.min(26,rowStep-3)).build());
            rowY+=rowStep;
        }
        if (selectedCategory == ModuleCategory.MOVEMENT) {
            addRenderableWidget(Button.builder(Component.literal(ClientPreferences.text("Module tuning","Настройка модулей")),b->
                    Minecraft.getInstance().setScreen(new ModuleSettingsScreen(this)))
                    .bounds(left+14,top+ph-38,150,24).build());
        }
        addRenderableWidget(Button.builder(Component.literal(ClientPreferences.text("Close","Закрыть")),b->onClose())
                .bounds(left+pw-104,top+ph-38,90,24).build());
    }

    private void refresh(){clearWidgets();init();}

    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta){
        int pw=panelWidth(),ph=panelHeight(),left=(width-pw)/2,top=(height-ph)/2,accent=ClientPreferences.getAccent();
        g.fill(left,top,left+pw,top+ph,0xF0101016);
        g.fill(left,top,left+pw,top+4,accent);
        g.fill(left+12,top+88,left+pw-12,top+89,0xFF35353D);
        super.extractRenderState(g,mx,my,delta);
        g.text(font,"CHAOS CLIENT",left+16,top+15,0xFFFFFFFF,true);
        g.text(font,"2.2.0  /  BLACK-RED CLIENT",left+16,top+33,0xFFB5B5BE,false);
        g.text(font,ClientPreferences.text("CATEGORY: ","КАТЕГОРИЯ: ")+ClientPreferences.category(selectedCategory.getDisplayName()).toUpperCase(),left+16,top+101,accent,true);
        List<ClientModule> modules=ChaosClient.MODULES.getModules(selectedCategory);
        if(modules.isEmpty()){
            g.text(font,ClientPreferences.text("Nothing here yet.","Здесь пока пусто."),left+16,top+126,0xFFE0E0E0,false);
        }else{
            int rowStep=Math.min(42,Math.max(27,(ph-166)/Math.max(1,modules.size())));
            int y=top+122;
            for(ClientModule module:modules){
                String original=ClientPreferences.description(module),description=original;
                int maxWidth=pw-204;
                while(font.width(description)>maxWidth&&description.length()>4)description=description.substring(0,description.length()-2);
                if(!description.equals(original))description+="…";
                g.text(font,description,left+184,y+Math.max(4,(rowStep-9)/2),0xFFE2E2E8,false);
                g.fill(left+14,y+rowStep-2,left+pw-14,y+rowStep-1,0xFF292930);
                y+=rowStep;
            }
        }
        g.text(font,ClientPreferences.text("Right Shift: open/close","Right Shift: открыть/закрыть"),left+16,top+ph-15,0xFF85858F,false);
    }

    @Override public boolean isPauseScreen(){return false;}
}
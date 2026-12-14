package dev.chaosclient.v264.modules;

import dev.chaosclient.v264.core.ClientModule264;
import dev.chaosclient.v264.core.ModuleCategory264;

public final class InvMove264 extends ClientModule264 {
    public InvMove264() {
        super("InvMove", "Move while a supported inventory or container screen is open", ModuleCategory264.MOVEMENT);
        setEnabled(true);
    }
}

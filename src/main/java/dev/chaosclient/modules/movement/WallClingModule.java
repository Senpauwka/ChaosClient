package dev.chaosclient.modules.movement;
import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
public final class WallClingModule extends ClientModule {
 private static final double FALL=-0.075,CLIMB=0.19,KICK_H=0.72,KICK_V=0.68; private static final int KICK_CD=10;
 private int cooldown; private boolean repulsionEnabled=true;
 public WallClingModule(){super("WallCling","Cling to any contacted wall with Shift; hold Space to climb",ModuleCategory.MOVEMENT);}
 @Override protected void onTick(Minecraft c){
  if(cooldown>0)cooldown--;if(c.player==null||c.level==null||c.screen!=null)return;
  var p=c.player;if(p.onGround()||p.isSpectator()||p.isPassenger()||p.isInWater()||p.isInLava()||!p.horizontalCollision||!c.options.keyShift.isDown())return;
  Vec3 v=p.getDeltaMovement();
  // Space climbs; Space+W performs the optional kick.
  if(c.options.keyJump.isDown()){
   if(repulsionEnabled&&c.options.keyForward.isDown()&&cooldown==0){
    Vec3 away=new Vec3(-v.x,0,-v.z);if(away.lengthSqr()<0.0001){Vec3 look=p.getLookAngle();away=new Vec3(-look.x,0,-look.z);}
    if(away.lengthSqr()>0.0001){away=away.normalize();p.setDeltaMovement(away.x*KICK_H,KICK_V,away.z*KICK_H);cooldown=KICK_CD;return;}
   }
   p.setDeltaMovement(v.x*0.35,CLIMB,v.z*0.35);return;
  }
  p.setDeltaMovement(v.x*0.15,Math.max(v.y,FALL),v.z*0.15);
 }
 public boolean isRepulsionEnabled(){return repulsionEnabled;}
 public void toggleRepulsion(){repulsionEnabled=!repulsionEnabled;}
}
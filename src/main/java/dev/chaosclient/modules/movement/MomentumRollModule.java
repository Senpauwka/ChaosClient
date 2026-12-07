package dev.chaosclient.modules.movement;
import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
public final class MomentumRollModule extends ClientModule {
 private double rollDistance=2.10; private int configuredCooldownTicks=20; private int cooldownTicks;
 public MomentumRollModule(){super("MomentumRoll","Directional burst with adjustable distance and cooldown",ModuleCategory.MOVEMENT);}
 @Override protected void onTick(Minecraft client){if(cooldownTicks>0)cooldownTicks--;}
 public void performRoll(Minecraft client){
  if(!isEnabled()||client.player==null||client.level==null||client.screen!=null||cooldownTicks>0)return;
  var p=client.player;
  if(!p.onGround()||p.isSpectator()||p.isPassenger()||p.isInWater()||p.isInLava()||p.isUsingItem()||p.getFoodData().getFoodLevel()<=0||client.options.keyAttack.isDown())return;
  Vec2 input=p.input.getMoveVector(); Vec3 dir=new Vec3(input.x,0,input.y);
  if(dir.lengthSqr()<0.0001)dir=new Vec3(0,0,1);else dir=dir.normalize();
  dir=dir.yRot((float)Math.toRadians(-p.getYRot()));
  Vec3 v=p.getDeltaMovement(); Vec3 h=new Vec3(v.x+dir.x*rollDistance,0,v.z+dir.z*rollDistance);
  double cap=rollDistance+0.65;if(h.length()>cap)h=h.normalize().scale(cap);
  p.setDeltaMovement(h.x,v.y,h.z);cooldownTicks=configuredCooldownTicks;
 }
 public double getRollDistance(){return rollDistance;}
 public void adjustRollDistance(double d){rollDistance=Math.max(0.5,Math.min(6.0,rollDistance+d));}
 public double getConfiguredCooldownSeconds(){return configuredCooldownTicks/20.0;}
 public void adjustCooldownTicks(int d){configuredCooldownTicks=Math.max(0,Math.min(200,configuredCooldownTicks+d));}
}
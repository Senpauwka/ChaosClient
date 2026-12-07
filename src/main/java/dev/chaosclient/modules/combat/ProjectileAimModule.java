package dev.chaosclient.modules.combat;
import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
public final class ProjectileAimModule extends ClientModule {
 private static final double RANGE=64,ANGLE=55,FLIGHT=48;
 public ProjectileAimModule(){super("ProjectileAim","Lead moving players and mobs with bows and throwable projectiles",ModuleCategory.COMBAT);}
 @Override protected void onTick(Minecraft c){
  if(c.player==null||c.level==null||c.screen!=null)return;Player p=c.player;
  ProjectileProfile profile=profile(p.getMainHandItem(),p);if(profile==null||(!p.isUsingItem()&&!c.options.keyUse.isDown()))return;
  LivingEntity best=null;Aim bestAim=null;double scoreBest=Double.MAX_VALUE;
  for(LivingEntity t:c.level.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(RANGE),
   e->e!=p&&e.isAlive()&&!e.isSpectator()&&p.distanceToSqr(e)<=RANGE*RANGE&&p.hasLineOfSight(e))){
   Aim a=solve(p,t,profile);if(a==null)continue;double dy=wrap(a.yaw-p.getYRot()),dp=a.pitch-p.getXRot();
   double angle=Math.hypot(dy,dp);if(angle>ANGLE)continue;double score=angle+p.distanceTo(t)*0.002;
   if(score<scoreBest){scoreBest=score;best=t;bestAim=a;}
  }
  if(best==null||bestAim==null)return;
  p.setYRot(p.getYRot()+clamp(wrap(bestAim.yaw-p.getYRot()),-9,9));
  p.setXRot(p.getXRot()+clamp(bestAim.pitch-p.getXRot(),-7,7));
 }
 private ProjectileProfile profile(ItemStack s,Player p){
  if(s.is(Items.BOW)){if(!p.isUsingItem())return null;double charge=p.getTicksUsingItem()/20.0;double power=Math.min(1,(charge*charge+2*charge)/3);if(power<0.12)return null;return new ProjectileProfile(3*power,0.05);}
  if(s.is(Items.CROSSBOW))return new ProjectileProfile(3.15,0.05);
  if(s.is(Items.TRIDENT))return new ProjectileProfile(2.5,0.05);
  if(s.is(Items.SNOWBALL)||s.is(Items.EGG)||s.is(Items.ENDER_PEARL))return new ProjectileProfile(1.5,0.03);
  if(s.is(Items.SPLASH_POTION)||s.is(Items.LINGERING_POTION))return new ProjectileProfile(0.5,0.05);
  return null;
 }
 private Aim solve(Player p,LivingEntity t,ProjectileProfile f){
  Vec3 o=p.getEyePosition(),v=t.getDeltaMovement();double tx=t.getX(),ty=t.getY()+t.getBbHeight()*0.62,tz=t.getZ();
  double ticks=Math.sqrt(sq(tx-o.x)+sq(tz-o.z))/f.speed;
  for(int i=0;i<6;i++){
   if(!Double.isFinite(ticks)||ticks<=0||ticks>FLIGHT)return null;
   double x=tx+v.x*ticks,y=ty+v.y*ticks,z=tz+v.z*ticks,dx=x-o.x,dz=z-o.z,dist=Math.sqrt(dx*dx+dz*dz);
   if(dist<0.01)return null;double vy=y-o.y+0.5*f.gravity*ticks*ticks;
   double yaw=Math.toDegrees(Math.atan2(-dx,dz)),pitch=-Math.toDegrees(Math.atan2(vy,dist));
   double next=dist/(f.speed*Math.cos(Math.toRadians(pitch)));ticks=(ticks+next)*0.5;
   if(i==5)return new Aim((float)yaw,(float)pitch);
  }return null;
 }
 private static double sq(double x){return x*x;}
 private static float wrap(float a){a%=360;if(a>=180)a-=360;if(a< -180)a+=360;return a;}
 private static float clamp(float x,float min,float max){return Math.max(min,Math.min(max,x));}
 private record ProjectileProfile(double speed,double gravity){} private record Aim(float yaw,float pitch){}
}
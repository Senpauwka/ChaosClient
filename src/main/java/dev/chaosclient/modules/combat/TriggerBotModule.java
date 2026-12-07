package dev.chaosclient.modules.combat;
import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
public final class TriggerBotModule extends ClientModule {
 private static final float READY=0.98F;private static final double RANGE=4.4,ANGLE=18;
 public TriggerBotModule(){super("TriggerBot","Acquire and attack a nearby living target within a small aim cone",ModuleCategory.COMBAT);}
 @Override protected void onTick(Minecraft c){
  if(c.player==null||c.level==null||c.gameMode==null||c.screen!=null||c.player.isUsingItem()||!c.options.keyAttack.isDown())return;
  Player p=c.player;if(p.getAttackStrengthScale(0.5F)<READY)return;Vec3 look=p.getLookAngle().normalize();
  LivingEntity best=null;double bestScore=Double.NEGATIVE_INFINITY;
  for(LivingEntity t:c.level.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(RANGE),
   e->e!=p&&e.isAlive()&&!e.isSpectator()&&p.distanceToSqr(e)<=RANGE*RANGE&&p.hasLineOfSight(e))){
   Vec3 to=t.position().add(0,t.getBbHeight()*0.55,0).subtract(p.getEyePosition());if(to.lengthSqr()<0.0001)continue;
   double dot=look.dot(to.normalize());double a=Math.toDegrees(Math.acos(Math.max(-1,Math.min(1,dot))));if(a>ANGLE)continue;
   double score=dot-p.distanceTo(t)*0.0005;if(score>bestScore){bestScore=score;best=t;}
  }
  if(best!=null){c.gameMode.attack(p,best);p.swing(InteractionHand.MAIN_HAND);}
 }
}
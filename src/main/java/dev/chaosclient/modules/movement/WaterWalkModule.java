package dev.chaosclient.modules.movement;
import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
public final class WaterWalkModule extends ClientModule {
 public WaterWalkModule(){super("WaterWalk","Rise to the water surface and move across it without losing sprint momentum",ModuleCategory.MOVEMENT);}
 @Override protected void onTick(Minecraft c){
  if(c.player==null||c.level==null||c.player.isSpectator()||c.screen!=null||c.options.keyShift.isDown()||!c.player.isInWater())return;
  var p=c.player;BlockPos feet=BlockPos.containing(p.getX(),p.getBoundingBox().minY+0.05,p.getZ());double surface=Double.NaN;
  for(int i=0;i<16;i++){BlockPos pos=feet.above(i);FluidState fluid=c.level.getFluidState(pos);
   if(!fluid.is(FluidTags.WATER)){if(i>0)break;continue;}surface=pos.getY()+fluid.getHeight(c.level,pos);
  }
  if(!Double.isFinite(surface))return;double gap=surface-p.getBoundingBox().minY;Vec3 v=p.getDeltaMovement();
  if(gap>0.06){double lift=Math.max(0.08,Math.min(0.28,gap*0.35));p.setDeltaMovement(v.x,Math.max(v.y,lift),v.z);return;}
  p.setDeltaMovement(v.x,0,v.z);p.setOnGround(true);
 }
}
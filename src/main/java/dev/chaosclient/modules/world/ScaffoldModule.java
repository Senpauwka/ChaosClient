package dev.chaosclient.modules.world;
import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
public final class ScaffoldModule extends ClientModule {
 private static final int DELAY = 3;
 private static final Direction[] ORDER = {
  Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP
 };
 private int cooldown;

 public ScaffoldModule() {
  super("Scaffold", "Place blocks in the block cell directly below your feet while moving", ModuleCategory.WORLD);
 }
 @Override protected void onTick(Minecraft c){
  if (cooldown > 0) {
   cooldown--;
   return;
  }
  if (c.player == null || c.level == null || c.gameMode == null || c.getConnection() == null
    || c.screen != null || c.player.isSpectator() || c.player.hasVehicle()
    || c.player.isUsingItem() || c.options.keyUse.isDown()) return;
  var p = c.player;
  if (!p.input.hasForwardImpulse() || p.isShiftKeyDown() || p.getDeltaMovement().y > 0.08D) return;
  int y=(int)Math.floor(p.getBoundingBox().minY)-1;BlockPos horizontal=BlockPos.containing(p.getX(),0,p.getZ());
  BlockPos target=new BlockPos(horizontal.getX(),y,horizontal.getZ());
  if(!c.level.getBlockState(target).canBeReplaced())return;
  int old=p.getInventory().getSelectedSlot(),slot=findBlock(old,p);if(slot<0)return;
  BlockHitResult hit=findHit(c,target);if(hit==null)return;
  try{p.getInventory().setSelectedSlot(slot);c.getConnection().send(new ServerboundSetCarriedItemPacket(slot));
   var result = c.gameMode.useItemOn(p, InteractionHand.MAIN_HAND, hit);
   if (result.consumesAction()) {
    p.swing(InteractionHand.MAIN_HAND);
    cooldown = DELAY;
   }
  }finally{p.getInventory().setSelectedSlot(old);if(old!=slot)c.getConnection().send(new ServerboundSetCarriedItemPacket(old));}
 }
 private int findBlock(int selected,net.minecraft.world.entity.player.Player p){
  if(valid(p.getInventory().getItem(selected)))return selected;
  for(int i=0;i<9;i++)if(valid(p.getInventory().getItem(i)))return i;return -1;
 }
 private boolean valid(ItemStack s){return !s.isEmpty()&&s.getItem() instanceof BlockItem;}
 private BlockHitResult findHit(Minecraft c,BlockPos target){
  for (Direction d : ORDER) {
   BlockPos support = target.relative(d);
   var state = c.level.getBlockState(support);
   Direction face = d.getOpposite();
   if (state.isAir() || !state.isFaceSturdy(c.level, support, face)) continue;Vec3 pos=Vec3.atCenterOf(support).add(face.getStepX()*0.5,face.getStepY()*0.5,face.getStepZ()*0.5);
   return new BlockHitResult(pos,face,support,false);
  }return null;
 }
}
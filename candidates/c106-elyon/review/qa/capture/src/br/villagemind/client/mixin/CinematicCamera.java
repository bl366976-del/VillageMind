package br.villagemind.client.mixin;

import br.villagemind.client.ClientSolarDemo;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Native renderer camera only: does not move, attack, spawn or change the player or any entity. */
@Mixin(Camera.class)
public abstract class CinematicCamera {
 @Shadow protected abstract void setPosition(Vec3 p);
 @Shadow protected abstract void setRotation(float yaw,float pitch);
 @Shadow private boolean detached;
 @Inject(method="update",at=@At(value="INVOKE",target="Lnet/minecraft/client/Camera;alignWithEntity(F)V",shift=At.Shift.AFTER))
 private void applyNativeShot(DeltaTracker delta,CallbackInfo ci){
  var shot=ClientSolarDemo.cinematic;
  if(shot==null||!ClientSolarDemo.capture)return;
  var pos=shot.position();var aim=shot.aim();var v=aim.subtract(pos);
  float yaw=(float)(Math.toDegrees(Math.atan2(v.z,v.x))-90);
  float pitch=(float)-Math.toDegrees(Math.atan2(v.y,Math.hypot(v.x,v.z)));
  detached=true;
  setPosition(pos);
  setRotation(yaw,pitch);
 }
}

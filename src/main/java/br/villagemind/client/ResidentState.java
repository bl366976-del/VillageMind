package br.villagemind.client;

import br.villagemind.Gesture;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

final class ResidentState extends HumanoidRenderState {
  int face, phase;
  boolean refusing, airborne;
  boolean hatFree = true;
  String outfit = "none";
  Gesture gesture = Gesture.IDLE;
  float elapsed;
}

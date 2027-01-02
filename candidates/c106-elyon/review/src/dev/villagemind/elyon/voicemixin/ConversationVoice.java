package dev.villagemind.elyon.voicemixin;
import dev.villagemind.elyon.Elyon;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(targets="br.villagemind.Conversation",remap=false)
abstract class ConversationVoice {
 @Inject(method="chat",at=@At("HEAD"),cancellable=true,remap=false)
 private void vm106$story(ServerPlayer p,Villager v,@Coerce Object journal,String line,long tick,CallbackInfoReturnable<String> ci){
  String result=Elyon.answer(p,v,line);if(result!=null)ci.setReturnValue(result);
 }
 @Inject(method="chat",at=@At("RETURN"),remap=false)
 private void vm106$voice(ServerPlayer p,Villager v,@Coerce Object journal,String line,long tick,CallbackInfoReturnable<String> ci){
  String text=ci.getReturnValue();
  if(text==null||text.isBlank())return;
  String lo=text.toLowerCase(java.util.Locale.ROOT);
  Elyon.speak(v,lo.contains("?")?"question":lo.contains("não")?"no":lo.contains("obrigad")?"love":lo.contains("perigo")?"fear":lo.contains("!")?"surprise":"yes",text);
 }
}

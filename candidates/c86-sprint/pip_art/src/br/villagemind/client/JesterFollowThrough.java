package br.villagemind.client;
import net.minecraft.client.model.geom.ModelPart;
/**
 * Original hat fabric/bell follow-through, strictly optical. The existing C60
 * captured pose remains the sole movement event input (no timers, no guesses
 * about attacks, no server/audio changes). Eye/mask rig not affected.
 */
public final class JesterFollowThrough {
 private JesterFollowThrough(){}
 public record Swing(float x,float y,float z,float bellX,float bellY,float bellZ){}
 static float sin(float v){return (float)Math.sin(v);}
 static float unit(float v){return Float.isFinite(v)?Math.clamp(v,0,1):0;}
 static float finite(float v){return Float.isFinite(v)?v:0;}
 public static Swing sample(JesterRenderer.State s,JesterElasticMotion.Pose p,int tail){
  float age=finite(s.ageInTicks),walk=unit(s.walkAnimationSpeed)*(1-p.lock());
  float phase=finite(s.walkAnimationPos)*.6662f;
  float side=tail==0?-1:tail==1?1:0;
  // Base movement naturally trails foot contact. During chest/knee it follows
  // laughter and impacts with alternating secondary phase; compression fans
  // the fabric and spring pulls it back. Captured pose channel continuity also
  // applies on interrupted gesture and stage transition.
  float idle=.024f*sin(age*.11f+tail*1.7f);
  float laugh=.055f*p.chest()*sin(age*.83f-tail*.43f)
             +.072f*p.knee()*sin(age*.91f-tail*.63f);
  float bounce=.110f*p.tuck()-.095f*p.spring();
  float follow=.070f*p.spring()*sin(age*.63f-tail*.56f);
  float roll=side*(idle+.060f*walk*sin(phase-.52f)+laugh+bounce+follow);
  float pitch=.022f*sin(age*.125f+tail*.8f)+.047f*walk*sin(phase-.80f+tail*.53f)
              +p.tuck()*.045f-p.spring()*.071f+ laugh*.48f;
  if(tail==2){pitch+=.070f*p.tuck()-.070f*p.spring();roll=.055f*walk*sin(phase-.85f)+laugh*.54f;}
  float yaw=.018f*sin(age*.071f+tail*2)+p.point()*side*.035f;
  // Bell lags the fabric, partially countersteers, then settles; bounds retain mounting overlap.
  float bellPitch=-pitch*.55f+.039f*walk*sin(phase-1.23f+tail*.53f)
                  +.042f*(p.chest()+p.knee())*sin(age*.79f-tail*.9f);
  float bellRoll=-roll*.47f+side*.076f*p.spring()*sin(age*.60f-tail*.95f)
                 +side*.026f*walk*sin(phase-1.02f);
  return new Swing(pitch,yaw,roll,bellPitch,-yaw*.3f,bellRoll);
 }
 public static void apply(ModelPart head,JesterRenderer.State s){
  JesterElasticMotion.Pose p=s.elasticPose!=null?s.elasticPose:JesterElasticMotion.sample(s,0);
  String[] names={"hat_l","hat_r","hat_back"},bells={"bell_l","bell_r","bell_back"};
  for(int i=0;i<3;i++){
   var tail=head.getChild(names[i]);var bell=tail.getChild(bells[i]);var v=sample(s,p,i);
   tail.setRotation(v.x,v.y,v.z);bell.setRotation(v.bellX,v.bellY,v.bellZ);
  }
 }
}

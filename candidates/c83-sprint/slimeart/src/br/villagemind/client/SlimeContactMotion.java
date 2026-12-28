package br.villagemind.client;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Collections;
import java.util.Map;
import br.villagemind.ExpandedSlime;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;

/** A contact-timed elastic recoil only for the 15 expanded voxel gels.
 * No entity position, physical hitbox, AI, attributes, cooldowns, or texture
 * is modified. All envelope phases are pure in fractional native tick time.
 * The existing material gait, blinks, silhouette and server action clip remain. */
public final class SlimeContactMotion {
    private SlimeContactMotion(){}
    public static final int CAPACITY=4;
    /** A history is allocated only when a real eligible client contact occurs.
     * Four completed contacts cover a >7 tick horizon even at the theoretical
     * minimum of one landing per two client ticks. No render-FPS state. */
    public static final class History {
        private final int[] landings=new int[CAPACITY], lifts=new int[CAPACITY];
        public History(){Arrays.fill(landings,Integer.MIN_VALUE);Arrays.fill(lifts,Integer.MIN_VALUE);}
        private static void record(int[] a,int tick) {
            if(tick<0||a[0]==tick)return;
            if(a[0]!=Integer.MIN_VALUE&&tick<a[0])Arrays.fill(a,Integer.MIN_VALUE);
            System.arraycopy(a,0,a,1,a.length-1);a[0]=tick;
        }
        public void recordLanding(int tick){record(landings,tick);}
        public void recordLift(int tick){record(lifts,tick);}
        public int lastLanding(){return landings[0];}
        public int lastLift(){return lifts[0];}
    }
    /** Implemented once by an optional client-only mixin to the native gel entity. */
    public interface Carrier { History vm$contactHistory(); }
    public record Score(double pressWidth,double compression,double reboundStart,double duration,
                        double rebound,double settle,double liftWidth,double launch,
                        double lateral,double accessory) {}
    public record Signal(double vertical,double lateral,double lagX,double lagZ) {
        public static final Signal ZERO=new Signal(0,0,0,0);
    }
    private static final Map<String,Score> SCORES;
    static {
        Map<String,Score> m=new LinkedHashMap<>();
        // Explicit timing/impulse signatures. Heavy masses stay down longer; thin
        // air/fire-like gels recoil earlier. These are not speed-shifted copies.
        m.put("snow_slime",new Score(2.8,.20,1.4,5.4,.135,.028,3.5,.095,.052,.042));
        m.put("electric_slime",new Score(1.5,.17,.75,3.5,.19,.035,2.1,.155,.047,.080));
        m.put("obsidian_slime",new Score(3.7,.26,2.4,7.1,.105,.045,4.0,.063,.035,.025));
        m.put("crystal_bloom_slime",new Score(2.2,.18,1.3,5.9,.16,.023,3.2,.115,.064,.043));
        m.put("cactus_slime",new Score(2.0,.18,1.05,5.0,.145,.038,3.8,.138,.068,.055));
        m.put("pumpkin_slime",new Score(3.2,.255,1.8,6.4,.13,.058,3.2,.105,.069,.045));
        m.put("coral_slime",new Score(2.4,.19,1.35,5.8,.16,.042,3.0,.12,.085,.065));
        m.put("shell_slime",new Score(3.8,.23,2.5,7.3,.105,.055,4.4,.075,.070,.026));
        m.put("wind_slime",new Score(1.25,.11,.55,3.8,.21,.019,2.6,.18,.054,.079));
        m.put("ink_slime",new Score(3.3,.28,2.05,7.0,.125,.075,3.8,.09,.094,.055));
        m.put("sap_slime",new Score(3.0,.205,2.22,6.7,.135,.055,4.5,.165,.073,.038));
        m.put("bread_slime",new Score(3.6,.265,2.3,7.2,.13,.065,3.8,.078,.079,.032));
        m.put("lunar_slime",new Score(2.5,.16,1.35,6.2,.175,.027,3.5,.145,.065,.069));
        m.put("gold_slime",new Score(3.5,.22,2.2,6.9,.105,.042,4.2,.067,.046,.031));
        m.put("titan_slime",new Score(4.0,.29,2.6,7.6,.14,.070,4.8,.075,.064,.034));
        SCORES=Collections.unmodifiableMap(m);
    }
    public static Map<String,Score> scores(){return SCORES;}
    public static boolean eligible(AbstractCubeMob e){return e instanceof ExpandedSlime&&e.level().isClientSide();}
    // Native AbstractCubeMob.tick RETURN: targetSquish has just been multiplied by .6.
    // Exact negative/positive impulses correspond respectively to its landing/takeoff branches.
    public static boolean landing(float target){return Float.isFinite(target)&&Math.abs(target-(-.5f*.6f))<=1e-6f;}
    public static boolean lifting(float target){return Float.isFinite(target)&&Math.abs(target-.6f)<=1e-6f;}
    public static void observe(History history,int tick,float target) {
        if(history==null)return;
        if(landing(target))history.recordLanding(tick);
        else if(lifting(target))history.recordLift(tick);
    }
    private static double pulse(double t,double start,double width) {
        double u=(t-start)/width;
        if(!Double.isFinite(u)||u<=0||u>=1)return 0;
        double y=Math.sin(Math.PI*u);return y*y;
    }
    private static double elapsed(int tick,int event,float dt) {
        if(event==Integer.MIN_VALUE||tick<event)return -1;
        return (long)tick-event+Math.clamp(dt,0f,1f);
    }
    public static Signal sample(String id,History h,int tick,float dt,int seed) {
        Score s=SCORES.get(id);if(s==null||h==null||!Float.isFinite(dt))return Signal.ZERO;
        double y=0,x=0,sx=0,sz=0;
        // A stable mirror per entity gives variation without resetting the curve.
        int flip=((seed*0x9e3779b9)>>>27&1)==0?1:-1;
        for(int event:h.landings){
            double t=elapsed(tick,event,dt);if(t<0||t>=s.duration)continue;
            double press=pulse(t,0,s.pressWidth), rebound=pulse(t,s.reboundStart,s.duration-s.reboundStart);
            double settle=pulse(t,s.duration*.63,s.duration*.37);
            double following=pulse(t,s.pressWidth*.45,s.duration-s.pressWidth*.45);
            y+=-s.compression*press+s.rebound*rebound-s.settle*settle;
            x+=flip*s.lateral*(.55*press-.8*rebound+.24*settle);
            sx+=s.accessory*(-.42*press+.95*following-.35*settle);
            sz+=flip*s.accessory*(.55*following-.58*rebound+.55*settle);
        }
        for(int event:h.lifts){
            double t=elapsed(tick,event,dt);if(t<0||t>=s.liftWidth)continue;
            double rise=pulse(t,0,s.liftWidth*.72);
            double trailing=pulse(t,s.liftWidth*.36,s.liftWidth*.64);
            y+=s.launch*(rise-.28*trailing);
            x+=flip*s.lateral*(.24*rise-.28*trailing);
            sx+=s.accessory*(.32*rise-.65*trailing);
            sz+=flip*s.accessory*(.22*rise-.43*trailing);
        }
        return y==0&&x==0&&sx==0&&sz==0?Signal.ZERO:new Signal(y,x,sx,sz);
    }
    /** C1 soft addition in log space; exactly identity at zero response,
     * smooth bounded derivative at both signs, no clipping discontinuity. */
    private static double bounded(double base,double add,double limit){
        if(add==0)return base;
        double margin=add>0?limit-base:limit+base;
        if(margin<=1e-6)return base;
        return base+margin*Math.tanh(add/margin);
    }
    private static double weight(float action){
        double w=Float.isFinite(action)?1-Math.clamp(Math.abs(action)/.16f,0f,1f):0;
        return w*w*(3-2*w);
    }
    /** Secondary contact lag is visible in the accepted 15 gel silhouettes via
     * shared body shear. They deliberately have no detachable accessory parts;
     * this bends both solid and translucent layers together, with zero floor
     * displacement and no change of actual shape/eye/UV construction. */
    public static SlimeMotionProfiles.Lean lean(SlimeMotionProfiles.Lean base,SlimeMotionProfiles.Pose p,
              Signal signal,float action,float width,float height){
        if(signal.equals(Signal.ZERO)||!Float.isFinite(width)||!Float.isFinite(height)||width<=0||height<=0)return base;
        double w=weight(action);if(w<=0)return base;
        double h=width/(2d*height);
        double limitX=Math.min(.27,h*Math.max(.025,1.255-p.scaleX()));
        double limitZ=Math.min(.27,h*Math.max(.025,1.255-p.scaleZ()));
        double x=bounded(base.xByY(),w*signal.lagX*h*1.60,limitX);
        double z=bounded(base.zByY(),w*signal.lagZ*h*1.60,limitZ);
        return new SlimeMotionProfiles.Lean((float)x,(float)z);
    }
    public static SlimeMotionProfiles.Pose compose(SlimeMotionProfiles.Pose base,Signal signal,float action){
        if(signal.equals(Signal.ZERO))return base;
        // The existing server-event windup/release/utility/feed/evolution clip has
        // visual priority. Only low-action magnitude allows the new contact recoil.
        double weight=weight(action);
        if(weight<=0)return base;
        double y=bounded(Math.log(base.scaleY()),weight*signal.vertical,.238);
        double x=bounded(.5*Math.log(base.scaleX()/base.scaleZ()),weight*signal.lateral,.094);
        double sx=bounded(base.secondaryX(),weight*signal.lagX,.079);
        double sz=bounded(base.secondaryZ(),weight*signal.lagZ,.079);
        return new SlimeMotionProfiles.Pose((float)Math.exp(-y*.5+x),(float)Math.exp(y),(float)Math.exp(-y*.5-x),
             base.blink(),(float)sx,(float)sz,base.secondaryPhase());
    }
}

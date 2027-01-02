package dev.villagemind.elyon;

import java.util.function.Function;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Pose;

/** Authored poses and two-bone sleeve solve. Coordinates are local to the thorax in model pixels. */
final class ElyonModel extends EntityModel<ElyonRenderer.State> {
    private final Function<String,ModelPart> lookup;
    private static final String[] SIDE={"r","l"};
    private static final float TAU=6.2831853f;
    private static float sin(float x){return (float)Math.sin(x);}
    private static float cos(float x){return (float)Math.cos(x);}
    private static float sq(float x){return x*x;}
    private static float ease(float x){x=Math.clamp(x,0f,1f);return x*x*(3f-2f*x);}
    private static float clamp(float x,float min,float max){return Math.clamp(x,min,max);}
    private static float len(float a,float b,float c){return (float)Math.sqrt(a*a+b*b+c*c);}
    ElyonModel(){
        super(ElyonMesh.bake());
        lookup=root.createPartLookup();
    }
    private ModelPart p(String key){return lookup.apply(key);}
    private void aim(ModelPart bone,float x,float y,float z,float dx,float dy,float dz,float rest){
        bone.setPos(x,y,z);
        bone.setRotation((float)Math.atan2(dz,Math.hypot(dx,dy)),0,-(float)Math.atan2(dx,dy));
        bone.yScale=clamp(len(dx,dy,dz)/rest,.79f,1.14f);
    }
    private void arm(String id,int side,float x,float y,float z,float turn,float flex){
        float sx=4.65f*side,sy=-8.49f;
        float dx=x-sx,dy=y-sy,dz=z;
        float distance= Math.max(.001f,len(dx,dy,dz));
        dx/=distance;dy/=distance;dz/=distance;
        distance= Math.min(distance,9.78f);
        x=sx+dx*distance;y=sy+dy*distance;z=dz*distance;
        // Project a low, lateral pole onto the elbow plane.
        float a=.83f*side,b=1f,c=.16f;
        float dot=a*dx+b*dy+c*dz;
        a-=dot*dx;b-=dot*dy;c-=dot*dz;
        float offset=(float)Math.sqrt(Math.max(0,4.36f*4.36f-distance*distance*.25f))/Math.max(.001f,len(a,b,c));
        float ex=(sx+x)*.5f+a*offset,ey=(sy+y)*.5f+b*offset,ez=z*.5f+c*offset;
        aim(p("arm"+id),sx,sy,0,ex-sx,ey-sy,ez,4.31f);
        aim(p("fore"+id),ex,ey,ez,x-ex,y-ey,z-ez,4.50f);
        var hand=p("hand"+id);
        hand.setPos(x,y,z);
        hand.setRotation(-.18f,0,turn);
        p("fingers"+id).xRot=flex;
    }
    @Override public void setupAnim(ElyonRenderer.State s){
        resetPose();
        var action=s.music;
        if(action==null) return;
        String m=action.motion()==null?"idle":action.motion();
        String full=m;
        int split=m.indexOf('_');if(split>0)m=m.substring(0,split);
        float t=s.ageInTicks*.05f,sec=action.seconds(),beat=action.beat();
        float met=beat*TAU,sw=sin(met/2),pulse=cos(met);
        float enter=ease(sec/.34f),phase=sin(sec*3.1f),drift=sin(t*1.76f);
        boolean fear=m.equals("afraid")||m.equals("flee")||s.hasRedOverlay;
        boolean dance=m.equals("dance")||m.equals("spin");
        boolean sleep=s.hasPose(Pose.SLEEPING);
        boolean playing=(action.track()>0||m.equals("play")||m.equals("sing"))&&!fear&&!sleep;
        boolean book=(m.equals("read")||m.equals("write"))&&!playing;
        boolean far=s.distanceToCameraSq>28*28;
        boolean tiny=s.distanceToCameraSq>47*47;
        float walk=clamp(s.walkAnimationSpeed,0,1.15f),step=s.walkAnimationPos*.6662f;
        float str=sin(step)*walk,raised=s.airborne&&!s.isInWater&&!sleep?1:0;
        var hips=p("hips");var spine=p("spine");var head=p("head");
        hips.y+=.21f*Math.abs(str)+.33f*raised;
        hips.yRot=.112f*str;
        spine.yRot=-hips.yRot*1.44f+(playing?.086f*sw:.04f*drift);
        spine.y-=.088f*drift;
        spine.xRot=.04f*walk+.12f*raised-.017f*drift;
        spine.zRot=.024f*sin(1.13f*t)+(playing?.055f*sw:0);
        head.xRot=clamp(s.xRot*.0125f,-.5f,.5f)+.024f*drift;
        head.yRot=clamp(s.yRot*.0138f,-.93f,.93f);
        head.zRot=.021f*sin(t*1.51f);
        float brow=0,lift=0,tilt=0,eyeSize=1,lip=.08f,cheek=0;
        float rx=-4.79f,ry=.14f,rz=-.88f-3.1f*str,rotR=.14f;
        float lx=4.93f,ly=.11f,lz=-1.05f+3.1f*str,rotL=-.17f;
        float center=1.28f+.24f*sin(sec*5.7f);
        float skip=0;
        switch(m){
            case "bow" -> {
                float bow=ease(sec/.61f)*(1-ease((sec-.91f)/.78f));
                spine.xRot+=.88f*bow;head.xRot+=.24f*bow;hips.z+=1.36f*bow;
                rx=-.8f;ry=-5.25f;rz=-3.14f;rotR=-1.31f;lx=7.8f;ly=-3; lz=1.3f;
                eyeSize=1-.91f*bow;
            }
            case "laugh" -> {
                head.xRot-=.22f+.12f*sin(13*t);spine.y+=.19f*sin(t*12);
                eyeSize=.13f; lip=.39f;rx=-1.39f;ry=-10.64f;rz=-4.88f;rotR=-2.56f;
                lx=2.83f;ly=-2.87f;lz=-2.22f;rotL=1.33f;
            }
            case "wink" -> {lift=.52f;tilt=.17f;cheek=1;lip=.31f;}
            case "sigh","tired" -> {
                spine.xRot+=.12f+.07f*phase;head.xRot+=.31f;eyeSize=.48f;
                brow=.18f;lip=-.24f;ly=.31f;ry=.25f;
            }
            case "salute" -> {
                rx=-6.93f;ry=-12.77f+.41f*phase;rz=-3.65f;rotR=3+.44f*sin(sec*8);lip=.26f;
            }
            case "talk" -> {
                lift=.32f;head.xRot+=.08f*sin(4*t);rx=-4.31f+phase;ry=-4.02f+phase*.75f;rz=-5.46f;
                rotR=-1.92f+phase*.4f;
            }
            case "shrug" -> {
                rx=-8.42f;lx=8.42f;ry=ly=-7.55f+phase*.62f;rz=lz=-3.81f;
                rotR=2.58f;rotL=-rotR;lift=.65f;tilt=.14f;
            }
            case "point" -> {rx=-3.8f;ry=-7.23f;rz=-9.21f;rotR=-1.17f;lift=.44f;}
            case "listen" -> {
                tilt=-.21f;head.yRot+=.24f;head.xRot+=.08f*pulse;lx=4.93f;ly=-11.63f;lz=-2.08f;rotL=3.0f;
            }
            case "gaze" -> {head.xRot-=.41f;tilt=-.08f;eyeSize=.79f;}
            case "smile" -> {lip=.32f;cheek=1;eyeSize=.83f;tilt=.14f;}
            case "shy" -> {
                head.yRot-=.44f;head.xRot+=.28f;cheek=1;
                lx=1.38f;rx=-1.14f;ly=ry=-1.7f;lz=rz=-3.56f;rotL=.83f;rotR=-.79f;
            }
            case "cry" -> {
                head.xRot+=.29f;spine.xRot+=.19f;eyeSize=.13f;brow=.28f;lip=-.3f;
                rx=-2.62f+sin(t*4)*.43f;ry=-11.68f;rz=-4.32f;rotR=-2.9f;
            }
            case "proud" -> {
                tilt=.1f;head.xRot-=.22f;lift=.44f;spine.xRot-=.12f;
                lx=3.22f;ly=-2.3f;lz=-1.76f;rotL=1.46f;lip=.26f;
            }
            case "angry" -> {brow=-.31f;eyeSize=.71f;lip=-.31f;spine.xRot+=.2f;head.xRot+=.1f;}
            case "afraid","flee" -> {
                head.yRot+=.31f*sin(3.92f*t);brow=.23f;eyeSize=1.21f;spine.xRot+=.25f;
                ry=ly=-4.36f;rx=-3.86f;lx=3.61f;rz=-4.21f-str*3.4f;lz=-4.88f+str*3.56f;
            }
            case "dance","spin" -> {
                float style=(full.hashCode()&7)*.055f;
                float tempo=action.beat()>0?met:sec*TAU*(1.54f+style);
                float sway=sin(tempo*.5f);
                hips.x=1.21f*sway;hips.y-=.54f*Math.abs(cos(tempo*.5f));
                hips.yRot+=m.equals("spin")?TAU*ease(sec/1.49f):(.3f+style)*sway;
                spine.zRot+=(.11f+.17f*style)*sway;tilt=-.12f*sway;lip=.33f;
                rx=-9.1f;lx=8.75f;rz=-1.74f;lz=-2.04f;ry=-7.6f+4.57f*sway;ly=-9.82f-3.66f*sway;
                rotR=1.7f-.9f*sway;rotL=-2.25f-.68f*sway;skip=sway;
            }
            case "play","sing" -> {tilt=.147f*sw;lip=.23f;}
            case "cast","protect" -> {
                float force=ease((sec-.27f)/.21f);
                rx=-2.38f-3.7f*force;lx=-rx;ry=ly=-5.74f-force*3.85f;rz=lz=-3.41f-force*4.17f;
                rotR=-2.7f;rotL=2.7f;spine.xRot+=.26f-force*.4f;brow=-.28f;
            }
            case "read","write" -> {
                head.xRot=.42f;head.yRot=.12f*phase;lx=2.64f;ly=-1.89f;lz=-4.74f;rotL=1.5f;
                rx=m.equals("write")?-.61f+phase:-2.57f;ry=-1.86f;rz=-4.06f;rotR=-1.5f;
            }
            case "adjust" -> {head.xRot=.43f;rx=-3.61f;lx=3.61f;ry=ly=.3f+phase*.62f;rz=lz=-2.61f;}
            case "hair" -> {head.zRot+=.11f;lx=4.54f;ly=-13.36f+phase;lz=-3.62f;rotL=2.98f;}
            case "clap" -> {rx=-center;lx=center;ry=ly=-6.9f;rz=lz=-5.07f;rotL=2.57f;rotR=-rotL;lip=.31f;}
            case "surprise" -> {eyeSize=1.28f;lift=.6f;brow=.11f;spine.xRot-=.2f;rx=-3;ry=-5.58f;rz=-4;rotR=-2.47f;}
        }
        // Disc gestures use neutral pulses. No guessed BPM or imported audio.
        if(split>0){
            String disc=full.substring(split+1);
            switch(disc){
                case "11" -> {head.yRot+=.33f*sin(sec*.83f);eyeSize=.76f;tilt-=.11f;}
                case "13" -> {head.xRot+=.34f*sin(sec*.68f);ly=-2;lx=1.5f;lz=-3.1f;}
                case "5" -> {head.zRot+=.045f*sin(21*sec);spine.xRot+=.16f+.065f*sin(7*sec);}
                case "blocks" -> {hips.y-=.53f*Math.max(0,pulse);ry+=.89f*cos(met/2);}
                case "bounce" -> {hips.y-=1.62f*Math.max(0,sw);skip=.91f*sw;tilt+=.22f*sw;}
                case "cat" -> {head.zRot+=.17f*sin(sec*3);ry=-3.82f;rz=-2.83f;rotR=-1.38f;}
                case "chirp" -> {hips.yRot+=TAU*ease((sec%7.5f-3)/1.23f);tilt=-.15f;}
                case "creator" -> {ry=-4.1f+.36f*phase;rx=-4;rz=-3.36f;rotR=-1.74f+.22f*phase;}
                case "creator_music_box" -> {head.xRot+=.17f;eyeSize=.55f;spine.zRot+=.08f*sin(sec*1.2f);}
                case "far" -> {head.yRot+=.37f*sin(sec*.52f);head.xRot+=.09f*sin(sec*.91f);}
                case "flurry" -> {hips.yRot-=TAU*ease((sec%5.77f-2)/2.11f);skip=.32f*sw;}
                case "lava_chicken" -> {head.xRot+=.16f*sin(6.11f*sec);tilt=.22f*sin(3.12f*sec);}
                case "mall" -> {tilt=.21f*sin(1.43f*sec);eyeSize=.26f+.21f*sin(1.4f*sec);}
                case "mellohi" -> {rx=-1.36f;ry=-5.66f;rz=-3.01f;rotR=-1.52f;tilt=.16f;}
                case "otherside" -> {hips.yRot+=.43f*sin(met/4);head.xRot+=.13f*pulse;}
                case "pigstep" -> {skip=Math.max(0,pulse)*.74f;hips.yRot+=.14f*sw;spine.zRot+=.11f*sw;}
                case "precipice" -> {spine.xRot+=.22f*ease((sec%4)/1.4f);lx=7.1f;ly=-4.36f;lz=2.14f;}
                case "relic" -> {eyeSize=.58f;brow=.12f;rx=-.3f;ry=-3.81f;rz=-2.84f;rotR=-1.33f;}
                case "stal" -> {head.xRot+=.09f*sin(met-.38f);lx=6.9f;ly=-5.22f+sw;lz=-2.13f;rotL=1.92f;}
                case "strad" -> {spine.zRot+=.14f*sin(met/4);hips.x+=.6f*sin(met/4);skip*=.36f;}
                case "tears" -> {eyeSize=.61f;lip=-.16f;head.xRot+=.23f;brow=.13f;}
                case "wait" -> {rx=-2;ry=-4.96f;rz=-3.41f;rotR=-1.16f;tilt=.12f*phase;}
                case "ward" -> {hips.yRot+=TAU*ease((sec%8-4)/.97f);hips.y+=.39f*sw;tilt=.23f*sw;}
                case "aldeia" -> {tilt+=.08f*sin(2*sec);lip=.23f;}
                case "juramento" -> {rx=-1.31f;ry=-6.17f;rz=-3.41f;rotR=-1.6f;head.xRot-=.16f;}
                case "aurora" -> {head.xRot-=.31f;ly=-13.21f;ry=-13.21f;}
            }
        }
        var lute=p("lute");
        lute.visible=!tiny||playing;
        p("diary").visible=book;
        if(playing){
            float strike=clamp(action.attack(),0,1);
            float finger=(action.stringNo()-3.5f)*.225f;
            float fret=12-16.76f*(1-(float)Math.pow(2,-clamp(action.fret(),0,12)/12f));
            float ang=-.46f+sw*.035f; lute.zRot=ang;
            lute.y+=.1f*pulse; lute.z=-4.35f;
            float a=cos(ang),b=sin(ang);
            rx=lute.x-.48f*a-b*finger+.24f*strike;ry=lute.y-.48f*b+finger*a-.96f+.38f*strike;
            rz=lute.z-2.06f+.15f*strike;rotR=-.38f+.25f*strike;
            lx=lute.x+fret*a-.92f*b;ly=lute.y+fret*b+.92f*a;lz=lute.z-1.2f;rotL=2.87f;
            head.xRot+=.098f*pulse+.12f;head.yRot-=.12f;eyeSize=.87f;
            spine.xRot+=.047f*pulse;
            switch((Math.max(1,action.track())-1)/10){
                case 0 -> {head.zRot+=.064f*sin(met/4);lip=.16f;}
                case 1 -> {hips.x+=.52f*sw;head.yRot+=.12f*cos(met/4);}
                case 2 -> {hips.x+=.91f*sw;skip=.6f*sw;hips.y-=.54f*Math.abs(pulse);}
                case 3 -> {lift=.52f*strike;head.yRot+=.17f*sw;lip=.37f;}
                case 4 -> {eyeSize=.5f;head.xRot+=.23f;spine.xRot+=.12f;lip=-.19f;}
                case 5 -> {hips.yRot+=.14f*sw;head.xRot-=.17f;}
                case 6 -> {spine.xRot+=.14f*strike;brow=-.16f;hips.y+=.27f*strike;}
                case 7 -> {head.xRot-=.23f;eyeSize=.57f+.38f*strike;}
                case 8 -> {eyeSize=.31f+.29f*sw;head.xRot+=.1f;}
                case 9 -> {spine.zRot+=.092f*sw;lip=.23f;head.yRot+=.21f*sin(met/4);}
            }
        }else{
            lute.setPos(-2.2f,-1.12f,4.89f);
            lute.setRotation(.02f,3.14159f,.88f+.035f*drift);
        }
        if(sleep){rx=-4.7f;lx=4.7f;ry=ly=-.04f;rz=lz=0;eyeSize=.01f;lute.visible=false;}
        float k=playing?1:enter;
        arm("r",-1,-4.88f+k*(rx+4.88f),ry*k,rz*k,rotR*k,playing?.32f+.48f*action.attack():.19f);
        arm("l",1,4.88f+k*(lx-4.88f),ly*k,lz*k,rotL*k,playing?-.3f-.043f*action.stringNo():.19f);
        head.zRot+=tilt*enter;
        for(String id:SIDE){
            p("ear_"+id).visible=!far;
            p("chain"+id).visible=!far;
            p("fingers"+id).visible=!tiny;
            p("flickend"+id).visible=!far;
            for(int j=0;j<3;j++){
                p(id+"cross"+j).visible=!far;
                p(id+"knot"+j).visible=!far;
                p("lace"+id+j).visible=!tiny;
            }
        }
        p("clip").visible=!tiny;
        p("pendant").visible=!far;
        p("beads").visible=!far;
        p("blush").visible=cheek>0&&!far;
        p("tears").visible=(m.equals("cry")||full.equals("listen_tears"))&&!far;p("tears").y=.49f*(t%1);
        p("jaw").yScale=1+2.35f*clamp(action.jaw(),0,1);
        p("jaw").zRot=-lip*.73f;p("jaw").xScale=m.equals("surprise")?.54f:1;
        float cycle=(t+.16f*sin(t*1.2f))%3.81f;
        float blink=ease(1-Math.abs(cycle-.17f)/.119f);
        float wave=sin(2.42f*t);
        p("cape").xRot+=walk*.22f+.051f*wave+raised*.29f+.12f*Math.abs(skip);
        p("train").xRot+=.09f*sin(2.42f*t-.91f)+walk*.19f;
        p("train").zRot+=.083f*sw-.08f*str;
        p("beads").zRot+=.13f*drift-.2f*str;
        for(int i=0;i<2;i++){
            int side=i*2-1;String id=SIDE[i];
            float open=clamp(eyeSize*(1-blink),.01f,1.26f);
            if(m.equals("wink")&&i==0&&sec<1.38f)open=.02f;
            var eye=p("eye_"+id);eye.yScale=open;eye.visible=open>.06f;
            var iris=p("iris_"+id);
            iris.x+=clamp(-s.yRot*.006f+.086f*sin(t*1.66f),-.38f,.38f);
            iris.y+=clamp(s.xRot*.005f,-.11f,.11f);
            p("lid_"+id).y+=(1-open)*.68f;
            p("brow_"+id).zRot+=-side*brow;
            p("brow_"+id).y-=i==0?lift:.43f*lift;
            p("ear_"+id).zRot+=.11f*wave-.11f*str;
            p("chain"+id).zRot+=.16f*str+.091f*wave;
            p("flank"+id).zRot-=side*(.136f*Math.abs(skip)+.04f*wave);
            var thigh=p("thigh"+id);var shin=p("shin"+id);var foot=p("foot"+id);
            float swing=side*str;
            thigh.xRot=-.64f*swing-.39f*Math.max(0,skip*side)-.39f*raised;
            thigh.zRot=-.03f*side+.19f*skip;
            shin.xRot=.56f*Math.max(0,side*cos(step)*walk)+.67f*Math.max(0,side*skip)+.58f*raised;
            foot.xRot=-.81f*(thigh.xRot+shin.xRot);
            foot.yRot=-side*.11f;
            if(!s.airborne&&!dance&&!sleep&&side*cos(step)<0){
                float drop=6.16f*(1-cos(thigh.xRot))+5.32f*(1-cos(thigh.xRot+shin.xRot));
                thigh.y+=Math.min(.81f,drop)-.21f*Math.abs(str);
            }
            if(s.isInWater){thigh.xRot+=side*.25f*sin(6*t);shin.xRot+=.32f;}
        }
        if(!far){
            for(int j=0;j<7;j++)p("bang"+j).zRot+=.037f*sin(2.51f*t-j*.35f)+.031f*str;
            for(int j=0;j<4;j++)for(String id:SIDE)p("lock"+id+j).xRot+=.074f*sin(2.03f*t-j*.27f)+.11f*walk;
        }
        for(int j=0;j<5;j++){
            float side=(j-2)*.5f;
            float motion=.034f*sin(t*3.17f+j*.52f);
            p("front"+j).xRot+=Math.min(0,-str*side*.62f)-.15f*Math.abs(skip)-motion;
            p("back"+j).xRot+=Math.max(0,-str*side*.62f)+.15f*Math.abs(skip)+motion;
            p("tail"+j).xRot+=.079f*sin(2.1f*t-.36f*j)+.12f*walk;
        }
    }
}

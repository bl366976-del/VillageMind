package br.villagemind.social;

import java.util.*;
import br.villagemind.awareness.*;
import br.villagemind.dwarf.DwarfEntity;
import br.villagemind.JesterEntity;
import br.villagemind.ResidentAttention;
import br.villagemind.vce.ResidentCaution;
import br.villagemind.vce.ResidentRelay;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.storage.*;
import net.minecraft.world.phys.Vec3;

/** Bounded local episodic memory. Perceived events never grant permission to attack/move/modify terrain. */
public final class SocialWorld implements ModInitializer {
    public static final int MAX_INCIDENTS=12, MAX_WITNESSES=12, MAX_EVENTS_PER_WORLD_TICK=4;
    public static final long FRESH=160, RETAIN=24000, DEDUP=40;
    public static final int MAX_CONCERNS=8;
    public static final long CONCERN_GAP=600, CONCERN_ACTOR_GAP=120;
    private static final Map<ServerLevel,Budget> budgets=new WeakHashMap<>();
    private static final class Budget {long tick=Long.MIN_VALUE;int events;long lastChat=Long.MIN_VALUE,lastConcernChat=Long.MIN_VALUE;}
    public record Incident(UUID attacker,UUID victim,long observedTick,long heardTick,boolean firsthand,UUID source,BlockPos position,String dimension){}
    private record Key(UUID attacker,UUID victim,long observedTick,String dimension){}
    public record Concern(UUID peer,long attendedTick){}
    public record Snapshot(SocialDecision.Goal goal,SocialDecision.Emotion emotion,List<Incident> incidents,long decisions,long alerts,long learned,String reason){}
    public static final class State {
        private final LinkedHashMap<Key,Incident> incidents=new LinkedHashMap<>();
        private final LinkedHashMap<UUID,Long> concerns=new LinkedHashMap<>();
        private SocialDecision.Goal goal=SocialDecision.Goal.IDLE;
        private SocialDecision.Emotion emotion=SocialDecision.Emotion.NEUTRAL;
        private String reason="NO_SAFE_GOAL";
        private long decisions,alerts,learned,lastAlert=-1,lastHeard=-1,lastRecovery=-1;
        private int cursor;
    }
    @Override public void onInitialize(){ServerLivingEntityEvents.AFTER_DAMAGE.register(SocialWorld::afterDamage);}
    private static Key key(Incident i){return new Key(i.attacker,i.victim,i.observedTick,i.dimension);}
    public static Snapshot snapshot(Mob npc){
        State s=WorldAwareness.socialState(npc);
        return s==null?new Snapshot(SocialDecision.Goal.IDLE,SocialDecision.Emotion.NEUTRAL,List.of(),0,0,0,"NO_SAFE_GOAL"):
            new Snapshot(s.goal,s.emotion,List.copyOf(s.incidents.values()),s.decisions,s.alerts,s.learned,s.reason);
    }
    /** Bounded, immutable history of actual local gestures/attention. Not healing or trust. */
    public static List<Concern> concerns(Mob npc) {
        State s=WorldAwareness.socialState(npc);
        if(s==null)return List.of();
        return s.concerns.entrySet().stream().map(e->new Concern(e.getKey(),e.getValue())).toList();
    }
    private static String dim(ServerLevel w){return w.dimension().identifier().toString();}
    private static boolean fresh(Incident i,ServerLevel w,long now){return i.dimension.equals(dim(w)) && now>=i.observedTick && now-i.observedTick<=FRESH;}
    private static boolean humanNear(ServerLevel w,LivingEntity e){for(ServerPlayer p:w.players())if(p.isAlive()&&!p.isSpectator()&&p.distanceToSqr(e)<=576)return true;return false;}
    private static boolean eligible(Mob m,ServerLevel w){return m.isAlive()&&!m.isNoAi()&&!m.isInvisible()&&w.isPositionEntityTicking(m.blockPosition())&&WorldAwareness.profile(m)!=null;}
    private static boolean resident(ServerLevel w,LivingEntity a,LivingEntity b){
        BlockPos x=BlockPos.containing(a.getEyePosition()),y=BlockPos.containing(b.getEyePosition());
        return w.hasChunksAt(Math.min(x.getX(),y.getX())-1,Math.min(x.getZ(),y.getZ())-1,Math.max(x.getX(),y.getX())+1,Math.max(x.getZ(),y.getZ())+1);
    }
    private static boolean see(ServerLevel w,LivingEntity a,LivingEntity b){return !b.isInvisible()&&resident(w,a,b)&&a.hasLineOfSight(b);}
    private static boolean person(LivingEntity victim){
        if(victim instanceof ServerPlayer p)return !p.isSpectator();
        if(victim instanceof Mob m){String role=WorldAwareness.profile(m);return role!=null && (talker(m)||"companion".equals(role)||"golem".equals(role));}
        return false;
    }
    private static void afterDamage(LivingEntity victim,DamageSource source,float base,float damage,boolean blocked){
        if(!(victim.level() instanceof ServerLevel w)||!Float.isFinite(damage)||damage<=0||blocked||!person(victim)
            ||!(source.getEntity() instanceof Monster attacker)||attacker.level()!=w||!attacker.isAlive()||attacker.isInvisible()||!humanNear(w,victim))return;
        long now=w.getGameTime(); Budget b=budgets.computeIfAbsent(w,k->new Budget());
        if(b.tick!=now){b.tick=now;b.events=0;} if(b.events>=MAX_EVENTS_PER_WORLD_TICK)return; b.events++;
        List<Mob> nearby=new ArrayList<>(MAX_WITNESSES);
        w.getEntities(EntityTypeTest.forClass(Mob.class),victim.getBoundingBox().inflate(8),
            m->m!=victim&&eligible(m,w)&&m.distanceToSqr(victim)<=64&&m.distanceToSqr(attacker)<=64,nearby,MAX_WITNESSES);
        for(Mob observer:nearby){
            if(!see(w,observer,victim)||!see(w,observer,attacker))continue;
            State s=WorldAwareness.socialState(observer);if(s==null)continue;
            remember(s,new Incident(attacker.getUUID(),victim.getUUID(),now,-1,true,observer.getUUID(),victim.blockPosition().immutable(),dim(w)),now);
            ResidentCaution.observeWitnessedThreat(observer,attacker,w);
        }
        if(victim instanceof Mob m&&eligible(m,w)&&see(w,m,attacker)){
            State s=WorldAwareness.socialState(m);
            if(s!=null){
                remember(s,new Incident(attacker.getUUID(),victim.getUUID(),now,-1,true,m.getUUID(),victim.blockPosition().immutable(),dim(w)),now);
                ResidentCaution.observeWitnessedThreat(m,attacker,w);
            }
        }
    }
    private static boolean remember(State s,Incident i,long now){
        // Repeated damage in the same short bout is one episode, not an infinite rumor.
        for(var old:s.incidents.values()){
            if(old.dimension.equals(i.dimension)&&old.attacker.equals(i.attacker)&&old.victim.equals(i.victim)&&Math.abs(old.observedTick-i.observedTick)<DEDUP){
                if(old.firsthand || !i.firsthand)return false;
                // Promote hearsay to firsthand only after authentic direct experience.
                s.incidents.remove(key(old));break;
            }
        }
        s.incidents.put(key(i),i);
        while(s.incidents.size()>MAX_INCIDENTS)s.incidents.remove(s.incidents.keySet().iterator().next());
        return true;
    }
    private static boolean talker(Mob m){return m instanceof Villager || m instanceof DwarfEntity || m instanceof JesterEntity;}
    private static boolean child(Mob m){return m instanceof Villager v&&v.isBaby()||m instanceof DwarfEntity d&&d.isBaby();}
    // The witness communicates directly to nearby intelligent actors. Secondhand memories never propagate.
    private static void share(Mob npc,ServerLevel w,State s,Incident i,long now){
        if(!talker(npc)||i.observedTick<=s.lastAlert)return;
        s.lastAlert=i.observedTick; s.alerts++;
        List<Mob> near=new ArrayList<>(MAX_WITNESSES);
        w.getEntities(EntityTypeTest.forClass(Mob.class),npc.getBoundingBox().inflate(5),
            m->m!=npc&&eligible(m,w)&&m.distanceToSqr(npc)<=25,near,MAX_WITNESSES);
        for(Mob m:near){
            if(!ResidentRelay.compatibleTeams(npc,m)||!see(w,npc,m)||!see(w,m,npc))continue;
            State other=WorldAwareness.socialState(m); if(other==null)continue;
            if(remember(other,new Incident(i.attacker,i.victim,i.observedTick,now,false,npc.getUUID(),i.position,i.dimension),now))other.learned++;
        }
        String role=npc instanceof JesterEntity?"jester":SignReactions.role(npc,"resident");
        String detail=SocialLines.choose(role,"witness","danger",s.cursor,SignReactions.childNearby(npc,w));
        if(say(npc,w,s,"Atenção! Eu vi um monstro atacar alguém aqui perto. "+detail,now))
            s.cursor=SocialLines.nextCursor(role,"witness","danger",s.cursor,SignReactions.childNearby(npc,w));
    }
    private static boolean say(Mob npc,ServerLevel w,State s,String line,long now){
        if(!talker(npc))return false;
        Budget b=budgets.computeIfAbsent(w,k->new Budget());
        // One public chat line per world every 40 ticks, but actual peer sharing is independent.
        if(b.lastChat!=Long.MIN_VALUE&&now-b.lastChat<40)return false;
        List<ServerPlayer> audience=SignReactions.audience(npc,w);if(audience.isEmpty())return false;
        for(ServerPlayer p:audience)p.sendSystemMessage(Component.literal(npc.getName().getString()+": "+line));
        b.lastChat=now;return true;
    }
    // Optional concern must not consume the existing witness/danger chat
    // budget. A later emergency may still speak, even in the same tick.
    private static void sayConcern(Mob npc,ServerLevel w,long now){
        if(!talker(npc))return;
        Budget b=budgets.computeIfAbsent(w,k->new Budget());
        if((b.lastChat!=Long.MIN_VALUE&&now-b.lastChat<40)
            ||(b.lastConcernChat!=Long.MIN_VALUE&&now-b.lastConcernChat<CONCERN_ACTOR_GAP))return;
        List<ServerPlayer> audience=SignReactions.audience(npc,w);if(audience.isEmpty())return;
        for(ServerPlayer p:audience)p.sendSystemMessage(Component.literal(npc.getName().getString()+": Você parece ferido. Vamos ter cuidado por aqui."));
        b.lastConcernChat=now;
    }
    private static int trait(UUID id,int shift){return 35+Math.floorMod((id.hashCode()>>>shift),31);}
    private static SocialDecision.Traits personality(Mob m,String role){
        UUID id=m.getUUID();int c=trait(id,0),e=trait(id,5),d=trait(id,10),s=trait(id,15);
        if("golem".equals(role))c+=25;
        if("jester".equals(role))s+=30;
        if(child(m)){c-=15;e+=10;d-=20;}
        return new SocialDecision.Traits(c,e,d,s);
    }
    public static void scan(Mob npc,ServerLevel w,String role,State s,List<EnvironmentContext.Fact> facts,long now){
        s.incidents.values().removeIf(i->now<i.observedTick||now-i.observedTick>RETAIN);
        Incident latest=null,heard=null;boolean news=false;
        for(Incident i:s.incidents.values())if(fresh(i,w,now)){
            news=true;if(i.firsthand&&(latest==null||i.observedTick>latest.observedTick))latest=i;
            if(!i.firsthand&&(heard==null||i.observedTick>heard.observedTick))heard=i;
        }
        if(latest!=null)share(npc,w,s,latest,now);
        else if(heard!=null&&heard.observedTick>s.lastHeard&&talker(npc)){
            String r=npc instanceof JesterEntity?"jester":SignReactions.role(npc,"resident");
            boolean young=SignReactions.childNearby(npc,w);
            String detail=SocialLines.choose(r,"help","danger",s.cursor,young);
            if(say(npc,w,s,"Me avisaram que um monstro atacou alguém por aqui. "+detail,now)){
                s.lastHeard=heard.observedTick;s.cursor=SocialLines.nextCursor(r,"help","danger",s.cursor,young);
            }
        }
        var hostile=EnvironmentContext.nearest(facts,EnvironmentContext.Category.HOSTILE);
        boolean visible=hostile!=null;
        ResidentCaution.observe(npc,w,hostile);
        // Simple hostile sightings (not necessarily attacks) now have a
        // separate one-hop VCE conversation. The receipt exists only on
        // an actual ledger transfer; don't fabricate a SocialWorld Incident.
        if(ResidentRelay.share(npc,w).isPresent())
            say(npc,w,s,"Vi um monstro por perto há pouco. Vamos conferir o caminho com cuidado.",now);
        int remembered=ResidentCaution.riskAt(npc,w,npc.blockPosition());
        boolean work=EnvironmentContext.nearest(facts,EnvironmentContext.Category.WORKSTATION)!=null||EnvironmentContext.nearest(facts,EnvironmentContext.Category.CROP)!=null||EnvironmentContext.nearest(facts,EnvironmentContext.Category.ORE)!=null;
        boolean social=EnvironmentContext.nearest(facts,EnvironmentContext.Category.NPC)!=null||EnvironmentContext.nearest(facts,EnvironmentContext.Category.COMPANION)!=null;
        int injury=Math.max(0,Math.round((1-npc.getHealth()/Math.max(1f,npc.getMaxHealth()))*100));
        int threat=Math.max(visible?85:news?70:0,remembered);
        // No attention detour in danger, or while our own urgent recovery
        // deserves priority. Every candidate is local, visible and revalidated.
        s.concerns.entrySet().removeIf(e->now<e.getValue()||now-e.getValue()>=CONCERN_GAP);
        var context=ResidentAttention.context(npc,personality(npc,role));
        // At most one gesture per actor per 120 ticks; with a 600-tick
        // per-peer cooldown, eight slots cannot evict an active normal entry.
        boolean rested=s.concerns.values().stream().noneMatch(t->now-t<CONCERN_ACTOR_GAP);
        var help=threat<ResidentCaution.DEFER_VISIT&&injury<35&&rested
            ? ResidentAttention.find(npc,w,id->!s.concerns.containsKey(id),context)
            : Optional.<ResidentAttention.Opportunity>empty();
        SocialDecision.Goal old=s.goal;
        var in=new SocialDecision.Input(threat,help.map(ResidentAttention.Opportunity::urgency).orElse(0),
            injury,work?55:0,social?40:0,help.isPresent(),true,!child(npc)&&!"companion".equals(role),talker(npc));
        var next=SocialDecision.select(in,context.traits(),s.emotion,s.goal);
        s.goal=next.goal();s.emotion=next.emotion();s.reason=next.reason().name();s.decisions++;
        if(s.goal==SocialDecision.Goal.HELP&&help.isPresent()) {
            var peer=help.get().peer();
            if(ResidentAttention.attend(npc,peer,w,context)) {
                s.concerns.put(peer.getUUID(),now);
                while(s.concerns.size()>MAX_CONCERNS)s.concerns.remove(s.concerns.keySet().iterator().next());
                // Chat has a separate low-rate optional budget; the gesture
                // commits without an audience and never displaces an emergency alert.
                sayConcern(npc,w,now);
            }
        }
        // No claim of curing an injury, finishing a job, or clearing the entire area.
        if(old==SocialDecision.Goal.THREAT&&s.goal!=old&&talker(npc)&&now-s.lastRecovery>=160){
            s.lastRecovery=now;
            say(npc,w,s,"Por enquanto não percebo o perigo aqui. Melhor continuar com cuidado.",now);
        }
    }
    public static void save(State s,ValueOutput out){
        if(s.decisions==0&&s.incidents.isEmpty())return;
        ValueOutput v=out.child("VMSocialWorld");v.putString("goal",s.goal.name());v.putInt("fear",s.emotion.fear());v.putInt("trust",s.emotion.trust());v.putInt("stress",s.emotion.stress());v.putInt("morale",s.emotion.morale());v.putLong("decisions",s.decisions);v.putLong("alerts",s.alerts);v.putLong("learned",s.learned);v.putLong("lastAlert",s.lastAlert);v.putLong("lastHeard",s.lastHeard);v.putInt("cursor",s.cursor);v.putLong("lastRecovery",s.lastRecovery);v.putString("reason",s.reason);
        var cares=v.childrenList("concerns");
        for(var e:s.concerns.entrySet()) {
            var item=cares.addChild();item.putString("peer",e.getKey().toString());item.putLong("attended",e.getValue());
        }
        var list=v.childrenList("incidents");
        for(Incident i:s.incidents.values()){
            var item=list.addChild();item.putString("attacker",i.attacker.toString());item.putString("victim",i.victim.toString());item.putLong("observed",i.observedTick);item.putLong("heard",i.heardTick);item.putBoolean("firsthand",i.firsthand);item.putString("source",i.source.toString());item.putLong("position",i.position.asLong());item.putString("dimension",i.dimension);
        }
    }
    private static long count(long n){return Math.min(1_000_000_000L,Math.max(0,n));}
    public static void load(State s,ValueInput input){
        s.incidents.clear();s.concerns.clear();s.goal=SocialDecision.Goal.IDLE;s.emotion=SocialDecision.Emotion.NEUTRAL;s.decisions=s.alerts=s.learned=0;s.lastAlert=s.lastHeard=s.lastRecovery=-1;s.cursor=0;s.reason="NO_SAFE_GOAL";
        var ov=input.child("VMSocialWorld");if(ov.isEmpty())return;ValueInput v=ov.get();
        try{s.goal=SocialDecision.Goal.valueOf(v.getStringOr("goal","IDLE"));}catch(IllegalArgumentException ignored){}
        s.emotion=new SocialDecision.Emotion(v.getIntOr("fear",0),v.getIntOr("trust",50),v.getIntOr("stress",0),v.getIntOr("morale",50));
        s.decisions=count(v.getLongOr("decisions",0));s.alerts=count(v.getLongOr("alerts",0));s.learned=count(v.getLongOr("learned",0));s.lastAlert=Math.max(-1,v.getLongOr("lastAlert",-1));s.lastHeard=Math.max(-1,v.getLongOr("lastHeard",-1));s.cursor=Math.floorMod(v.getIntOr("cursor",0),3);s.lastRecovery=Math.max(-1,v.getLongOr("lastRecovery",-1));
        try{s.reason=SocialDecision.Reason.valueOf(v.getStringOr("reason","NO_SAFE_GOAL")).name();}catch(IllegalArgumentException ignored){}
        int count=0;
        for(ValueInput item:v.childrenListOrEmpty("concerns")){
            if(count++>=MAX_CONCERNS)break;
            try {
                UUID peer=UUID.fromString(item.getStringOr("peer",""));
                long attended=item.getLongOr("attended",-1);
                if(attended>=0)s.concerns.put(peer,attended);
            } catch(IllegalArgumentException ignored){}
        }
        int n=0;for(ValueInput item:v.childrenListOrEmpty("incidents")){
            if(n++>=MAX_INCIDENTS)break;
            try{
                String dimension=item.getStringOr("dimension","");long seen=item.getLongOr("observed",-1),heard=item.getLongOr("heard",-1);boolean first=item.getBooleanOr("firsthand",false);
                if(dimension.length()>128||!dimension.matches("[a-z0-9_.-]+:[a-z0-9_./-]+")||seen<0||(!first&&heard<seen)||item.getLong("position").isEmpty())continue;
                Incident i=new Incident(UUID.fromString(item.getStringOr("attacker","")),UUID.fromString(item.getStringOr("victim","")),seen,first?-1:heard,first,UUID.fromString(item.getStringOr("source","")),BlockPos.of(item.getLongOr("position",0)),dimension);
                s.incidents.put(key(i),i);
            }catch(IllegalArgumentException ignored){}
        }
    }
}

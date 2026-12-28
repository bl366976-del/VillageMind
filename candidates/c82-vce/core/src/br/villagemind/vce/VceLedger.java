package br.villagemind.vce;

import java.util.*;

/**
 * Bounded, deterministic cognitive evidence. Nothing in this ledger is a world
 * mutation or a grant to act. Facts age out; relay never upgrades to direct.
 * All use is on the server thread via VceMemory.
 */
public final class VceLedger {
    public static final int CAPACITY = 32;
    public static final long DIRECT_TTL = 1200, RELAY_TTL = 200, OUTCOME_TTL = 6000;
    public enum Origin { DIRECT, RELAY }
    public enum Risk { UNKNOWN, HOSTILE_TYPE }
    public record Position(int x, int y, int z) {}
    public record Evidence(String dimension, UUID subject, UUID source, Position position,
                           long observedAt, Origin origin, Risk risk) {
        public long ttl() { return origin == Origin.DIRECT ? DIRECT_TTL : RELAY_TTL; }
        public int confidence(long now) {
            if (!validTime(now, observedAt, ttl())) return 0;
            long left = ttl() - (now - observedAt);
            return (int)((origin == Origin.DIRECT ? 100L : 45L) * left / ttl());
        }
    }
    public record Experience(String dimension, String actionKey, Position context,
                             long attemptedAt, int consecutiveFailures, boolean success) {
        public int penalty(long now) {
            if (!validTime(now, attemptedAt, OUTCOME_TTL) || success) return 0;
            return (int)(consecutiveFailures * 25L * (OUTCOME_TTL - (now - attemptedAt)) / OUTCOME_TTL);
        }
    }
    public record Snapshot(List<Evidence> evidence, List<Experience> outcomes,
                           int directCount, int relayCount, int outcomeCount) {
        public Snapshot {
            evidence = List.copyOf(evidence);
            outcomes = List.copyOf(outcomes);
        }
    }
    private record ObservationKey(String dimension, UUID subject) {}
    private record ExperienceKey(String dimension, String action, Position context) {}
    private final LinkedHashMap<Object,Object> entries = new LinkedHashMap<>();
    private static boolean validTime(long now,long then,long ttl) {
        return now >= 0 && then >= 0 && then <= now && now-then < ttl;
    }
    private static boolean validDimension(String dimension) {
        return dimension != null && dimension.length() >= 3 && dimension.length() <= 128
            && dimension.matches("[a-z0-9_.-]+:[a-z0-9_./-]+");
    }
    public static boolean validAction(String key) {
        return key != null && !key.isEmpty() && key.length() <= 32 && key.matches("[a-z0-9_.-]+");
    }
    private static boolean validPosition(Position pos) {
        return pos != null && Math.abs((long)pos.x()) <= 30_000_000L
            && Math.abs((long)pos.z()) <= 30_000_000L && Math.abs((long)pos.y()) <= 20_000_000L;
    }
    private void put(Object key,Object value) {
        entries.remove(key);
        entries.put(key,value);
        // A stale report must not evict a fresher direct observation or attempt.
        // Rank the timestamp first; at equal timestamp, discard hearsay first.
        if(entries.size()>CAPACITY){
            Object victim=null; long oldest=Long.MAX_VALUE; int lowestRank=Integer.MAX_VALUE;
            for(var item:entries.entrySet()){
                var v=item.getValue();
                long time=v instanceof Evidence e?e.observedAt():((Experience)v).attemptedAt();
                int rank=v instanceof Evidence e&&e.origin()==Origin.RELAY?0:1;
                if(victim==null||time<oldest||(time==oldest&&rank<lowestRank)){
                    victim=item.getKey();oldest=time;lowestRank=rank;
                }
            }
            entries.remove(victim);
        }
    }
    public int size() { return entries.size(); }
    public void prune(long now) {
        entries.values().removeIf(v -> v instanceof Evidence e
            ? !validTime(now,e.observedAt(),e.ttl())
            : v instanceof Experience x && !validTime(now,x.attemptedAt(),OUTCOME_TTL));
    }
    public Evidence direct(String dim,UUID subject,long now,long maxAge) {
        if (maxAge < 0 || subject == null) return null;
        Object x=entries.get(new ObservationKey(dim,subject));
        return x instanceof Evidence e && e.origin()==Origin.DIRECT
            && validTime(now,e.observedAt(),e.ttl()) && now-e.observedAt() <= maxAge ? e : null;
    }
    public void observe(String dim,UUID subject,UUID source, Position pos,Risk risk,long now) {
        restore(new Evidence(dim,subject,source,pos,now,Origin.DIRECT,risk),now);
    }
    /**
     * Relay a reporter's actual record, never the unseen current target position.
     * Direct records retain precedence until expiration. Repeated relay cannot
     * rejuvenate old evidence, and a relay cannot be relayed onward.
     */
    public boolean relay(Evidence direct,long now) {
        if(direct==null || direct.origin()!=Origin.DIRECT ||
            !validTime(now,direct.observedAt(),RELAY_TTL)) return false;
        var key=new ObservationKey(direct.dimension(),direct.subject());
        if(entries.get(key) instanceof Evidence old &&
            ((old.origin()==Origin.DIRECT && validTime(now,old.observedAt(),DIRECT_TTL))
             || old.observedAt() >= direct.observedAt())) return false;
        return restore(new Evidence(direct.dimension(),direct.subject(),direct.source(),
            direct.position(),direct.observedAt(),Origin.RELAY,direct.risk()),now);
    }
    public void outcome(String dim,String key,Position context,boolean success,long now) {
        if(!validDimension(dim)||!validAction(key)||!validPosition(context)||now<0)return;
        var id=new ExperienceKey(dim,key,context);
        int n=0;
        if(!success){
            var old=entries.get(id);
            // A repeated same-tick callback is not a new concluded attempt.
            if(old instanceof Experience e && e.attemptedAt()==now)return;
            n=old instanceof Experience e && validTime(now,e.attemptedAt(),OUTCOME_TTL)
                ? Math.min(4,e.consecutiveFailures()+1) : 1;
        }
        prune(now);
        put(id,new Experience(dim,key,context,now,n,success));
    }
    public int penalty(String dim,String key,Position context,long now) {
        Object x=entries.get(new ExperienceKey(dim,key,context));
        return x instanceof Experience e ? e.penalty(now) : 0;
    }
    public Snapshot snapshot(String dim,long now) {
        var evidence=new ArrayList<Evidence>();
        var experiences=new ArrayList<Experience>();
        int direct=0,relay=0;
        for(Object v:entries.values()){
            if(v instanceof Evidence e && (dim==null||dim.equals(e.dimension()))
                    && validTime(now,e.observedAt(),e.ttl())){
                evidence.add(e);
                if(e.origin()==Origin.DIRECT) direct++; else relay++;
            }else if(v instanceof Experience x && (dim==null||dim.equals(x.dimension()))
                    && validTime(now,x.attemptedAt(),OUTCOME_TTL))experiences.add(x);
        }
        return new Snapshot(evidence,experiences,direct,relay,experiences.size());
    }
    /** Save the original mixed insertion order as one list; filtered, never mutated. */
    List<Object> persistedEntries(long now) {
        return entries.values().stream().filter(v -> v instanceof Evidence e
            ? validTime(now,e.observedAt(),e.ttl())
            : v instanceof Experience x && validTime(now,x.attemptedAt(),OUTCOME_TTL)).toList();
    }

    /** Bounded persistence entry points. Malformed, stale or future observations are ignored. */
    public boolean restore(Evidence e,long now) {
        if(e==null || !validDimension(e.dimension()) || e.subject()==null || e.source()==null
            || !validPosition(e.position()) || e.origin()==null || e.risk()==null
            || !validTime(now,e.observedAt(),e.ttl())) return false;
        var key=new ObservationKey(e.dimension(),e.subject());
        if(entries.get(key) instanceof Evidence previous
           && validTime(now,previous.observedAt(),previous.ttl())
           && ((previous.origin()==Origin.DIRECT && e.origin()!=Origin.DIRECT)
              || previous.observedAt()>e.observedAt()))return false;
        prune(now);
        put(key,e);
        return entries.get(key)==e;
    }
    public boolean restore(Experience e,long now) {
        if(e==null || !validDimension(e.dimension()) || !validAction(e.actionKey())
           || !validPosition(e.context()) || !validTime(now,e.attemptedAt(),OUTCOME_TTL)
           || e.consecutiveFailures()<0 || e.consecutiveFailures()>4
           || (e.success() ? e.consecutiveFailures()!=0 : e.consecutiveFailures()==0))return false;
        var key=new ExperienceKey(e.dimension(),e.actionKey(),e.context());
        if(entries.get(key) instanceof Experience old && old.attemptedAt()>e.attemptedAt())return false;
        prune(now);
        put(key,e);
        return entries.get(key)==e;
    }
}

package br.villagemind.vce;

import java.util.UUID;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Versioned isolated native entity data; no player text, executable payload, or world files. */
public final class VcePersistence {
    private VcePersistence(){}
    public static final String KEY="VillageMindVce";
    private static final int SCHEMA=1;
    public static void write(ValueOutput output,VceLedger ledger,long now) {
        if(ledger==null) return;
        var all=ledger.persistedEntries(now);
        if(all.isEmpty())return;
        var root=output.child(KEY);
        root.putInt("schema",SCHEMA);
        var values=root.childrenList("entries");
        for(Object record:all){
          if(record instanceof VceLedger.Evidence e){
            var x=values.addChild();
            x.putString("kind",e.origin()==VceLedger.Origin.DIRECT?"direct":"relay");
            x.putString("dim",e.dimension());x.putString("subject",e.subject().toString());
            x.putString("source",e.source().toString());x.putString("risk",e.risk().name());
            x.putLong("at",e.observedAt());writePos(x,e.position());
          }else if(record instanceof VceLedger.Experience e){
            var x=values.addChild();
            x.putString("kind","outcome");
            x.putString("dim",e.dimension());x.putString("key",e.actionKey());
            x.putLong("at",e.attemptedAt());writePos(x,e.context());
            x.putInt("failures",e.consecutiveFailures());x.putBoolean("success",e.success());
          }
        }
    }
    private static void writePos(ValueOutput o,VceLedger.Position pos){
        o.putInt("x",pos.x());o.putInt("y",pos.y());o.putInt("z",pos.z());
    }
    private static VceLedger.Position readPos(ValueInput o){
        var x=o.getInt("x");var y=o.getInt("y");var z=o.getInt("z");
        return x.isPresent()&&y.isPresent()&&z.isPresent()
            ?new VceLedger.Position(x.get(),y.get(),z.get()):null;
    }
    private static UUID readUuid(String s){
        if(s==null||s.length()!=36)return null;
        try {var id=UUID.fromString(s);return id.toString().equals(s)?id:null;}
        catch(IllegalArgumentException e){return null;}
    }
    public static VceLedger read(ValueInput input,UUID owner,long now){
        var v=input.child(KEY);
        if(v.isEmpty()||owner==null||now<0||v.get().getIntOr("schema",0)!=SCHEMA)return null;
        var result=new VceLedger();
        int read=0;
        // Do not traverse or decode more than the shared capacity.
        for(var x:v.get().childrenListOrEmpty("entries")){
            if(read++>=VceLedger.CAPACITY)break;
            String kind=x.getStringOr("kind","");
            String dim=x.getStringOr("dim","");
            if(dim.length()>128)continue;
            long at=x.getLongOr("at",-1L);
            var p=readPos(x);
            switch(kind){
                case "direct","relay" -> {
                    UUID subject=readUuid(x.getStringOr("subject","")),source=readUuid(x.getStringOr("source",""));
                    boolean direct=kind.equals("direct");
                    if(subject==null||subject.equals(owner)||source==null||source.equals(subject)
                        ||(direct?!source.equals(owner):source.equals(owner)))continue;
                    String raw=x.getStringOr("risk","");
                    if(raw.length()>16)continue;
                    VceLedger.Risk risk;
                    try{risk=VceLedger.Risk.valueOf(raw);}catch(IllegalArgumentException ignored){continue;}
                    result.restore(new VceLedger.Evidence(dim,subject,source,p,at,
                        direct?VceLedger.Origin.DIRECT:VceLedger.Origin.RELAY,risk),now);
                }
                case "outcome" -> {
                    String key=x.getStringOr("key","");
                    int failures=x.getIntOr("failures",-1);
                    // ValueInput uses native byte tags for booleans.
                    byte marker=x.getByteOr("success",(byte)-1);
                    if(marker!=0&&marker!=1)continue;
                    result.restore(new VceLedger.Experience(dim,key,p,at,failures,marker==1),now);
                }
                default -> {}
            }
        }
        return result.size()==0?null:result;
    }
}

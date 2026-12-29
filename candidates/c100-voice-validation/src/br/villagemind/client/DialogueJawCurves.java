package br.villagemind.client;

import com.google.gson.*;
import java.io.*;
import java.security.*;
import java.util.*;

/** Immutable 20Hz dialogue envelope library. The caller supplies the actual audio cursor.
 * No global/actor state, no network, no new renderer/mixin or sound registration.
 */
public final class DialogueJawCurves {
    private static final int MAX_JSON_CHARS=2_000_000, MAX_CLIPS=512, MAX_FRAMES=3600;
    private final Map<String,Curve> curves;
    private DialogueJawCurves(Map<String,Curve> c){curves=Map.copyOf(c);}
    public static DialogueJawCurves read(Reader reader) throws IOException {
        StringBuilder b=new StringBuilder(); char[] buf=new char[4096]; int n;
        while((n=reader.read(buf))!=-1){if(b.length()+n>MAX_JSON_CHARS)throw new IOException("voice manifest too large");b.append(buf,0,n);}
        try {
            JsonObject root=JsonParser.parseString(b.toString()).getAsJsonObject();
            if(!"villagemind.voice-envelope.v1".equals(root.get("schema").getAsString())||root.get("frame_ms").getAsInt()!=50)throw new IllegalArgumentException("wrong schema");
            var clips=root.getAsJsonObject("clips");
            if(clips.size()==0||clips.size()>MAX_CLIPS)throw new IllegalArgumentException("clip count");
            Map<String,Curve> parsed=new HashMap<>();
            for(var item:clips.entrySet()){
                String id=item.getKey(); var c=item.getValue().getAsJsonObject();
                String sha=c.get("source_sha256").getAsString(); int samples=c.get("samples_16khz").getAsInt(); var frames=c.getAsJsonArray("jaw_open");
                if(!id.matches("[a-z0-9_]{1,180}")||!sha.matches("[0-9a-f]{64}")||samples<=0||samples>2_880_000||frames.size()!=(samples+799)/800||frames.size()>MAX_FRAMES)throw new IllegalArgumentException("invalid clip "+id);
                float[] values=new float[frames.size()];
                for(int i=0;i<values.length;i++){
                    float v=frames.get(i).getAsFloat();
                    if(!Float.isFinite(v)||v<0||v>1)throw new IllegalArgumentException("invalid jaw amplitude");
                    values[i]=v;
                }
                parsed.put(id,new Curve(sha,samples,values));
            }
            return new DialogueJawCurves(parsed);
        }catch(RuntimeException e){throw new IOException("invalid dialogue curves",e);}
    }
    public int size(){return curves.size();}
    public Set<String> ids(){return curves.keySet();}
    /** Verify ONCE at asset load, never on render tick. A mismatched clip gets no curve. */
    public Optional<Curve> bind(String id, byte[] ogg) {
        Curve c=curves.get(id);if(c==null||ogg==null)return Optional.empty();
        try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(ogg)).equals(c.sourceSha256)?Optional.of(c):Optional.empty();}
        catch(NoSuchAlgorithmException impossible){throw new AssertionError(impossible);}
    }
    public static final class Curve {
        private final String sourceSha256; private final int samples; private final float[] values;
        private Curve(String s,int n,float[] v){sourceSha256=s;samples=n;values=v;}
        public double durationSeconds(){return samples/16000.0;}
        /** Audio playback seconds, not simulation ticks. -1 means outside active clip. */
        public float sample(double seconds){
            if(!Double.isFinite(seconds)||seconds<0||seconds>=durationSeconds())return -1;
            double t=seconds*20.0;int i=Math.min(values.length-1,(int)t);
            return (float)(values[i]+(values[Math.min(i+1,values.length-1)]-values[i])*(t-i));
        }
    }
}

package br.villagemind.awareness;

import br.villagemind.Gesture;
import br.villagemind.JesterEntity;
import br.villagemind.social.SocialDecision;
import br.villagemind.social.SocialWorld;
import br.villagemind.vce.VceMemory;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

/** Original local scene humor. Existing sign and deliberate manual joke banks
 * are independent. A fact is an observed scene clue, never a command/permission. */
public final class AmbientJokes {
    public static final int COOLDOWN=1800, MAX_RECENT=16;
    public static final long SCENE_REPEAT_GAP=12000, MAX_OBSERVATION_GAP=100, WORLD_GAP=100;
    private static final Map<ServerLevel,Long> worldLast=new WeakHashMap<>();
    private static final int MAX_ACTION_CANDIDATES=4;
    public enum Kind {
        RAIN(45), THUNDER(78), FORGE(60), WORKBENCH(56), COMPOST(72),
        CROP_GROWING(52), CROP_READY(68), ORE(58), STORAGE(42), WATER(40),
        PLANT_ACTION(86), CRAFT_ACTION(85), SAW_ACTION(84), TEACH_ACTION(83), BUILD_ACTION(82);
        final int priority;
        Kind(int priority){this.priority=priority;}
        boolean action(){return ordinal()>=PLANT_ACTION.ordinal();}
        boolean weather(){return this==RAIN||this==THUNDER;}
    }
    private record Key(Kind kind,String dimension,BlockPos position,UUID subject) {}
    private record Cue(Key key,double distance) {}
    public record Proposal(Kind kind,long scan,long observedTick) {}
    private final LinkedHashMap<Key,Long> recent=new LinkedHashMap<>();
    private final int[] cursors=new int[Kind.values().length*2];
    private long lastScan=0,lastObservation=-1;
    private Key pending;
    private int consecutive,cooldown,serial;
    private String lastLine="",lastKind="";

    public int cooldown(){return cooldown;}
    public int serial(){return serial;}
    public int recentCount(){return recent.size();}
    public String lastLine(){return lastLine;}
    public String lastKind(){return lastKind;}
    public void tick(){if(cooldown>0)--cooldown;}
    private void reset(){pending=null;consecutive=0;lastObservation=-1;}
    private boolean freshScene(Key key,long now) {
        Long old=recent.get(key);
        return old==null||old>now||now-old>=SCENE_REPEAT_GAP;
    }
    private static Kind map(EnvironmentContext.Fact f) {
        return switch(f.category()) {
            case WEATHER -> switch(f.label()){
                case "chuva neste local" -> Kind.RAIN;
                case "chuva com trovoadas" -> Kind.THUNDER;
                default -> null;
            };
            case WORKSTATION -> switch(f.label()){
                case "mesa de ferraria","bigorna","fornalha","alto-forno","rebolo" -> Kind.FORGE;
                case "composteira" -> Kind.COMPOST;
                default -> Kind.WORKBENCH;
            };
            case CROP -> switch(f.label()){
                case "plantação madura" -> Kind.CROP_READY;
                case "plantação em crescimento" -> Kind.CROP_GROWING;
                default -> null;
            };
            case ORE -> Kind.ORE;
            case STORAGE -> Kind.STORAGE;
            case WATER -> Kind.WATER;
            default -> null;
        };
    }
    /** Resolve only the native NPC fact's exact known cell with bounded native
     * candidates, loaded ray and actual active work pose. No claim of job completion. */
    private static Cue action(JesterEntity pip,ServerLevel w,EnvironmentContext.Fact fact,String dim) {
        if(fact==null||fact.position()==null||!"aldeão".equals(fact.label())
            ||!VceMemory.loaded(w,pip.blockPosition(),fact.position()))return null;
        var candidates=new ArrayList<Villager>(MAX_ACTION_CANDIDATES);
        w.getEntities(EntityTypeTest.forClass(Villager.class),new AABB(fact.position()).inflate(.4),
            v->v.isAlive()&&!v.isInvisible()&&!v.isNoAi()&&!v.isBaby()
                &&fact.position().equals(v.blockPosition())&&pip.distanceToSqr(v)<=36,
            candidates,MAX_ACTION_CANDIDATES);
        candidates.sort(Comparator.<Villager>comparingDouble(pip::distanceToSqr).thenComparing(Villager::getUUID));
        for(Villager v:candidates){
            if(!w.isPositionEntityTicking(v.blockPosition())||!pip.hasLineOfSight(v))continue;
            Kind kind=switch(Gesture.active(Gesture.read(v),w.getGameTime())){
                case PLANT -> Kind.PLANT_ACTION;
                case CRAFT -> Kind.CRAFT_ACTION;
                case SAW -> Kind.SAW_ACTION;
                case TEACH -> Kind.TEACH_ACTION;
                case PLACE -> Kind.BUILD_ACTION;
                default -> null;
            };
            if(kind!=null)return new Cue(new Key(kind,dim,BlockPos.ZERO,v.getUUID()),pip.distanceToSqr(v));
        }
        return null;
    }
    /** Called only from real JesterEntity.tick after the existing native sensor.
     * A stable scene needs two consecutive fresh scans; an actual short-lived
     * work pose is a direct observed event. No new scan or world mutation. */
    public Optional<Proposal> observe(JesterEntity pip,ServerLevel w) {
        long scan=WorldAwareness.scanCount(pip),now=w.getGameTime();
        if(scan<=0||scan==lastScan)return Optional.empty();
        lastScan=scan;
        recent.entrySet().removeIf(e->now<e.getValue()||now-e.getValue()>=SCENE_REPEAT_GAP);
        if(pip.level()!=w||!pip.isAlive()||pip.isNoAi()||pip.isSleeping()||pip.isPassenger()||pip.isOnFire()
            ||pip.quiet()||cooldown>0||pip.cooldownTicks()>0||pip.signCooldownTicks()>0
            ||pip.dialogueActive()||pip.motionState()!=JesterEntity.MOTION_IDLE||pip.jokeTicks()>0
            ||!w.isPositionEntityTicking(pip.blockPosition())||w.getEntity(pip.getUUID())!=pip) {
            reset();return Optional.empty();
        }
        List<EnvironmentContext.Fact> facts=WorldAwareness.environment(pip);
        if(EnvironmentContext.nearest(facts,EnvironmentContext.Category.HOSTILE)!=null
            ||SocialWorld.snapshot(pip).goal()==SocialDecision.Goal.THREAT) {
            reset();return Optional.empty();
        }
        // Recently actually read sign has first use of the existing joke path.
        // No sign text is interpreted as an instruction or echoed here.
        for(var o:WorldAwareness.snapshot(pip)) {
            if(now>=o.observedTick()&&now-o.observedTick()<100
                &&o.dimension().equals(w.dimension().identifier().toString())
                &&pip.distanceToSqr(o.position().getX()+.5,o.position().getY()+.5,o.position().getZ()+.5)<=64) {
                reset();return Optional.empty();
            }
        }
        String dim=w.dimension().identifier().toString();
        List<Cue> choices=new ArrayList<>(facts.size()+1);
        for(var f:facts){
            Kind kind=map(f);if(kind==null||f.position()==null)continue;
            Key key=new Key(kind,dim,kind.weather()?BlockPos.ZERO:f.position().immutable(),null);
            if(freshScene(key,now))choices.add(new Cue(key,f.distanceSquared()));
        }
        Cue active=action(pip,w,EnvironmentContext.nearest(facts,EnvironmentContext.Category.NPC),dim);
        if(active!=null&&freshScene(active.key(),now))choices.add(active);
        Cue best=choices.stream().min(Comparator.<Cue>comparingInt(c->-c.key().kind().priority)
            .thenComparingDouble(Cue::distance).thenComparing(c->c.key().kind())).orElse(null);
        if(best==null){reset();return Optional.empty();}
        if(best.key().equals(pending)&&lastObservation<=now&&now-lastObservation<=MAX_OBSERVATION_GAP)
            consecutive=Math.min(2,consecutive+1);
        else {pending=best.key();consecutive=1;}
        lastObservation=now;
        if(consecutive<2&&!pending.kind().action())return Optional.empty();
        return Optional.of(new Proposal(pending.kind(),scan,now));
    }
    /** Commit only after JesterEntity verifies real local audience and child
     * context, in the identical real sensor tick. Advances only ambient pool. */
    public String commit(Proposal proposal,boolean child,ServerLevel world) {
        if(world==null||!world.getServer().isSameThread())return null;
        long now=world.getGameTime();
        Long previous=worldLast.get(world);
        if(previous!=null&&now>=previous&&now-previous<WORLD_GAP)return null;
        if(proposal==null||pending==null||proposal.kind()!=pending.kind()
            ||proposal.scan()!=lastScan||proposal.observedTick()!=now||lastObservation!=now
            ||cooldown>0||(!pending.kind().action()&&consecutive<2)||!freshScene(pending,now))return null;
        int slot=pending.kind().ordinal()+(child?Kind.values().length:0);
        String[] bank=lines(pending.kind(),child);
        String line=bank[Math.floorMod(cursors[slot],bank.length)];
        cursors[slot]=(cursors[slot]+1)%bank.length;
        recent.remove(pending);recent.put(pending,now);
        while(recent.size()>MAX_RECENT)recent.remove(recent.keySet().iterator().next());
        worldLast.put(world,now);
        cooldown=COOLDOWN;serial=serial==Integer.MAX_VALUE?1:serial+1;
        lastLine="Pip: "+line;lastKind=pending.kind().name();
        reset();return lastLine;
    }

    /** Original scene jokes. Adult lines are sarcastic self/prop/social-system
     * humor; the separate child bank stays harmless. No quotes or names are inserted. */
    public static String[] lines(Kind kind,boolean child) {
        if(child)return switch(kind) {
            case RAIN -> new String[]{"A nuvem esqueceu o guarda-chuva. De novo!","O céu abriu a torneira e perdeu a chave.","A poça virou espelho. Até ela quer ver meu chapéu!"};
            case THUNDER -> new String[]{"O céu trouxe um tambor. Acho que esqueceu as baquetas!","O trovão bateu palmas com tanta força que a nuvem pulou.","O céu quer participar da banda. Só falta aprender a música!"};
            case FORGE -> new String[]{"O martelo bateu na bigorna e pediu bis.","A fornalha ficou com calor. Que profissão complicada!","O ferro fez uma aula de canto. Saiu tinindo!"};
            case WORKBENCH -> new String[]{"A bancada fez um concurso de pernas. Ganhou de quatro a zero!","O parafuso deu tanta volta que esqueceu onde começou.","A ferramenta perdeu o mapa. Foi parar na caixa!"};
            case COMPOST -> new String[]{"A composteira faz mágica: folha entra, adubo sai!","A casca de banana virou comida de planta. Que volta!","A terra pediu sobremesa. A folha disse: já vou!"};
            case CROP_GROWING -> new String[]{"A plantinha pediu uma régua pra medir o crescimento.","A semente começou a estudar. Quer tirar dez em brotar!","A rega chegou atrasada. A plantinha já tava esperando."};
            case CROP_READY -> new String[]{"O trigo ficou tão crescido que quer usar chapéu.","A plantação terminou a escola: formatura de espigas!","A colheita tá pronta. Até o espantalho tá de parabéns!"};
            case ORE -> new String[]{"A pedra achou uma pedra bonita. Ficou toda mineralizada!","O minério pediu um espelho pra ver se brilhava.","A rocha foi ao baile. Levou sua própria pedra de dança!"};
            case STORAGE -> new String[]{"O baú fechou a boca. Deve guardar um segredinho.","O barril quis aprender a rolar. Já tava no formato certo!","A caixa tirou férias. Ficou bem encaixotada."};
            case WATER -> new String[]{"A água fez um curso de corrida. Virou riacho!","A gotinha perdeu a turma. Foi encontrar a poça.","A água pediu um barco. Queria dar uma volta."};
            case PLANT_ACTION -> new String[]{"Alguém está cuidando do jardim. A semente ganhou uma casinha!","Plantar é emprestar um pedacinho de chão pra uma plantinha.","A terra ficou feliz: ganhou mais uma vizinha!"};
            case CRAFT_ACTION -> new String[]{"A bancada está ocupada. Até as ferramentas vieram trabalhar!","As peças se juntaram. Que equipe de encaixe!","A ferramenta pediu intervalo. O prego ainda tava atrasado."};
            case SAW_ACTION -> new String[]{"A serra cantou: zzz-zzz! Acho que é uma abelha de madeira.","O caminho da serra é retinho. Meu chapéu é que vive torto.","A madeira pediu um corte de cabelo. Virou serragem!"};
            case TEACH_ACTION -> new String[]{"A aula começou! Meu chapéu já levantou a mão.","O caderno pediu uma história. Tomara que tenha desenhos!","O conhecimento é igual pão: dá vontade de dividir."};
            case BUILD_ACTION -> new String[]{"Um bloco de cada vez. Até um castelo começou pequenininho.","O tijolo trouxe um amigo. Viraram vizinhos na parede!","A construção ganhou uma pecinha. Que quebra-cabeça!"};
        };
        return switch(kind) {
            case RAIN -> new String[]{"Até o céu tá chorando. Finalmente alguém entendeu meu contrato.","A chuva veio cobrar cachê. O telhado já pediu falência.","Tô ensopado. A única coisa que ficou no seco foi meu bolso.","O céu tá vazando. Aposto que o rei vai cobrar aluguel das gotas."};
            case THUNDER -> new String[]{"O céu berrou. Até ele chegou no limite da minha carreira.","O trovão ensaiou o espetáculo inteiro. Eu continuo sendo a parte mais vergonhosa.","O céu trouxe um microfone. Pelo menos um de nós tem equipamento profissional.","Se isso foi aplauso, prefiro a plateia me vaiando."};
            case FORGE -> new String[]{"A bigorna aguenta qualquer pancada. Só não aguenta promessa de reajuste.","O martelo bate ponto melhor que eu. E ainda tem um cabo.","A fornalha trabalha no quente. Meu contador trabalha no inferno.","Queria temperar meu juízo. A bigorna já pediu demissão."};
            case WORKBENCH -> new String[]{"A bancada tem quatro pernas. Meu plano de carreira não tem nem uma.","Essa oficina conserta tudo. O meu contrato veio com defeito de fábrica.","O parafuso tá em dia com as voltas. Eu tô atrasado com as contas.","Olha essa bancada: finalmente um lugar onde bagunça é chamada de projeto."};
            case COMPOST -> new String[]{"A composteira transforma lixo em adubo. Meu empresário faz o contrário com dinheiro.","Finalmente achei onde descartar minhas melhores piadas.","A casca de banana tem mais perspectiva de carreira que eu.","A composteira produz alguma coisa útil. É uma afronta à minha profissão."};
            case CROP_GROWING -> new String[]{"Plantaram uma semente. Eu plantei esperança e só nasceu boleto.","A plantação tá crescendo. Meu cachê tá fazendo cosplay de pedra.","Até a cenoura tem um plano de crescimento. Que humilhação.","A terra trabalha em silêncio. Deveria dar aula pra minha banda."};
            case CROP_READY -> new String[]{"A colheita chegou. O cobrador de imposto já deve estar com a cesta pronta.","Até o trigo chegou à maturidade. Eu pulei essa atualização.","Olha aquela plantação madura. Meu currículo continua verde.","Trigo no ponto. Agora é esperar o rei descobrir um jeito de taxar o pão."};
            case ORE -> new String[]{"Minério à vista. O rei deve estar calculando imposto antes de alguém tirar a pedra.","Essa rocha brilha mais que a promessa do meu empresário. E faz menos barulho.","Finalmente um recurso sólido. Meu orçamento é feito de fumaça.","Tem valor até dentro da pedra. Da minha cabeça só saiu um eco."};
            case STORAGE -> new String[]{"Um depósito. Pelo menos alguém guarda o que ganha.","O baú tá fechado. Já meu orçamento tá escancarado pra desgraça.","O barril tem mais estabilidade que minha temporada de shows.","Um baú sem etiqueta. O meu contador chama isso de contabilidade criativa."};
            case WATER -> new String[]{"Essa água é tão parada que deve trabalhar na burocracia do reino.","Queria ter a serenidade desse lago. Meu empresário cobra por litro de ansiedade.","Água à vista. Finalmente uma coisa que não promete juros.","A poça tá refletindo meu rosto. Acabou de pedir indenização."};
            case PLANT_ACTION -> new String[]{"Alguém tá plantando. Eu plantei uma piada e nasceu um pedido de reembolso.","Uma semente, um plano e paciência. Três coisas que meu empresário não conhece.","A terra recebe cuidado. Meu contrato recebeu uma paulada de vírgulas.","O plantio tem futuro. Minha turnê foi enterrada antes de brotar."};
            case CRAFT_ACTION -> new String[]{"Tem trabalho sendo feito. Que absurdo, eu achava que isso era só uma lenda.","A ferramenta tá em serviço. O meu orçamento tá em licença sem vencimento.","A dedicação é bonita. Até o martelo tem uma profissão melhor que a minha.","Essa bancada tem produtividade. O meu espetáculo tem intervalos pra fingir."};
            case SAW_ACTION -> new String[]{"A serra tá fazendo barulho. Finalmente um concorrente que admite ter dentes.","Madeira em trabalho. Meu produtor teria chamado isso de ensaio musical.","O serrador tem uma linha pra seguir. Minha carreira começou torta e foi piorando.","A serra tem mais ritmo que minha última apresentação. E ninguém precisou aplaudir."};
            case TEACH_ACTION -> new String[]{"Uma aula! Meu antigo professor dizia que eu era uma advertência ambulante.","Conhecimento sendo dividido. O rei deve estar procurando uma taxa por explicação.","Até as ferramentas têm lição. Meu contador só me ensina a pedir desculpas.","O aprendizado tem futuro. Minha carreira foi a prova surpresa que ninguém passou."};
            case BUILD_ACTION -> new String[]{"Um bloco de cada vez. Meu plano de carreira caiu no primeiro orçamento.","Tem construção acontecendo. Meus contratos só sabem derrubar expectativas.","O tijolo tem alicerce. Eu tenho duas dívidas e um chapéu.","O trabalho tá subindo. A minha reputação desceu pelo andaime."};
        };
    }

    public void save(ValueOutput out) {
        ValueOutput v=out.child("VMJesterAmbient");
        v.putInt("cooldown",cooldown);v.putInt("serial",serial);
        for(int i=0;i<cursors.length;i++)v.putInt("cursor"+i,cursors[i]);
        var list=v.childrenList("recent");
        for(var e:recent.entrySet()){
            var item=list.addChild();Key k=e.getKey();
            item.putString("kind",k.kind().name());item.putString("dimension",k.dimension());
            item.putLong("position",k.position().asLong());item.putLong("delivered",e.getValue());
            if(k.subject()!=null)item.putString("subject",k.subject().toString());
        }
    }
    public void load(ValueInput in) {
        cooldown=serial=0;lastScan=0;lastLine="";lastKind="";reset();recent.clear();Arrays.fill(cursors,0);
        var ov=in.child("VMJesterAmbient");if(ov.isEmpty())return;
        ValueInput v=ov.get();cooldown=Math.clamp(v.getIntOr("cooldown",0),0,COOLDOWN);
        serial=Math.max(0,v.getIntOr("serial",0));
        for(int i=0;i<cursors.length;i++){
            Kind k=Kind.values()[i%Kind.values().length];boolean child=i>=Kind.values().length;
            cursors[i]=Math.floorMod(v.getIntOr("cursor"+i,0),lines(k,child).length);
        }
        int n=0;for(ValueInput item:v.childrenListOrEmpty("recent")){
            if(n++>=MAX_RECENT)break;
            try{
                Kind k=Kind.valueOf(item.getStringOr("kind",""));
                String dim=item.getStringOr("dimension","");long at=item.getLongOr("delivered",-1);
                if(dim.length()>128||!dim.matches("[a-z0-9_.-]+:[a-z0-9_./-]+")||at<0||item.getLong("position").isEmpty())continue;
                BlockPos pos=BlockPos.of(item.getLongOr("position",0));
                UUID who=k.action()?UUID.fromString(item.getStringOr("subject","")):null;
                if(k.action()||k.weather())pos=BlockPos.ZERO;
                recent.put(new Key(k,dim,pos,who),at);
            }catch(IllegalArgumentException ignored){}
        }
    }
}

package br.villagemind;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.LinkedHashSet;
import java.util.UUID;
import java.util.function.Predicate;
import br.villagemind.dwarf.DwarfEntity;
import br.villagemind.awareness.SignReactions;
import br.villagemind.awareness.SignJokes;
import br.villagemind.awareness.AmbientJokes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Cursed masked performer: peaceful; bounded visual elasticity and a persistent joke-linked curse. */
public final class JesterEntity extends PathfinderMob {
    public static final int JOKE_DURATION = 36;
    public static final int JOKE_COOLDOWN = 1800;
    private static final int TOGGLE_COOLDOWN = 20;
    public static final int CURSE_MAX_STAGE = 5;
    public static final int MOTION_IDLE = 0, MOTION_CHEST = 1, MOTION_KNEE = 2, MOTION_SQUASH = 3, MOTION_REBOUND = 4, MOTION_POINT = 5;
    public static final int CHEST_TICKS = 18, KNEE_TICKS = 18, SQUASH_TICKS = 10, REBOUND_TICKS = 12;
    public static final int LORE_COOLDOWN = 200;
    public static final int POINT_TICKS = 20, DIALOGUE_BEAT_TICKS = 10;
    public static final int DIALOGUE_INACTIVE = 0, DIALOGUE_ELDER_PENDING = 1, DIALOGUE_PUNCHLINE_PENDING = 2;
    private static final double INTERACT_RANGE_SQUARED = 16;
    private static final EntityDataAccessor<Integer> JOKE_TICKS = SynchedEntityData.defineId(JesterEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> JOKE_SERIAL = SynchedEntityData.defineId(JesterEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> QUIET = SynchedEntityData.defineId(JesterEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> CURSE_JOKES = SynchedEntityData.defineId(JesterEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MOTION_STATE = SynchedEntityData.defineId(JesterEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MOTION_TICKS = SynchedEntityData.defineId(JesterEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MOTION_SERIAL = SynchedEntityData.defineId(JesterEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DIALOGUE_TARGET = SynchedEntityData.defineId(JesterEntity.class, EntityDataSerializers.INT);
    private static Predicate<Mob> elderPredicate = ignored -> false;
    // Only the rare ELDER ID18 joke has staged dialogue. All pending refs are UUIDs, transient and server-only.
    private UUID dialogueSpeaker, dialogueElder;
    private Set<UUID> dialogueAudience = Set.of();
    private int dialoguePhase = DIALOGUE_INACTIVE, dialogueDelay = 0;
    private int dialogueLines = 0, dialogueSerial = 0;
    private String lastDialogueLine = "";
    private int loreCooldown = 0;
    private int squashedJokeSerial = -1;
    private final JesterGolemReaction golemReaction = new JesterGolemReaction(this);
    private int cooldown = 0;
    public static final int SIGN_JOKE_COOLDOWN=1200;
    private int signCooldown=0, signSerial=0;
    private final AmbientJokes ambient=new AmbientJokes();
    public int ambientCooldownTicks(){return ambient.cooldown();}
    public int ambientJokeSerial(){return ambient.serial();}
    public String lastAmbientJoke(){return ambient.lastLine();}
    public String lastAmbientContext(){return ambient.lastKind();}
    public int ambientRecentCount(){return ambient.recentCount();}
    private final int[] signCursors=new int[28];
    private int childCursor=0;
    private final int[] manualCursors=new int[7];
    private String lastSignJoke="";
    public int signCooldownTicks(){return signCooldown;}
    public int signJokeSerial(){return signSerial;}
    public String lastSignJoke(){return lastSignJoke;}
    /** Only the shared sign reader calls this on a committed, visible new observation. */
    public boolean tellSignJoke(ServerLevel world,String tag,String quote){
        if(level()!=world||!isAlive()||quiet()||signCooldown>0||dialogueActive()
           ||motionState()!=MOTION_IDLE||jokeTicks()>0||!world.isLoaded(blockPosition())||quote==null||quote.isBlank())return false;
        var listeners=SignReactions.audience(this,world);
        if(listeners.isEmpty())return false;
        boolean child=SignReactions.childNearby(this,world);
        int category=switch(tag){case "warning"->0;case "greeting"->1;case "direction"->2;case "help"->3;case "shop"->4;case "tavern"->5;case "forge"->6;case "workshop"->7;case "mine"->8;case "storage"->9;case "farm"->10;case "residence"->11;case "joke"->12;default->13;};
        int slot=category+(child?14:0);
        String[] bank=SignJokes.lines(tag,child);
        String line=bank[Math.floorMod(signCursors[slot],bank.length)];
        signCursors[slot]=(signCursors[slot]+1)%3000;
        String prefix="";
        if("unknown".equals(tag)){
            String bounded=br.villagemind.awareness.SignSemantics.sanitize(quote);
            prefix=child?"Não entendi essa palavra! ":"«"+bounded+"»? ";
        }
        lastSignJoke="Pip: "+prefix+line;
        signCooldown=SIGN_JOKE_COOLDOWN;
        signSerial=signSerial==Integer.MAX_VALUE?1:signSerial+1;
        lastContext="SIGN_"+tag.toUpperCase(java.util.Locale.ROOT);
        lastReactedEntityId=-1;
        this.entityData.set(JOKE_TICKS,JOKE_DURATION);
        this.entityData.set(JOKE_SERIAL,jokeSerial()==Integer.MAX_VALUE?1:jokeSerial()+1);
        if(curseJokes()<Integer.MAX_VALUE){
          this.entityData.set(CURSE_JOKES,curseJokes()+1);
          JesterCurseSounds.curse(world,this);
        }
        squashedJokeSerial=-1;
        setMotion(MOTION_CHEST,CHEST_TICKS);
        this.getNavigation().stop();
        for(ServerPlayer listener:listeners) listener.sendSystemMessage(Component.literal(lastSignJoke));
        return true;
    }
    private int toggleCooldown = 0;
    private int cursor = 0;
    private int lastJokeId = -1;
    private String lastContext = "";
    private int lastReactedEntityId = -1;

    public JesterEntity(EntityType<? extends JesterEntity> type, Level level) { super(type, level); }
    /** Registered by the separate dwarf bridge once both entity types are available. */
    public static void registerElderPredicate(Predicate<Mob> predicate) {
        elderPredicate = java.util.Objects.requireNonNull(predicate);
    }

    @Override protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, .76));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 7));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(JOKE_TICKS, 0).define(JOKE_SERIAL, 0).define(QUIET, false)
            .define(CURSE_JOKES, 0).define(MOTION_STATE, MOTION_IDLE)
            .define(MOTION_TICKS, 0).define(MOTION_SERIAL, 0).define(DIALOGUE_TARGET, -1);
    }
    public int jokeTicks() { return this.entityData.get(JOKE_TICKS); }
    public int jokeSerial() { return this.entityData.get(JOKE_SERIAL); }
    public boolean quiet() { return this.entityData.get(QUIET); }
    public int cooldownTicks() { return cooldown; }
    public int lastJokeId() { return lastJokeId; }
    public String lastJokeContext() { return lastContext; }
    public int lastReactedEntityId() { return lastReactedEntityId; }
    /** Real, synchronized elder target only while the native pointing gesture is pending. */
    public int dialogueTargetId() { return this.entityData.get(DIALOGUE_TARGET); }
    /** Server-side dialogue telemetry: one line serial per real delivered line, not a curse increment. */
    public int dialoguePhase() { return dialoguePhase; }
    public int dialogueLines() { return dialogueLines; }
    public int dialogueSerial() { return dialogueSerial; }
    public boolean dialogueActive() { return dialoguePhase != DIALOGUE_INACTIVE; }
    public String lastDialogueLine() { return lastDialogueLine; }

    /** All actual delivered jokes count, even after the sixth (terminal) visual form. */
    public int curseJokes() { return this.entityData.get(CURSE_JOKES); }
    public int curseStage() { return Math.min(CURSE_MAX_STAGE, Math.max(0, curseJokes())); }
    public int motionState() { return this.entityData.get(MOTION_STATE); }
    public int motionTicks() { return this.entityData.get(MOTION_TICKS); }
    public int motionSerial() { return this.entityData.get(MOTION_SERIAL); }
    public boolean isSquashed() { return motionState() == MOTION_SQUASH; }
    public int loreCooldownTicks() { return loreCooldown; }

    /** Server-only telemetry of the golem helper; renderer uses synced motion accessors above. */
    public int golemReactionPhase() { return golemReaction.phase(); }
    public int golemSwingSerial() { return golemReaction.swingSerial(); }
    public int golemImpactSerial() { return golemReaction.impactSerial(); }

    public String curseStageName() {
        return switch(curseStage()) {
            case 0 -> "Maldição selada";
            case 1 -> "Primeiros fios de sombra";
            case 2 -> "Eco no corpo";
            case 3 -> "Corpo de sombra";
            case 4 -> "Quase espírito";
            default -> "Espírito elástico";
        };
    }

    public String loreText() {
        return "Pip: A bruxa antiga Morgástria me amaldiçoou por uma piada que eu devia ter levado pro túmulo. "
            + "Desde então, cada piada rouba um pedaço da minha humanidade. Meu corpo virou borracha; "
            + "atrás da máscara ficaram um vazio e dois pontos de luz. Continuo rindo porque é a última lembrança de quem eu era... "
            + "(Maldição: " + curseStageName() + " " + curseStage() + "/" + CURSE_MAX_STAGE
            + "; piadas entregues: " + curseJokes() + ".)";
    }

    public boolean comicReactionAvailable() {
        return this.level() instanceof ServerLevel && this.isAlive() && !quiet()
            && lastContext.equals("GOLEM") && jokeTicks() > 0
            && (motionState() == MOTION_CHEST || motionState() == MOTION_KNEE)
            && squashedJokeSerial != jokeSerial();
    }

    /** Cosmetic, staged impact; no call to hurt, attributes, target, position, dimensions, or block state. */
    public boolean beginComicSquash() {
        if (!comicReactionAvailable()) return false;
        squashedJokeSerial = jokeSerial();
        setMotion(MOTION_SQUASH, SQUASH_TICKS);
        return true;
    }
    public boolean comicGolemImpact() { return beginComicSquash(); }

    private void setMotion(int state, int remaining) {
        if (!(this.level() instanceof ServerLevel world)) return;
        if (motionState() != state) {
            this.entityData.set(MOTION_STATE, state);
            this.entityData.set(MOTION_SERIAL, motionSerial()==Integer.MAX_VALUE?1:motionSerial()+1);
            if (state == MOTION_SQUASH) JesterCurseSounds.squash(world,this);
            else if (state == MOTION_REBOUND) JesterCurseSounds.rebound(world,this);
        }
        this.entityData.set(MOTION_TICKS, Math.max(0, remaining));
    }

    private void advanceMotion() {
        int state = motionState(), remaining = motionTicks();
        if (state == MOTION_IDLE) return;
        if (remaining > 1) {
            this.entityData.set(MOTION_TICKS, remaining - 1);
            return;
        }
        switch(state) {
            case MOTION_CHEST -> {
                if (jokeTicks() > 0 && !quiet()) setMotion(MOTION_KNEE, Math.min(KNEE_TICKS, jokeTicks()));
                else setMotion(MOTION_IDLE,0);
            }
            case MOTION_SQUASH -> setMotion(MOTION_REBOUND, REBOUND_TICKS);
            case MOTION_REBOUND -> {
                if (jokeTicks() > 0 && !quiet()) setMotion(MOTION_KNEE, Math.min(KNEE_TICKS, jokeTicks()));
                else setMotion(MOTION_IDLE,0);
            }
            default -> setMotion(MOTION_IDLE,0);
        }
    }

    @Override public boolean removeWhenFarAway(double distance) { return false; }

    @Override public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel world)) return;
        if (cooldown > 0) --cooldown;
        if (signCooldown>0) --signCooldown;
        ambient.tick();
        if (toggleCooldown > 0) --toggleCooldown;
        if (loreCooldown > 0) --loreCooldown;
        if (jokeTicks() > 0) this.entityData.set(JOKE_TICKS, jokeTicks() - 1);
        if (jokeTicks() > 0 || motionState() != MOTION_IDLE) this.getNavigation().stop();
        // A punchline enters CHEST for the full 18 ticks; don't consume a new motion tick immediately.
        if (!tickDialogue(world)) advanceMotion();
        // The helper guards actor/range/LOS and commits only a visual squash for the scheduled joke.
        golemReaction.tick();
        tickAmbient(world);
    }
    /** New, independent native scene-comment path. The only commit is after
     * real scheduled observation plus a live local audience. Existing manual,
     * sign, staged elder and golem joke paths remain unchanged. */
    private void tickAmbient(ServerLevel world) {
        var proposal=ambient.observe(this,world);
        if(proposal.isEmpty())return;
        if(quiet()||cooldown>0||signCooldown>0||dialogueActive()
            ||motionState()!=MOTION_IDLE||jokeTicks()>0||!world.isPositionEntityTicking(blockPosition()))return;
        var audience=SignReactions.audience(this,world);
        if(audience.isEmpty())return;
        boolean child=SignReactions.childNearby(this,world);
        String line=ambient.commit(proposal.get(),child,world);
        if(line==null)return;
        lastContext="AMBIENT_"+ambient.lastKind();
        lastReactedEntityId=-1;
        this.entityData.set(JOKE_TICKS,JOKE_DURATION);
        this.entityData.set(JOKE_SERIAL,jokeSerial()==Integer.MAX_VALUE?1:jokeSerial()+1);
        if(curseJokes()<Integer.MAX_VALUE){
            this.entityData.set(CURSE_JOKES,curseJokes()+1);
            JesterCurseSounds.curse(world,this);
        }
        squashedJokeSerial=-1;
        setMotion(MOTION_CHEST,CHEST_TICKS);
        this.getNavigation().stop();
        var nearest=audience.stream().min(Comparator.comparingDouble(p->p.distanceToSqr(this))).orElse(null);
        if(nearest!=null)this.getLookControl().setLookAt(nearest,30,30);
        for(ServerPlayer listener:audience)listener.sendSystemMessage(Component.literal(line));
    }

    @Override public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        var stack = player.getItemInHand(hand);
        boolean book = stack.is(Items.BOOK) || stack.is(Items.WRITABLE_BOOK) || stack.is(Items.WRITTEN_BOOK);
        if (!stack.isEmpty() && !book) return InteractionResult.PASS;
        if (player.isSpectator() || !player.isAlive() || !this.isAlive() || player.level()!=this.level()
                || player.distanceToSqr(this)>INTERACT_RANGE_SQUARED || !player.hasLineOfSight(this))
            return InteractionResult.PASS;
        if (!(this.level() instanceof ServerLevel world) || !(player instanceof ServerPlayer speaker))
            return InteractionResult.SUCCESS;
        if (!world.isLoaded(this.blockPosition())) return InteractionResult.PASS;
        // This is a deliberate journal/status read, not a joke; no item consumption or curse increment.
        if (book) {
            if (loreCooldown > 0) return InteractionResult.CONSUME;
            loreCooldown = LORE_COOLDOWN;
            speaker.sendSystemMessage(Component.literal(loreText()));
            return InteractionResult.SUCCESS_SERVER;
        }
        if (player.isShiftKeyDown()) {
            if (!player.mayBuild() || !world.mayInteract(player, this.blockPosition())) return InteractionResult.PASS;
            if (toggleCooldown != 0) return InteractionResult.CONSUME;
            toggleCooldown=TOGGLE_COOLDOWN;
            boolean newQuiet=!quiet();
            this.entityData.set(QUIET,newQuiet);
            if (newQuiet) {
                clearPendingDialogue();
                this.entityData.set(JOKE_TICKS,0);
                setMotion(MOTION_IDLE,0);
            }
            speaker.sendSystemMessage(Component.literal(newQuiet
                ? "Pip: Tá bom, tá bom! Fim do espetáculo. (silencioso)"
                : "Pip: Que saudade de decepcionar vocês! (piadas ativadas)"));
            return InteractionResult.SUCCESS_SERVER;
        }
        if (quiet() || cooldown>0 || motionState()!=MOTION_IDLE || dialogueActive()) return InteractionResult.CONSUME;
        tellJoke(world, speaker);
        return InteractionResult.SUCCESS_SERVER;
    }

    private void tellJoke(ServerLevel world, ServerPlayer speaker) {
        List<Mob> nearby = world.getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(6),
            mob -> mob != this && mob.isAlive() && mob.distanceToSqr(this)<=36 && this.hasLineOfSight(mob));
        Mob elder = nearby.stream().filter(JesterEntity::isActualElder)
            .filter(mob -> mob.hasLineOfSight(this))
            .min(Comparator.comparingDouble(mob -> mob.distanceToSqr(this))).orElse(null);
        Mob villager = nearby.stream().filter(mob -> mob instanceof Villager
            || BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).toString().equals("villagemind:dwarf"))
            .min(Comparator.comparingDouble(mob -> mob.distanceToSqr(this))).orElse(null);
        JesterJokes.Context context = selectContext(world, nearby, elder != null);
        Mob golem = context == JesterJokes.Context.GOLEM
            ? nearby.stream().filter(JesterEntity::isGolem)
                .min(Comparator.comparingDouble(mob -> mob.distanceToSqr(this))).orElse(null)
            : null;
        Mob witness=elder!=null ? elder : golem!=null ? golem : villager;
        JesterJokes.Joke joke=JesterJokes.choose(context, manualCursors[context.ordinal()], lastJokeId);
        manualCursors[context.ordinal()]=(manualCursors[context.ordinal()]+1)%3000;
        boolean rareElder = context == JesterJokes.Context.ELDER
            && joke.id() == JesterJokes.RARE_ELDER_JOKE_ID && elder != null;
        cursor=(cursor+1)%3000;
        lastJokeId=joke.id();
        lastContext=context.name();
        lastReactedEntityId=witness==null ? -1 : witness.getId();
        // Commit before chat to prevent duplicate re-entrant or multi-player requests.
        cooldown=JOKE_COOLDOWN;
        this.entityData.set(JOKE_TICKS,rareElder?JOKE_DURATION+POINT_TICKS:JOKE_DURATION);
        this.entityData.set(JOKE_SERIAL,jokeSerial()==Integer.MAX_VALUE?1:jokeSerial()+1);
        // Exactly one curse increment occurs only at this committed-joke boundary.
        if (curseJokes() < Integer.MAX_VALUE) {
            this.entityData.set(CURSE_JOKES,curseJokes()+1);
            JesterCurseSounds.curse(world,this);
        }
        setMotion(rareElder?MOTION_POINT:MOTION_CHEST,rareElder?POINT_TICKS:CHEST_TICKS);
        squashedJokeSerial=-1;
        this.getNavigation().stop();
        this.getLookControl().setLookAt(speaker,30.0f,30.0f);
        if (rareElder) {
            // ID18 is an actual three-line exchange, not the generic immediate reply.
            startRareDialogue(world,speaker,elder);
            return;
        }
        // A nearby resident visually turns and grumbles. No attack target, damage, path override, effects or loot.
        if (witness!=null) {
            witness.getLookControl().setLookAt(this,30.0f,30.0f);
            world.sendParticles(ParticleTypes.ANGRY_VILLAGER, witness.getX(), witness.getY()+witness.getBbHeight()+.15,
                witness.getZ(), 2, .18,.07,.18, 0);
        }
        boolean child=SignReactions.childNearby(this,world);
        String text="Pip: "+(child?SignJokes.manualChild(context.name(),childCursor++):joke.setup());
        String reply=child?null:witness!=null
            ? (elder!=null ? "Ancião: Anão, véi..." : golem!=null
                ? "*"+golem.getName().getString()+" encara Pip com irritação.*"
                : witness.getName().getString()+": "+joke.reaction()) : null;
        // Locally audible to nearby players. The interacting player is guaranteed even if the nearby list changes.
        speaker.sendSystemMessage(Component.literal(text));
        if(reply!=null) speaker.sendSystemMessage(Component.literal(reply));
        for(ServerPlayer other : world.players()) {
            if (other==speaker || other.isSpectator() || !other.isAlive() || other.distanceToSqr(this)>64
                || !other.hasLineOfSight(this)) continue;
            other.sendSystemMessage(Component.literal(text));
            if(reply!=null) other.sendSystemMessage(Component.literal(reply));
        }
        // The actual directed GOLEM joke is now committed and delivered: only here is the staged reaction scheduled.
        if (golem!=null && !child) golemReaction.tryStart(golem);
    }

    private static boolean isActualElder(Mob mob) {
        // Explicit native race, adult sage/elder role. White hair or a normal Villager never qualifies.
        return mob instanceof DwarfEntity dwarf && dwarf.isElder() && elderPredicate.test(mob);
    }

    private boolean validListener(ServerPlayer p) {
        return p != null && p.level()==this.level() && p.isAlive() && !p.isSpectator()
            && p.distanceToSqr(this)<=64 && p.hasLineOfSight(this);
    }

    private void startRareDialogue(ServerLevel world, ServerPlayer speaker, Mob elder) {
        dialogueSpeaker=speaker.getUUID();
        dialogueElder=elder.getUUID();
        LinkedHashSet<UUID> audience=new LinkedHashSet<>();
        audience.add(dialogueSpeaker);
        for (ServerPlayer p : world.players()) if (validListener(p)) audience.add(p.getUUID());
        dialogueAudience=Set.copyOf(audience);
        dialoguePhase=DIALOGUE_ELDER_PENDING;
        dialogueDelay=DIALOGUE_BEAT_TICKS;
        dialogueLines=0;
        lastDialogueLine="";
        this.entityData.set(DIALOGUE_TARGET,elder.getId());
        // Address the original player first. The point renderer receives the real elder entity ID.
        this.getLookControl().setLookAt(speaker,30.0f,30.0f);
        elder.getLookControl().setLookAt(this,30.0f,30.0f);
        // The first line is the committed joke. Same audience snapshot for subsequent beats.
        // The initiating player was already validated by mobInteract, including LOS.
        deliverDialogueLine(world,speaker,"Pip: "+JesterJokes.RARE_ELDER_SETUP);
    }

    private void deliverDialogueLine(ServerLevel world, ServerPlayer speaker, String line) {
        speaker.sendSystemMessage(Component.literal(line));
        for (ServerPlayer other : world.players()) {
            if(other==speaker || !dialogueAudience.contains(other.getUUID()) || !validListener(other)) continue;
            other.sendSystemMessage(Component.literal(line));
        }
        ++dialogueLines;
        dialogueSerial=dialogueSerial==Integer.MAX_VALUE?1:dialogueSerial+1;
        lastDialogueLine=line;
    }

    private void clearPendingDialogue() {
        dialoguePhase=DIALOGUE_INACTIVE;
        dialogueDelay=0;
        dialogueSpeaker=null;
        dialogueElder=null;
        dialogueAudience=Set.of();
        this.entityData.set(DIALOGUE_TARGET,-1);
    }

    /** Returns true on a transition/cancellation that consumed this motion tick. */
    private boolean tickDialogue(ServerLevel world) {
        if (!dialogueActive()) return false;
        if (quiet() || !this.isAlive() || !world.isLoaded(this.blockPosition())) {
            clearPendingDialogue();
            this.entityData.set(JOKE_TICKS,0);
            setMotion(MOTION_IDLE,0);
            return true;
        }
        ServerPlayer speaker=world.players().stream().filter(p->p.getUUID().equals(dialogueSpeaker))
            .findFirst().orElse(null);
        var entity=dialogueElder==null?null:world.getEntity(dialogueElder);
        if (!validListener(speaker) || !(entity instanceof Mob elder) || !elder.isAlive()
            || elder.level()!=world || !isActualElder(elder) || !world.isLoaded(elder.blockPosition())
            || elder.distanceToSqr(this)>36 || !this.hasLineOfSight(elder) || !elder.hasLineOfSight(this)) {
            clearPendingDialogue();
            this.entityData.set(JOKE_TICKS,0);
            setMotion(MOTION_IDLE,0);
            return true;
        }
        // Briefly get the player's attention (first two point ticks), then point/look at the actual old dwarf.
        this.getLookControl().setLookAt(dialoguePhase==DIALOGUE_ELDER_PENDING&&dialogueDelay>=9?speaker:elder,30.0f,30.0f);
        elder.getLookControl().setLookAt(this,30.0f,30.0f);
        if (--dialogueDelay>0) return false;
        if (dialoguePhase==DIALOGUE_ELDER_PENDING) {
            deliverDialogueLine(world,speaker,"Ancião: "+JesterJokes.RARE_ELDER_QUESTION);
            dialoguePhase=DIALOGUE_PUNCHLINE_PENDING;
            dialogueDelay=DIALOGUE_BEAT_TICKS;
            return false;
        }
        // Literal requested pun, spoken by PIP, not the elder. No second joke/curse transaction.
        deliverDialogueLine(world,speaker,"Pip: "+JesterJokes.RARE_ELDER_PUNCHLINE);
        world.sendParticles(ParticleTypes.ANGRY_VILLAGER,elder.getX(),elder.getY()+elder.getBbHeight()+.15,
            elder.getZ(),2,.18,.07,.18,0);
        clearPendingDialogue();
        this.entityData.set(JOKE_TICKS,JOKE_DURATION);
        setMotion(MOTION_CHEST,CHEST_TICKS);
        return true;
    }

    private static boolean isGolem(Mob mob) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getPath().contains("golem");
    }

    private JesterJokes.Context selectContext(ServerLevel world, List<Mob> nearby, boolean elder) {
        if(elder) return JesterJokes.Context.ELDER;
        if(world.dimension().identifier().getPath().contains("nether")) return JesterJokes.Context.NETHER;
        if(nearby.stream().anyMatch(JesterEntity::isGolem))
            return JesterJokes.Context.GOLEM;
        // Fixed five-by-five local inspection, no chunk tickets generated; nearest occupational fixture wins.
        int best=999; JesterJokes.Context found=JesterJokes.Context.TAVERN;
        BlockPos center=blockPosition();
        for(int x=-2;x<=2;x++) for(int z=-2;z<=2;z++) for(int y=-1;y<=1;y++) {
            int dist=x*x+y*y+z*z;
            if(dist>=best) continue;
            BlockPos pos=center.offset(x,y,z);
            if(!world.isLoaded(pos)) continue;
            var s=world.getBlockState(pos);
            JesterJokes.Context next=null;
            if(s.is(Blocks.ANVIL)||s.is(Blocks.CHIPPED_ANVIL)||s.is(Blocks.DAMAGED_ANVIL)||s.is(Blocks.BLAST_FURNACE)
                ||s.is(Blocks.SMITHING_TABLE)) next=JesterJokes.Context.FORGE;
            else if(s.is(Blocks.IRON_ORE)||s.is(Blocks.DEEPSLATE_IRON_ORE)||s.is(Blocks.COAL_ORE)
                ||s.is(Blocks.GOLD_ORE)||s.is(Blocks.COPPER_ORE)||s.is(Blocks.DIAMOND_ORE)) next=JesterJokes.Context.MINE;
            else if(s.is(Blocks.CRAFTING_TABLE)||s.is(Blocks.STONECUTTER)||s.is(Blocks.SCAFFOLDING))
                next=JesterJokes.Context.CONSTRUCTION;
            if(next!=null) {best=dist;found=next;}
        }
        return found;
    }

    @Override protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putBoolean("VMJesterQuiet",quiet());
        out.putInt("VMJesterCooldown",cooldown);
        out.putInt("VMJesterSignCooldown",signCooldown);
        out.putInt("VMJesterSignSerial",signSerial);
        ambient.save(out);
        out.putInt("VMJesterChildCursor",Math.floorMod(childCursor,3000));
        for(int i=0;i<manualCursors.length;i++)out.putInt("VMJesterManualCursor"+i,manualCursors[i]);
        for(int i=0;i<signCursors.length;i++)out.putInt("VMJesterSignCursor"+i,signCursors[i]);
        out.putInt("VMJesterCursor",cursor);
        out.putInt("VMJesterLast",lastJokeId);
        out.putInt("VMJesterSerial",jokeSerial());
        out.putInt("VMJesterCurseJokes",curseJokes());
        out.putInt("VMJesterMotionSerial",motionSerial());
        out.putInt("VMJesterLoreCooldown",loreCooldown);
    }
    @Override protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        this.entityData.set(QUIET,in.getBooleanOr("VMJesterQuiet",false));
        cooldown=Math.clamp(in.getIntOr("VMJesterCooldown",0),0,JOKE_COOLDOWN);
        signCooldown=Math.clamp(in.getIntOr("VMJesterSignCooldown",0),0,SIGN_JOKE_COOLDOWN);
        signSerial=Math.max(0,in.getIntOr("VMJesterSignSerial",0));
        ambient.load(in);
        childCursor=Math.floorMod(in.getIntOr("VMJesterChildCursor",0),3000);
        for(int i=0;i<signCursors.length;i++)signCursors[i]=Math.floorMod(in.getIntOr("VMJesterSignCursor"+i,0),3000);
        lastSignJoke="";
        cursor=Math.floorMod(in.getIntOr("VMJesterCursor",0),3000);
        for(int i=0;i<manualCursors.length;i++)manualCursors[i]=Math.floorMod(in.getIntOr("VMJesterManualCursor"+i,cursor),3000);
        lastJokeId=Math.clamp(in.getIntOr("VMJesterLast",-1),-1,JesterJokes.count()-1);
        int priorSerial = Math.max(0,in.getIntOr("VMJesterSerial",0));
        this.entityData.set(JOKE_SERIAL,priorSerial);
        // Old C58 worlds lacked curse data: the actual persisted joke serial becomes the historical count.
        // No event, pose, golem hit, or chat is replayed.
        this.entityData.set(CURSE_JOKES,Math.max(0,in.getIntOr("VMJesterCurseJokes",priorSerial)));
        this.entityData.set(MOTION_SERIAL,Math.max(0,in.getIntOr("VMJesterMotionSerial",0)));
        loreCooldown=Math.clamp(in.getIntOr("VMJesterLoreCooldown",0),0,LORE_COOLDOWN);
        this.entityData.set(JOKE_TICKS,0);
        this.entityData.set(MOTION_STATE,MOTION_IDLE);
        this.entityData.set(MOTION_TICKS,0);
        squashedJokeSerial=-1;
        lastContext="";
        lastReactedEntityId=-1;
        toggleCooldown=0;
        // Pending dialogue and audience are deliberately not saved; no chat replay on entity load.
        clearPendingDialogue();
        dialogueLines=0;
        dialogueSerial=0;
        lastDialogueLine="";
    }
}

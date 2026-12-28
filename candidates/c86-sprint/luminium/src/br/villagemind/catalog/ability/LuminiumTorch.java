package br.villagemind.catalog.ability;

import br.villagemind.catalog.CatalogGolem;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Luminium #078: the lantern focus finds one actually dark reachable floor tile.
 * Only a real owner-held torch, vanilla useItemOn and its permission callback can place it.
 * No terrain breaking, forced chunks, simulated glow, replay, autonomous spending or free items. */
public final class LuminiumTorch {
    public static final int ID=78, COOLDOWN=100;
    private static final Set<UUID> IN_FLIGHT=new HashSet<>();
    private LuminiumTorch(){}
    private static boolean ownerValid(CatalogGolem g,ServerPlayer p,ServerLevel w){
        return g.isOwnedBy(p)&&g.isAlive()&&!g.isNoAi()&&g.mode()!=CatalogGolem.UNBOUND&&g.abilityReady()
            &&p.isAlive()&&!p.isSpectator()&&!p.getAbilities().instabuild&&p.getAbilities().mayBuild&&p.level()==w
            &&g.distanceToSqr(p)<=16&&w.isPositionEntityTicking(g.blockPosition())&&w.isLoaded(p.blockPosition())
            &&w.hasChunksAt(g.blockPosition().offset(-5,-1,-5),g.blockPosition().offset(5,2,5))
            &&w.getWorldBorder().isWithinBounds(g.blockPosition())&&w.getWorldBorder().isWithinBounds(p.blockPosition())
            &&p.mayInteract(w,g.blockPosition())&&p.mayInteract(w,p.blockPosition())&&g.hasLineOfSight(p)&&p.hasLineOfSight(g);
    }
    /** Known inert floor materials only; do not click containers, controls or mod blocks. */
    private static boolean floor(BlockState s){
        return s.is(Blocks.STONE)||s.is(Blocks.COBBLESTONE)||s.is(Blocks.STONE_BRICKS)||s.is(Blocks.DEEPSLATE)
            ||s.is(Blocks.COBBLED_DEEPSLATE)||s.is(Blocks.DEEPSLATE_BRICKS)||s.is(Blocks.POLISHED_ANDESITE)
            ||s.is(Blocks.DIORITE)||s.is(Blocks.ANDESITE)||s.is(Blocks.GRANITE)||s.is(Blocks.DIRT)
            ||s.is(Blocks.GRASS_BLOCK)||s.is(Blocks.TUFF)||s.is(Blocks.TUFF_BRICKS);
    }
    private static boolean visible(ServerLevel w,Entity e,BlockPos support,Vec3 hit){
        var ray=w.clip(new ClipContext(e.getEyePosition(),hit,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,e));
        return ray.getType()==HitResult.Type.MISS||ray.getBlockPos().equals(support);
    }
    /** No reach through walls, no unfamiliar block interactions, no placement on actor feet. */
    static BlockPos choose(CatalogGolem g,ServerPlayer p,ServerLevel w){
        BlockPos origin=g.blockPosition(), best=null;double score=Double.NEGATIVE_INFINITY;
        Vec3 go=g.position(),po=p.position(),heading=p.getLookAngle();
        for(int dx=-3;dx<=3;dx++)for(int dz=-3;dz<=3;dz++){
            if(dx*dx+dz*dz>9)continue;
            BlockPos q=origin.offset(dx,0,dz), support=q.below();
            if(!w.isLoaded(q)||!w.isLoaded(support)||!w.isLoaded(q.above())||!w.isPositionEntityTicking(q)||!w.getWorldBorder().isWithinBounds(q))continue;
            if(!w.getBlockState(q).isAir()||!w.getBlockState(q.above()).isAir()||!floor(w.getBlockState(support))
                ||!w.getBlockState(support).isFaceSturdy(w,support,Direction.UP)
                ||!Blocks.TORCH.defaultBlockState().canSurvive(w,q)
                ||!p.mayInteract(w,q)||!p.mayInteract(w,support)||!p.mayUseItemAt(q,Direction.UP,p.getMainHandItem()))continue;
            int light=w.getMaxLocalRawBrightness(q);if(light>7)continue;
            Vec3 hit=new Vec3(q.getX()+.5,q.getY(),q.getZ()+.5);
            double gd=go.distanceToSqr(hit),pd=po.distanceToSqr(hit),ownerEye=p.getEyePosition().distanceToSqr(hit);
            if(gd<1.5||gd>9.0||pd<1.0||ownerEye>p.blockInteractionRange()*p.blockInteractionRange())continue;
            if(!visible(w,g,support,hit)||!visible(w,p,support,hit))continue;
            Vec3 toward=hit.subtract(po);double directional=(toward.x*heading.x+toward.z*heading.z)/Math.max(1,Math.hypot(toward.x,toward.z));
            double value=(7-light)*4+directional*2.0-gd*.18-pd*.12;
            if(value>score){score=value;best=q.immutable();}
        }
        return best;
    }
    public static InteractionResult use(CatalogGolem g,ServerPlayer p,InteractionHand hand){
        if(g.catalogId()!=ID||hand!=InteractionHand.MAIN_HAND||!p.getMainHandItem().is(Items.TORCH)||!p.getOffhandItem().is(Items.LANTERN))return InteractionResult.PASS;
        if(!(g.level() instanceof ServerLevel w)||!ownerValid(g,p,w)||!IN_FLIGHT.add(g.getUUID()))return InteractionResult.CONSUME;
        try{
            var spot=choose(g,p,w);
            if(spot==null){p.sendSystemMessage(Component.translatable("villagemind.luminium.torch.none"));return InteractionResult.CONSUME;}
            // This exact native interaction invokes Fabric UseBlockCallback before placement.
            // No direct setBlock or manual debit. Any denied or unsuccessful action leaves the ability uncommitted.
            var stack=p.getMainHandItem();int before=stack.getCount();BlockPos support=spot.below();
            var hit=new BlockHitResult(new Vec3(spot.getX()+.5,spot.getY(),spot.getZ()+.5),Direction.UP,support,false);
            var result=p.gameMode.useItemOn(p,w,stack,hand,hit);
            boolean placed=w.getBlockState(spot).is(Blocks.TORCH)&&p.getMainHandItem().getCount()==before-1;
            if(!result.consumesAction()||!placed)return InteractionResult.CONSUME;
            g.commitAbility(COOLDOWN);
            p.sendSystemMessage(Component.translatable("villagemind.luminium.torch.success"));
            if(Boolean.getBoolean("villagemind.luminium.trace"))System.out.println("VM_LUMINIUM_TORCH at="+spot+" ownerHeld="+before+"->"+p.getMainHandItem().getCount()+" serial="+g.abilitySerial());
            return InteractionResult.SUCCESS_SERVER;
        }finally{IN_FLIGHT.remove(g.getUUID());}
    }
}

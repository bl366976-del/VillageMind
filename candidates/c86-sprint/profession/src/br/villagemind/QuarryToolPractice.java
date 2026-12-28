package br.villagemind;

import br.villagemind.vce.VceMemory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;

/** Finite, local evidence of actual worn-tool breakage, not a damage or mining buff. */
public final class QuarryToolPractice {
    private QuarryToolPractice(){}
    public static final String ACTION="work.quarry.tool_break";
    private static boolean ordinaryPick(ItemStack s){
        if(s.isEmpty()||s.getCount()!=1||!s.isDamageableItem())return false;
        Item i=s.getItem();
        if(i!=Items.WOODEN_PICKAXE&&i!=Items.STONE_PICKAXE&&i!=Items.IRON_PICKAXE
            &&i!=Items.GOLDEN_PICKAXE&&i!=Items.DIAMOND_PICKAXE&&i!=Items.NETHERITE_PICKAXE)return false;
        ItemStack plain=new ItemStack(i);plain.setDamageValue(s.getDamageValue());
        return ItemStack.isSameItemSameComponents(s,plain);
    }
    private static int left(ItemStack s){return s.getMaxDamage()-s.getDamageValue();}
    private static boolean eligible(ServerPlayer p,Villager v,Object rawShop){
        ServerLevel w=p.level();
        return rawShop instanceof Workshop shop && shop.owns(p)
            && p.isAlive()&&!p.isSpectator()&&p.getAbilities().mayBuild
            && VillageMind.options.autonomy()&&VillageMind.options.work()&&VillageMind.options.harvest()
            && w.getServer().isSameThread()&&v.level()==w&&w.getEntity(v.getUUID())==v
            && v.isAlive()&&!v.isNoAi()&&!v.isRemoved()&&w.isPositionEntityTicking(v.blockPosition());
    }
    private static BlockPos rackPos(ServerPlayer p,Villager v,Workshop shop){
        BlockPos at=shop.pos(Workshop.Mark.FERRAMENTAS);
        ServerLevel w=p.level();
        if(at==null||!VceMemory.loaded(w,v.blockPosition(),at)||!w.getWorldBorder().isWithinBounds(at)
            ||!w.isPositionEntityTicking(at))return null;
        var state=w.getBlockState(at);
        if(!(state.getBlock() instanceof Counter ||state.is(Blocks.BARREL)
            ||state.is(Blocks.CHEST)&&state.getValue(ChestBlock.TYPE)==ChestType.SINGLE))return null;
        if(!(w.getBlockEntity(at) instanceof RandomizableContainerBlockEntity bin)||bin.getLootTable()!=null)return null;
        // Historical location only. Inventory contents and actual access remain the native
        // Workshop.bin responsibility at future tool selection; no permission callback here.
        return at;
    }
    /** Calls original wear exactly once. Only an actual destroyed equipped plain pick is evidence. */
    public static void wear(ItemStack tool,int amount,LivingEntity target,EquipmentSlot slot,
                            ServerPlayer p,Villager v,Object rawShop,BlockPos at,Object rawMark,Item wanted){
        BlockPos context=null;
        if(amount==1&&target==v&&slot==EquipmentSlot.OFFHAND&&rawMark==Workshop.Mark.PEDREIRA
            &&wanted==Items.COBBLESTONE&&ordinaryPick(tool)&&left(tool)==1&&v.getOffhandItem()==tool
            &&eligible(p,v,rawShop)&&VceMemory.loaded(p.level(),v.blockPosition(),at)
            &&p.level().getBlockState(at).isAir())
            context=rackPos(p,v,(Workshop)rawShop);
        // Exact native mutation, including native break events, components and tool rules.
        tool.hurtAndBreak(amount,target,slot);
        if(context!=null&&tool.isEmpty()&&v.getOffhandItem().isEmpty())
            VceMemory.noteOutcome(v,p.level(),ACTION,context,false);
    }
    /** Native best() remains authoritative unless a witnessed previous break justifies a safer plain tool. */
    public static int select(Container rack,Object rawMark,BlockState state,Object rawJob,
                             ServerPlayer p,Villager v,Object rawShop){
        Workshop.Mark mark=(Workshop.Mark)rawMark;
        int nativeSlot=FieldKit.best(rack,mark,state);
        if(nativeSlot<0 || mark!=Workshop.Mark.PEDREIRA||!state.is(Blocks.STONE)
            ||!(rawJob instanceof Job j)||j.done||!p.getUUID().equals(j.owner)
            ||j.order.action()!=Order.Action.FETCH||!j.order.field()||j.order.goods()!=Order.Goods.COBBLE
            ||!j.drops.isEmpty()||v.getInventory().countItem(Items.COBBLESTONE)!=0
            ||!eligible(p,v,rawShop))return nativeSlot;
        BlockPos context=rackPos(p,v,(Workshop)rawShop);
        if(context==null||p.level().getBlockEntity(context)!=rack
            ||VceMemory.failurePenalty(v,p.level(),ACTION,context)<=0)return nativeSlot;
        int budget=Math.clamp(j.order.amount()-j.delivered,0,8);
        ItemStack proposed=rack.getItem(nativeSlot);
        if(budget<2||!ordinaryPick(proposed)||left(proposed)>budget)return nativeSlot;
        int choice=-1;double best=-1;
        for(int i=0;i<rack.getContainerSize();i++){
            ItemStack tool=rack.getItem(i);
            if(!ordinaryPick(tool)||!FieldKit.suitable(tool,mark,state)||left(tool)<=budget)continue;
            // Same ranking among the safer eligible subset; don't change powered or enchanted tools.
            double score=100f+tool.getDestroySpeed(state)+Math.min(1000,left(tool))/10000.0;
            if(score>best){best=score;choice=i;}
        }
        return choice<0?nativeSlot:choice;
    }
}

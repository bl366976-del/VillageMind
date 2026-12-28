package br.villagemind;

import br.villagemind.vce.VceMemory;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Learn to preserve usable material in a native repair transaction, never change the recipe. */
public final class MendEconomy {
    private MendEconomy(){}
    public static final String ACTION="work.repair.input_waste";
    private static final int MAX_SLOTS=8, MIN_WASTE=8;

    private static boolean plain(ItemStack s,boolean worn){
        if(s.isEmpty()||!s.is(Items.STONE_PICKAXE)||s.getCount()!=1||!s.isDamageableItem()
           ||s.getDamageValue()<0||s.getDamageValue()>=s.getMaxDamage()||(worn&&!s.isDamaged()))return false;
        ItemStack test=new ItemStack(Items.STONE_PICKAXE);test.setDamageValue(s.getDamageValue());
        return ItemStack.isSameItemSameComponents(s,test);
    }
    private static int remaining(ItemStack s){return s.getMaxDamage()-s.getDamageValue();}
    private static boolean same(SimpleContainer left,SimpleContainer right){
        if(left.getContainerSize()!=right.getContainerSize())return false;
        for(int i=0;i<left.getContainerSize();i++)
            if(!ItemStack.matches(left.getItem(i),right.getItem(i)))return false;
        return true;
    }
    private static BlockPos context(Object rawJob,ServerPlayer p,Villager v,Object rawShop){
        if(!(rawJob instanceof Job j)||!(rawShop instanceof Workshop shop)||j.done||j.crafted
            ||j.order.action()!=Order.Action.MEND||j.order.goods()!=Order.Goods.PICK
            ||j.order.amount()!=1||j.order.field()||!p.getUUID().equals(j.owner)||!shop.owns(p)
            ||!VillageMind.options.work()||!VillageMind.options.services()||!VillageMind.options.autonomy()
            ||!p.isAlive()||p.isSpectator()||!p.getAbilities().mayBuild)return null;
        ServerLevel w=p.level();
        if(!w.getServer().isSameThread()||v.level()!=w||w.getEntity(v.getUUID())!=v
            ||!v.isAlive()||v.isRemoved()||v.isNoAi()||!w.isPositionEntityTicking(v.blockPosition()))return null;
        BlockPos at=shop.pos(Workshop.Mark.REPAROS);
        var bench=Workstations.blocks.get(Workshop.Mark.REPAROS);
        if(at==null||bench==null||!VceMemory.loaded(w,v.blockPosition(),at)
            ||!w.isPositionEntityTicking(at)||!w.getWorldBorder().isWithinBounds(at)
            ||!w.getBlockState(at).is(bench))return null;
        // Services.step already passed the real station/permission gate. No extra event callback
        // in the critical post-commit path, no reading or touching any other inventory.
        return at;
    }
    /** Observe only a concluded valid native transaction, after the actual inventory commit. */
    public static void committed(Object j,ServerPlayer p,Villager v,Object shop,
                                 SimpleContainer staged,List<?> used,ItemStack out){
        BlockPos at=context(j,p,v,shop);
        if(at==null||used==null||used.size()!=2||!plain(out,false)
            ||!(used.get(0) instanceof ItemStack a)||!(used.get(1) instanceof ItemStack b)
            ||!plain(a,true)||!plain(b,true)||!same(staged,v.getInventory()))return;
        // Actual consumed usable durability less actual delivered usable durability, not an
        // invented loss forecast. "Failure" means resource waste, not a failed repair order.
        if(remaining(a)+remaining(b)-remaining(out)>=MIN_WASTE)
            VceMemory.noteOutcome(v,p.level(),ACTION,at,false);
    }
    /**
     * Optional reranking of a native bag-only MEND batch. This mutates ONLY the same
     * disposable after-copy the original batch would mutate, never a live bag or stock.
     * The original product/insert/commit/delivery sequence remains authoritative.
     */
    public static List<ItemStack> optimized(Object rawJob,ServerPlayer p,Villager v,Object rawShop,
                                            Object rawAction,SimpleContainer after,long now){
        if(rawAction!=Order.Action.MEND||!(rawJob instanceof Job j)||j.ready<=0||now<j.ready
            ||after==v.getInventory()||after.getContainerSize()>MAX_SLOTS
            ||!same(after,v.getInventory()))return null;
        BlockPos at=context(j,p,v,rawShop);
        if(at==null||!Route.reach(v,at)||VceMemory.failurePenalty(v,p.level(),ACTION,at)<=0)return null;

        // Reproduce the exact native initial choice with its native find routine on a copy.
        var nativeCopy=Services.copy(after);
        ItemStack requirement=new ItemStack(Items.STONE_PICKAXE);
        int first=Services.find(nativeCopy,requirement,true);
        if(first<0)return null;
        ItemStack a=nativeCopy.removeItem(first,1);
        int second=Services.find(nativeCopy,requirement,true);
        if(second<0)return null; // native stock path is never intercepted
        ItemStack b=nativeCopy.removeItem(second,1);
        if(first==second||!plain(a,true)||!plain(b,true)
            ||after.getItem(first).getCount()!=1||after.getItem(second).getCount()!=1)return null;
        ItemStack baseline=Services.product(p,Order.Action.MEND,List.of(a.copy(),b.copy()));
        if(!plain(baseline,false))return null;
        int baselineInput=remaining(a)+remaining(b);
        // Only solve an actual cap/waste condition; don't alter useful native recipes.
        if(baselineInput-remaining(baseline)<MIN_WASTE)return null;

        int best=baselineInput,bestA=-1,bestB=-1;
        for(int i=0;i<after.getContainerSize();i++){
            ItemStack x=after.getItem(i);
            if(!plain(x,true))continue;
            for(int k=i+1;k<after.getContainerSize();k++){
                ItemStack y=after.getItem(k);
                if(!plain(y,true))continue;
                int sum=remaining(x)+remaining(y);
                if(sum>=best||baselineInput-sum<MIN_WASTE)continue;
                ItemStack alternative=Services.product(p,Order.Action.MEND,List.of(x.copy(),y.copy()));
                // Exact output including components, count and durability; no weaker product allowed.
                if(!ItemStack.matches(alternative,baseline))continue;
                best=sum;bestA=i;bestB=k;
            }
        }
        if(bestA<0)return null;
        var used=new ArrayList<ItemStack>(2);
        used.add(after.removeItem(bestA,1));used.add(after.removeItem(bestB,1));
        return used;
    }
}

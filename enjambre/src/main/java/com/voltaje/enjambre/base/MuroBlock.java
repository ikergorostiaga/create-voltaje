package com.voltaje.enjambre.base;

import java.util.List;

import javax.annotation.Nullable;

import com.voltaje.enjambre.nido.NidoBlockEntity;
import com.voltaje.enjambre.ser.Cuerpo;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** El muro vivo: el nido se acuerda de dónde estaba cada bloque y, si alguien lo rompe, vuelve a crecer. */
public class MuroBlock extends Block {

    /** De 0 (acaba de brotar) a 3 (entero). */
    public static final IntegerProperty BROTE = IntegerProperty.create("brote", 0, 3);
    private static final VoxelShape[] FORMAS = { Block.box(0, 0, 0, 16, 5, 16), Block.box(0, 0, 0, 16, 9, 16), Block.box(0, 0, 0, 16, 13, 16), Shapes.block() };

    public MuroBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(BROTE, 3));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(BROTE);
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter l, BlockPos q, CollisionContext c) {
        return FORMAS[st.getValue(BROTE)];
    }

    @Override
    protected void onPlace(BlockState st, Level l, BlockPos q, BlockState antes, boolean mueve) {
        super.onPlace(st, l, q, antes, mueve);
        if (!l.isClientSide && st.getValue(BROTE) < 3)
            l.scheduleTick(q, this, 7 + l.random.nextInt(5));
    }

    @Override
    protected void tick(BlockState st, ServerLevel l, BlockPos q, RandomSource r) {
        if (st.getValue(BROTE) < 3)
            l.setBlockAndUpdate(q, st.cycle(BROTE));
    }

    @Override
    public void setPlacedBy(Level l, BlockPos q, BlockState st, @Nullable LivingEntity quien, ItemStack s) {
        super.setPlacedBy(l, q, st, quien, s);
        if (quien instanceof ServerPlayer p)
            recordar(l, q, st, p);
    }

    /** El nido del que lo pone se lo apunta. */
    static void recordar(Level l, BlockPos q, BlockState st, ServerPlayer p) {
        if (Cuerpo.alien(p) == null)
            return;
        NidoBlockEntity n = NidoBlockEntity.alcanza(l, q, p);
        if (n != null)
            n.recordar(q, st, p);
        else
            p.displayClientMessage(Component.translatable("muro.voltaje_enjambre.lejos").withStyle(ChatFormatting.GOLD), true);
    }

    /** Si lo quita su dueño, el nido se olvida de él. Si es otro, no se lleva nada. */
    public static boolean quitar(Level l, BlockPos q, Player p) {
        NidoBlockEntity n = NidoBlockEntity.recuerda(l, q);
        if (n == null)
            return true;
        if (!n.es(p))
            return false;
        n.olvidar(q);
        return true;
    }

    @Override
    public BlockState playerWillDestroy(Level l, BlockPos q, BlockState st, Player p) {
        if (!l.isClientSide && p.isCreative())
            quitar(l, q, p);
        return super.playerWillDestroy(l, q, st, p);
    }

    @Override
    public void playerDestroy(Level l, Player p, BlockPos q, BlockState st, @Nullable BlockEntity be, ItemStack con) {
        if (l.isClientSide || quitar(l, q, p) && st.getValue(BROTE) == 3)
            super.playerDestroy(l, p, q, st, be, con);
    }

    @Override
    public boolean dropFromExplosion(Explosion e) {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack s, Item.TooltipContext c, List<Component> t, TooltipFlag f) {
        super.appendHoverText(s, c, t, f);
        t.add(Component.translatable(this instanceof MembranaBlock ? "edificio.voltaje_enjambre.membrana" : "edificio.voltaje_enjambre.muro").withStyle(ChatFormatting.GRAY));
    }
}

package com.voltaje.genetica;

import org.jetbrains.annotations.Nullable;

import com.voltaje.VoltajeBlockEntityTypes;
import com.voltaje.gigante.Gigante;
import com.voltaje.gigante.Planta;
import com.voltaje.granja.MaquinaGranjaBlock;
import com.voltaje.gui.AbrirGui;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;

/** El laboratorio genético: 3x3 y 4 de alto, y se pone de una vez. Lo dibuja entero su renderizador. */
public class LaboratorioBlock extends MaquinaGranjaBlock<LaboratorioBlockEntity> implements Gigante {

    public static final Planta PLANTA = Planta.caja(3, 4, "El laboratorio necesita 3x3 bloques libres y 4 de alto");

    public LaboratorioBlock(Properties p) {
        super(p, LaboratorioBlockEntity.class, () -> VoltajeBlockEntityTypes.LABORATORIO_GENETICO.get(), null);
        registerDefaultState(defaultBlockState().setValue(FRENTE, Direction.NORTH));
    }

    @Override
    public Planta planta() {
        return PLANTA;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        super.createBlockStateDefinition(b);
        b.add(FRENTE);
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState st = defaultBlockState().setValue(FRENTE, ctx.getHorizontalDirection().getOpposite());
        return cabe(ctx, st.getValue(FRENTE)) ? st : null;
    }

    @Override
    protected void onPlace(BlockState st, Level level, BlockPos pos, BlockState antes, boolean movido) {
        super.onPlace(st, level, pos, antes, movido);
        if (!level.isClientSide && !antes.is(this))
            montar(level, pos, st);
    }

    @Override
    protected void onRemove(BlockState st, Level level, BlockPos pos, BlockState nuevo, boolean movido) {
        if (!level.isClientSide && !st.is(nuevo.getBlock()))
            desmontar(level, pos, st);
        super.onRemove(st, level, pos, nuevo, movido);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack s, BlockState st, Level level, BlockPos pos, Player p, InteractionHand mano, BlockHitResult hit) {
        // una muestra en la mano va directa a su bandeja
        if (Adn.bicho(s) != null && level.getBlockEntity(pos) instanceof LaboratorioBlockEntity l && l.meterMuestra(s, p))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        return super.useItemOn(s, st, level, pos, p, mano, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState st, Level level, BlockPos pos, Player p, BlockHitResult hit) {
        if (AbrirGui.esLlave(p.getMainHandItem()))
            return InteractionResult.PASS;
        if (p instanceof ServerPlayer sp && level.getBlockEntity(pos) instanceof LaboratorioBlockEntity l)
            sp.openMenu(new SimpleMenuProvider((id, inv, q) -> new LaboratorioMenu(id, inv, l), Component.translatable("block.voltaje.laboratorio_genetico")), buf -> buf.writeBlockPos(pos));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected RenderShape getRenderShape(BlockState st) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected float getShadeBrightness(BlockState st, BlockGetter level, BlockPos pos) {
        return 1;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState st, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    protected boolean isPathfindable(BlockState st, PathComputationType tipo) {
        return false;
    }
}

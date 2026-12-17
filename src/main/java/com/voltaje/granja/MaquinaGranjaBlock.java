package com.voltaje.granja;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.gui.AbrirGui;
import com.voltaje.gui.TipoGui;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Bloque de las máquinas de área. Clic derecho abre su pantalla (si tiene). */
public class MaquinaGranjaBlock<T extends MaquinaGranja> extends Block implements IBE<T>, IWrenchable {

    /** Si está trabajando (cambia la textura y da luz). */
    public static final BooleanProperty ACTIVA = BooleanProperty.create("activa");

    private final Class<T> clase;
    private final Supplier<BlockEntityType<? extends T>> tipo;
    @Nullable
    private final TipoGui gui;

    public MaquinaGranjaBlock(Properties properties, Class<T> clase, Supplier<BlockEntityType<? extends T>> tipo,
            @Nullable TipoGui gui) {
        super(properties);
        this.clase = clase;
        this.tipo = tipo;
        this.gui = gui;
        registerDefaultState(defaultBlockState().setValue(ACTIVA, false));
    }

    public static int luz(BlockState state) {
        return state.getValue(ACTIVA) ? 9 : 0;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVA);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (AbrirGui.esLlave(stack))
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        if (stack.getItem() instanceof com.voltaje.item.MejoraItem mejora) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof MaquinaGranja m) {
                int antes = m.mejoras(mejora.tipo);
                net.minecraft.network.chat.Component msg = m.instalarMejora(mejora.tipo);
                if (m.mejoras(mejora.tipo) > antes && !player.isCreative())
                    stack.shrink(1);
                player.displayClientMessage(msg, true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof MaquinaGranja m)
            m.alAbrir(player);
        if (gui == null)
            return InteractionResult.PASS;
        if (!level.isClientSide)
            AbrirGui.abrir(player, level.getBlockEntity(pos), gui);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()))
            withBlockEntityDo(level, pos, MaquinaGranja::soltarContenido);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public Class<T> getBlockEntityClass() {
        return clase;
    }

    @Override
    public BlockEntityType<? extends T> getBlockEntityType() {
        return tipo.get();
    }
}

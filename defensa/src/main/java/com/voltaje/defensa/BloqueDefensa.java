package com.voltaje.defensa;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.AllItems;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Bloque sencillo con block entity, como {@link BloqueConBE}, pero que además puede abrir una pantalla propia, dar
 * señal de redstone, apuntar a su dueño y hacer algo al romperse. Cada cosa la pide el block entity con su interfaz.
 */
public class BloqueDefensa<T extends BlockEntity> extends BloqueConBE<T> {

    /** Abre una pantalla en el lado del jugador al hacer clic derecho. */
    public interface ConPantalla {
        void abrirPantalla();
    }

    /** Da señal de redstone por todos los lados. */
    public interface ConSenal {
        int senal();
    }

    /** Lo que lee un comparador. */
    public interface ConComparador {
        int comparador();
    }

    /** Quiere saber quién lo ha puesto. */
    public interface ConDueno {
        void setDueno(Player p);
    }

    /** Hace algo cuando lo rompen. */
    public interface AlRomper {
        void alRomper();
    }

    public BloqueDefensa(Properties properties, Class<T> clase, Supplier<BlockEntityType<? extends T>> tipo, @Nullable VoxelShape forma) {
        super(properties, clase, tipo, forma);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity quien, ItemStack stack) {
        super.setPlacedBy(level, pos, state, quien, stack);
        if (!level.isClientSide && quien instanceof Player p && level.getBlockEntity(pos) instanceof ConDueno d)
            d.setDueno(p);
    }

    /** Los que tienen pantalla o botón se usan aunque se lleve algo en la mano, un arma por ejemplo (menos la llave de Create, que los gira y los quita). */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        BlockEntity be = level.getBlockEntity(pos);
        if ((be instanceof ConPantalla || be instanceof Usable) && !AllItems.WRENCH.isIn(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof ConPantalla c) {
            if (level.isClientSide)
                c.abrirPantalla();
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    /** Lleva al block entity los avisos del servidor: un disparo, un golpe... */
    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        BlockEntity be = level.getBlockEntity(pos);
        return be != null && be.triggerEvent(id, param);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof AlRomper r)
            r.alRomper();
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return level.getBlockEntity(pos) instanceof ConSenal s ? s.senal() : 0;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof ConComparador c ? c.comparador() : 0;
    }
}

package com.voltaje.generador;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.granja.MaquinaGranjaBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Un bloque sencillo con block entity y la propiedad "activa" (cambia la textura y da luz).
 * Clic derecho con la mano vacía llama a {@link Usable#usar} si el block entity lo tiene.
 */
public class BloqueConBE<T extends BlockEntity> extends Block implements IBE<T>, IWrenchable {

    public static final BooleanProperty ACTIVA = MaquinaGranjaBlock.ACTIVA;

    /** Lo que hace un block entity cuando le hacen clic derecho con la mano vacía. */
    public interface Usable {
        void usar(Player player, boolean agachado);
    }

    private final Class<T> clase;
    private final Supplier<BlockEntityType<? extends T>> tipo;
    @Nullable
    private final VoxelShape forma;

    public BloqueConBE(Properties properties, Class<T> clase, Supplier<BlockEntityType<? extends T>> tipo, @Nullable VoxelShape forma) {
        super(properties);
        this.clase = clase;
        this.tipo = tipo;
        this.forma = forma;
        registerDefaultState(defaultBlockState().setValue(ACTIVA, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVA);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return forma != null ? forma : Shapes.block();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        return stack.isEmpty() ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
                : ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof Usable u))
            return InteractionResult.PASS;
        if (!level.isClientSide)
            u.usar(player, player.isShiftKeyDown());
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Pone la propiedad "activa" si ha cambiado. */
    public static void activa(Level level, BlockPos pos, boolean valor) {
        BlockState st = level.getBlockState(pos);
        if (st.hasProperty(ACTIVA) && st.getValue(ACTIVA) != valor)
            level.setBlock(pos, st.setValue(ACTIVA, valor), Block.UPDATE_ALL);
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

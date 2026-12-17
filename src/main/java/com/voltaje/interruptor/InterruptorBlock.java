package com.voltaje.interruptor;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;
import com.voltaje.caras.ConCaras;
import com.voltaje.caras.RolCara;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Relé y disyuntor: se ponen en medio de un cable, como el medidor. La energía entra por detrás y sale por delante.
 * - Relé: solo deja pasar la energía mientras le llega una senal de redstone.
 * - Disyuntor: deja pasar hasta un límite; si se le pide más durante un rato, salta y corta.
 *   Clic derecho: cambia el límite (o lo rearma si ha saltado). Agachado + clic derecho: pantalla de caras.
 */
public class InterruptorBlock extends Block implements IBE<InterruptorBlockEntity>, IWrenchable, ConCaras {

    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    /** Si deja pasar la energía ahora mismo. */
    public static final BooleanProperty CERRADO = BooleanProperty.create("cerrado");

    public final boolean disyuntor;

    public InterruptorBlock(Properties properties, boolean disyuntor) {
        super(properties);
        this.disyuntor = disyuntor;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(CERRADO, disyuntor));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CERRADO);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction dir = context.getPlayer() != null && context.getPlayer().isShiftKeyDown()
                ? context.getNearestLookingDirection()
                : context.getHorizontalDirection();
        BlockState st = defaultBlockState().setValue(FACING, dir);
        if (!disyuntor)
            st = st.setValue(CERRADO, context.getLevel().hasNeighborSignal(context.getClickedPos()));
        return st;
    }

    /** El relé mira la redstone cada vez que cambia algo al lado. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moving) {
        super.neighborChanged(state, level, pos, block, from, moving);
        if (disyuntor || level.isClientSide)
            return;
        boolean senal = level.hasNeighborSignal(pos);
        if (senal != state.getValue(CERRADO)) {
            level.setBlock(pos, state.setValue(CERRADO, senal), Block.UPDATE_ALL);
            level.playSound(null, pos, senal ? net.minecraft.sounds.SoundEvents.COPPER_TRAPDOOR_OPEN
                    : net.minecraft.sounds.SoundEvents.COPPER_TRAPDOOR_CLOSE, net.minecraft.sounds.SoundSource.BLOCKS, 0.5f, 1.6f);
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        return stack.isEmpty() ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
                : ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!disyuntor || player.isShiftKeyDown()) {
            if (level.isClientSide)
                com.voltaje.client.PantallaCaras.abrir(pos);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> be.clicDisyuntor(player));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public RolCara rol(BlockState state, Direction cara) {
        Direction out = state.getValue(FACING);
        if (cara == out)
            return RolCara.SALIDA;
        return cara == out.getOpposite() ? RolCara.ENTRADA : RolCara.NADA;
    }

    @Override
    public String explicacion() {
        return disyuntor
                ? "La energía entra por la cara azul y sale por la naranja. Si pasa más del límite, el disyuntor salta."
                : "La energía entra por la cara azul y sale por la naranja, pero solo mientras le llega redstone.";
    }

    @Override
    public Class<InterruptorBlockEntity> getBlockEntityClass() {
        return InterruptorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends InterruptorBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.INTERRUPTOR.get();
    }
}

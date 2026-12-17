package com.voltaje.bomba;

import com.simibubi.create.content.fluids.pump.PumpBlock;
import com.simibubi.create.content.fluids.pump.PumpBlockEntity;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Bomba eléctrica: funciona igual que la bomba mecánica de Create (con sus tuberías),
 * pero en vez de un eje gasta FE. Aspira por detrás y empuja por delante.
 */
public class BombaElectricaBlock extends PumpBlock implements com.voltaje.caras.ConCaras {

    public static final BooleanProperty ACTIVA = BooleanProperty.create("activa");

    public BombaElectricaBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(ACTIVA, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ACTIVA);
    }

    /** No es un engranaje: no se une a ruedas dentadas ni ejes. */
    @Override
    public boolean isSmallCog() {
        return false;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return false;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    /** Con algo en la mano se usa el objeto (por ejemplo, poner una tubería). Con la mano vacía se abre la pantalla de caras. */
    @Override
    protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack stack, BlockState state,
            net.minecraft.world.level.Level level, BlockPos pos, net.minecraft.world.entity.player.Player player,
            net.minecraft.world.InteractionHand hand, net.minecraft.world.phys.BlockHitResult hit) {
        return stack.isEmpty() ? net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
                : net.minecraft.world.ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected net.minecraft.world.InteractionResult useWithoutItem(BlockState state, net.minecraft.world.level.Level level,
            BlockPos pos, net.minecraft.world.entity.player.Player player, net.minecraft.world.phys.BlockHitResult hit) {
        if (level.isClientSide)
            com.voltaje.client.PantallaCaras.abrir(pos);
        return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public com.voltaje.caras.RolCara rol(BlockState state, Direction cara) {
        Direction out = state.getValue(FACING);
        if (cara == out)
            return com.voltaje.caras.RolCara.SALIDA;
        return cara == out.getOpposite() ? com.voltaje.caras.RolCara.ENTRADA : com.voltaje.caras.RolCara.ENERGIA;
    }

    @Override
    public String texto(com.voltaje.caras.RolCara rol) {
        return switch (rol) {
            case SALIDA -> "Empuja";
            case ENTRADA -> "Aspira";
            default -> rol.texto;
        };
    }

    @Override
    public String explicacion() {
        return "El fluido entra por la cara azul y sale por la naranja. La energía le entra por las amarillas.";
    }

    /** Gira la bomba como lo haría la llave inglesa de Create y avisa a las tuberías. */
    @Override
    public void ponerSalida(net.minecraft.world.level.Level level, BlockPos pos, BlockState state, Direction salida) {
        Direction antes = state.getValue(FACING);
        com.simibubi.create.content.kinetics.base.KineticBlockEntity.switchToBlockState(level, pos, state.setValue(FACING, salida));
        level.invalidateCapabilities(pos);
        if (level.getBlockEntity(pos) instanceof BombaElectricaBlockEntity bomba)
            bomba.alGirar(antes);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public Class<PumpBlockEntity> getBlockEntityClass() {
        return (Class) BombaElectricaBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PumpBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.BOMBA.get();
    }
}

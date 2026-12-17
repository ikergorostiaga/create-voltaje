package com.voltaje.tubo;

import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;
import com.voltaje.caras.ConCaras;
import com.voltaje.caras.RolCara;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;

/**
 * Tubo de objetos (de cobre, oro o superconductor). Se une solo a otros tubos y a cofres, máquinas
 * y cualquier cosa con inventario. Las caras en modo "saca" (con el aro naranja) sacan cosas de su
 * inventario y la red las reparte entre los demás inventarios conectados.
 * Clic derecho con la mano vacía abre la pantalla de caras para elegir qué hace cada lado.
 */
public class TuboBlock extends Block implements IBE<TuboBlockEntity>, ConCaras {

    public static final Map<Direction, EnumProperty<ModoTubo>> PROPS = new EnumMap<>(Direction.class);
    static {
        for (Direction d : Direction.values())
            PROPS.put(d, EnumProperty.create(d.getSerializedName(), ModoTubo.class));
    }

    private static final VoxelShape NUCLEO = Block.box(5, 5, 5, 11, 11, 11);
    private static final Map<Direction, VoxelShape> BRAZOS = Map.of(
            Direction.NORTH, Block.box(5, 5, 0, 11, 11, 5),
            Direction.SOUTH, Block.box(5, 5, 11, 11, 11, 16),
            Direction.WEST, Block.box(0, 5, 5, 5, 11, 11),
            Direction.EAST, Block.box(11, 5, 5, 16, 11, 11),
            Direction.DOWN, Block.box(5, 0, 5, 11, 5, 11),
            Direction.UP, Block.box(5, 11, 5, 11, 16, 11));
    private final Map<BlockState, VoxelShape> formas = new ConcurrentHashMap<>();
    public final NivelTubo nivel;

    public TuboBlock(Properties properties, NivelTubo nivel) {
        super(properties);
        this.nivel = nivel;
        BlockState st = stateDefinition.any();
        for (EnumProperty<ModoTubo> p : PROPS.values())
            st = st.setValue(p, ModoTubo.NADA);
        registerDefaultState(st);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        for (Direction d : Direction.values())
            builder.add(PROPS.get(d));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return formas.computeIfAbsent(state, s -> {
            VoxelShape forma = NUCLEO;
            for (Direction d : Direction.values())
                if (s.getValue(PROPS.get(d)) != ModoTubo.NADA)
                    forma = Shapes.or(forma, BRAZOS.get(d));
            return forma;
        });
    }

    // ------------------------------------------------------------------ conexiones

    /** Qué debería hacer la cara {@code d} según lo que hay al lado (respetando lo que eligió el jugador). */
    public static ModoTubo calcular(LevelAccessor level, BlockPos pos, BlockState state, Direction d) {
        if (level.getBlockEntity(pos) instanceof TuboBlockEntity be && be.cerrada(d))
            return ModoTubo.NADA;
        BlockPos n = pos.relative(d);
        BlockState ns = level.getBlockState(n);
        if (ns.getBlock() instanceof TuboBlock) {
            if (level.getBlockEntity(n) instanceof TuboBlockEntity otro && otro.cerrada(d.getOpposite()))
                return ModoTubo.NADA;
            return ModoTubo.CONECTA;
        }
        if (level instanceof Level real && real.getCapability(Capabilities.ItemHandler.BLOCK, n, d.getOpposite()) != null)
            return state.getValue(PROPS.get(d)) == ModoTubo.SACA ? ModoTubo.SACA : ModoTubo.CONECTA;
        return ModoTubo.NADA;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState st = defaultBlockState();
        for (Direction d : Direction.values())
            st = st.setValue(PROPS.get(d), calcular(context.getLevel(), context.getClickedPos(), st, d));
        // Si lo pones haciendo clic en un cofre (o en otro inventario), esa cara saca de él
        Direction hacia = context.getClickedFace().getOpposite();
        if (st.getValue(PROPS.get(hacia)) == ModoTubo.CONECTA
                && !(context.getLevel().getBlockState(context.getClickedPos().relative(hacia)).getBlock() instanceof TuboBlock)) {
            st = st.setValue(PROPS.get(hacia), ModoTubo.SACA);
            if (!context.getLevel().isClientSide && context.getPlayer() != null)
                context.getPlayer().displayClientMessage(net.minecraft.network.chat.Component.literal(
                        "El tubo saca objetos de ese inventario (clic derecho con la mano vacía para cambiarlo)"), true);
        }
        return st;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
            LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return state.setValue(PROPS.get(direction), calcular(level, pos, state, direction));
    }

    /** Vuelve a mirar todas las caras (cuando se pone un cofre al lado, que no siempre avisa). */
    public static void refrescar(Level level, BlockPos pos) {
        BlockState st = level.getBlockState(pos);
        if (!(st.getBlock() instanceof TuboBlock))
            return;
        BlockState nuevo = st;
        for (Direction d : Direction.values())
            nuevo = nuevo.setValue(PROPS.get(d), calcular(level, pos, nuevo, d));
        if (nuevo != st)
            level.setBlock(pos, nuevo, Block.UPDATE_ALL);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (oldState != state)
            TuboRed.invalidar(level);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            TuboRed.invalidar(level);
            withBlockEntityDo(level, pos, TuboBlockEntity::soltarFiltro);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    // ------------------------------------------------------------------ clic derecho y pantalla de caras

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        return stack.isEmpty() ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
                : ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (level.isClientSide)
            com.voltaje.client.PantallaCaras.abrir(pos);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public RolCara rol(BlockState state, Direction cara) {
        return switch (state.getValue(PROPS.get(cara))) {
            case SACA -> RolCara.ENTRADA;
            case CONECTA -> RolCara.SALIDA;
            case NADA -> RolCara.NADA;
        };
    }

    @Override
    public RolCara rol(BlockGetter level, BlockPos pos, BlockState state, Direction cara) {
        ModoTubo m = state.getValue(PROPS.get(cara));
        if (m == ModoTubo.CONECTA && level.getBlockState(pos.relative(cara)).getBlock() instanceof TuboBlock)
            return RolCara.ENERGIA;
        return rol(state, cara);
    }

    @Override
    public String texto(RolCara rol) {
        return switch (rol) {
            case ENTRADA -> "Saca";
            case SALIDA -> "Mete";
            case ENERGIA -> "Tubo";
            case NADA -> "Nada";
        };
    }

    @Override
    public boolean caraPorCara() {
        return true;
    }

    @Override
    public String explicacion() {
        return "Saca (azul): coge cosas de ese inventario. Mete (naranja): deja cosas ahí. Tubo (amarillo): sigue la red.";
    }

    @Override
    public void ciclar(Level level, BlockPos pos, BlockState state, Direction cara, boolean atras) {
        if (!(level.getBlockEntity(pos) instanceof TuboBlockEntity be))
            return;
        BlockPos n = pos.relative(cara);
        boolean esTubo = level.getBlockState(n).getBlock() instanceof TuboBlock;
        boolean inventario = !esTubo && level.getCapability(Capabilities.ItemHandler.BLOCK, n, cara.getOpposite()) != null;
        EnumProperty<ModoTubo> prop = PROPS.get(cara);
        if (esTubo) {
            be.cerrar(cara, !be.cerrada(cara));
            level.setBlock(pos, state.setValue(prop, calcular(level, pos, state, cara)), Block.UPDATE_ALL);
        } else if (inventario) {
            // Mete -> Saca -> Nada -> Mete
            int ahora = be.cerrada(cara) ? 2 : state.getValue(prop) == ModoTubo.SACA ? 1 : 0;
            int luego = (ahora + (atras ? 2 : 1)) % 3;
            be.cerrar(cara, luego == 2);
            ModoTubo m = luego == 0 ? ModoTubo.CONECTA : luego == 1 ? ModoTubo.SACA : ModoTubo.NADA;
            level.setBlock(pos, state.setValue(prop, m), Block.UPDATE_ALL);
        } else if (be.cerrada(cara)) {
            be.cerrar(cara, false);
        }
        TuboRed.invalidar(level);
    }

    @Override
    public Class<TuboBlockEntity> getBlockEntityClass() {
        return TuboBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TuboBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.TUBO.get();
    }
}

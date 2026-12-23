package com.voltaje.viaje;

import com.simibubi.create.content.equipment.wrench.IWrenchable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Tubo de cristal por el que viajan los jugadores de una {@link EstacionTuboBlock estación} a otra. Se une solo a los tubos y a
 * las estaciones que toca; en los tramos rectos es redondo, y en las curvas y los cruces, un cubo con marco de acero.
 */
public class TuboViajeBlock extends Block implements IWrenchable {

    /** El eje de un tramo recto, o nudo si es una curva o un cruce. */
    public enum Forma implements StringRepresentable {
        X, Y, Z, NUDO;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    public static final EnumProperty<Forma> FORMA = EnumProperty.create("forma", Forma.class);
    private static final VoxelShape CUBO = Block.box(0.25, 0.25, 0.25, 15.75, 15.75, 15.75);

    public TuboViajeBlock(Properties properties) {
        super(properties);
        BlockState st = defaultBlockState().setValue(FORMA, Forma.Z);
        for (Direction d : Direction.values())
            st = st.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d), false);
        registerDefaultState(st);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FORMA, PipeBlock.NORTH, PipeBlock.SOUTH, PipeBlock.EAST, PipeBlock.WEST, PipeBlock.UP, PipeBlock.DOWN);
    }

    /** Si por esa cara de ese bloque se puede entrar o salir de un tubo. {@code cara} es la del propio bloque. */
    public static boolean seUne(BlockState st, Direction cara) {
        return st.getBlock() instanceof TuboViajeBlock || st.getBlock() instanceof EstacionTuboBlock && st.getValue(EstacionTuboBlock.FACING) != cara;
    }

    public static boolean une(BlockState st, Direction d) {
        return st.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d));
    }

    private static BlockState forma(BlockState st) {
        int n = 0;
        for (Direction d : Direction.values())
            if (une(st, d))
                n++;
        if (n == 0)
            return st.getValue(FORMA) == Forma.NUDO ? st.setValue(FORMA, Forma.Z) : st;
        for (Direction.Axis e : Direction.Axis.values()) {
            int en = 0;
            for (Direction d : Direction.values())
                if (d.getAxis() == e && une(st, d))
                    en++;
            if (en == n)
                return st.setValue(FORMA, switch (e) {
                    case X -> Forma.X;
                    case Y -> Forma.Y;
                    case Z -> Forma.Z;
                });
        }
        return st.setValue(FORMA, Forma.NUDO);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState st = defaultBlockState().setValue(FORMA, switch (ctx.getClickedFace().getAxis()) {
            case X -> Forma.X;
            case Y -> Forma.Y;
            case Z -> Forma.Z;
        });
        for (Direction d : Direction.values())
            st = st.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d), seUne(ctx.getLevel().getBlockState(ctx.getClickedPos().relative(d)), d.getOpposite()));
        return forma(st);
    }

    @Override
    protected BlockState updateShape(BlockState st, Direction d, BlockState vecino, LevelAccessor level, BlockPos pos, BlockPos vecinoPos) {
        return forma(st.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d), seUne(vecino, d.getOpposite())));
    }

    @Override
    protected BlockState rotate(BlockState st, Rotation rot) {
        BlockState r = st;
        for (Direction d : Direction.Plane.HORIZONTAL)
            r = r.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(rot.rotate(d)), une(st, d));
        return forma(r);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return CUBO;
    }

    /** La cámara en tercera persona atraviesa el cristal: así se ve desde fuera al que viaja. */
    @Override
    protected VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    /** Entre dos tramos unidos no se dibuja la tapa. */
    @Override
    protected boolean skipRendering(BlockState st, BlockState otro, Direction d) {
        return otro.getBlock() instanceof TuboViajeBlock && une(st, d) || super.skipRendering(st, otro, d);
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }
}

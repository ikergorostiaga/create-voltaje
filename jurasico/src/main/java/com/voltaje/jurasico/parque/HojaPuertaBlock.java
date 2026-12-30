package com.voltaje.jurasico.parque;

import org.jetbrains.annotations.Nullable;

import com.voltaje.gigante.Gigante;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** El hueco de la puerta del parque: invisible, con cuerpo solo cuando está cerrada. Las hojas las dibuja la puerta. */
public class HojaPuertaBlock extends Block {

    public static final EnumProperty<Direction.Axis> EJE = BlockStateProperties.HORIZONTAL_AXIS;
    public static final BooleanProperty ABIERTA = BlockStateProperties.OPEN;
    private static final VoxelShape X = Block.box(0, 0, 5, 16, 16, 11), Z = Block.box(5, 0, 0, 11, 16, 16);

    public HojaPuertaBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(EJE, Direction.Axis.X).setValue(ABIERTA, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(EJE, ABIERTA);
    }

    @Override
    protected BlockState rotate(BlockState st, net.minecraft.world.level.block.Rotation r) {
        return r == net.minecraft.world.level.block.Rotation.CLOCKWISE_90 || r == net.minecraft.world.level.block.Rotation.COUNTERCLOCKWISE_90
                ? st.setValue(EJE, st.getValue(EJE) == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X) : st;
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter l, BlockPos p, CollisionContext c) {
        return st.getValue(ABIERTA) ? Shapes.empty() : st.getValue(EJE) == Direction.Axis.X ? X : Z;
    }

    @Override
    protected RenderShape getRenderShape(BlockState st) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected boolean isPathfindable(BlockState st, PathComputationType t) {
        return st.getValue(ABIERTA);
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState st, BlockGetter l, BlockPos p) {
        return true;
    }

    @Override
    protected float getShadeBrightness(BlockState st, BlockGetter l, BlockPos p) {
        return 1;
    }

    /** La puerta de la que es: abajo del todo y a un lado. */
    @Nullable
    private static BlockPos base(BlockState st, LevelReader l, BlockPos p) {
        while (l.getBlockState(p.below()).getBlock() instanceof HojaPuertaBlock)
            p = p.below();
        for (Direction d : Direction.Plane.HORIZONTAL)
            if (d.getAxis() == st.getValue(EJE))
                for (int i = 1; i <= PuertaParqueBlock.ANCHO; i++) {
                    BlockState q = l.getBlockState(p.relative(d, i));
                    if (q.getBlock() instanceof PuertaParqueBlock && PuertaParqueBlock.lado(q.getValue(Gigante.FRENTE)) == d.getOpposite())
                        return p.relative(d, i);
                    if (!(q.getBlock() instanceof HojaPuertaBlock))
                        break;
                }
        return null;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState st, Level l, BlockPos p, Player j, BlockHitResult hit) {
        BlockPos b = base(st, l, p);
        return b == null ? InteractionResult.PASS : l.getBlockState(b).useWithoutItem(l, j, hit.withPosition(b));
    }

    @Override
    public BlockState playerWillDestroy(Level l, BlockPos p, BlockState st, Player j) {
        if (!l.isClientSide)
            Gigante.romper(l, base(st, l, p), j);
        return super.playerWillDestroy(l, p, st, j);
    }

    @Override
    public ItemStack getCloneItemStack(BlockState st, HitResult hit, LevelReader l, BlockPos p, Player j) {
        return new ItemStack(com.voltaje.jurasico.JurasicoBlocks.PUERTA.get());
    }
}

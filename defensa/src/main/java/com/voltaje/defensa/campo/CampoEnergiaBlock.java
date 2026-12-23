package com.voltaje.defensa.campo;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.DefensaBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * El campo de fuerza que hay entre dos postes de energía. Solo frena a los enemigos y a lo que disparan: los jugadores, los
 * animales y las torretas lo atraviesan. Lo ponen y lo quitan los postes; si falta uno, se deshace entero.
 */
public class CampoEnergiaBlock extends Block {

    /** Por dónde se extiende (la línea que une los dos postes). */
    public static final EnumProperty<Direction.Axis> EJE = BlockStateProperties.HORIZONTAL_AXIS;

    /** 1: el lado oeste (o norte) toca un poste. 2: el este (o sur). El dibujo se alarga hasta el poste, que es más fino. */
    public static final IntegerProperty TOPE = IntegerProperty.create("tope", 0, 3);

    private static final VoxelShape FORMA_X = Block.box(0, 0, 6, 16, 16, 10), FORMA_Z = Block.box(6, 0, 0, 10, 16, 16);

    public CampoEnergiaBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(EJE, Direction.Axis.X).setValue(TOPE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(EJE, TOPE);
    }

    /** No se puede señalar: los clics pasan a través. */
    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return context instanceof EntityCollisionContext c && frena(c.getEntity())
                ? state.getValue(EJE) == Direction.Axis.X ? FORMA_X : FORMA_Z : Shapes.empty();
    }

    @Override
    protected VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    private static boolean frena(@Nullable Entity e) {
        return e instanceof Enemy || e instanceof Projectile p && p.getOwner() instanceof Enemy;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    /** Los trozos pegados se ven como uno solo. */
    @Override
    protected boolean skipRendering(BlockState state, BlockState otro, Direction lado) {
        return otro.is(this) && otro.getValue(EJE) == state.getValue(EJE) || super.skipRendering(state, otro, lado);
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1;
    }

    /** Los monstruos saben que por ahí no se pasa. */
    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return true;
    }

    private static boolean sigue(BlockState vecino, Direction.Axis eje) {
        return vecino.is(DefensaBlocks.POSTE_ENERGIA.get()) || vecino.is(DefensaBlocks.CAMPO_ENERGIA.get()) && vecino.getValue(EJE) == eje;
    }

    /** Si se corta por un lado, se deshace (y así todo el campo, trozo a trozo). */
    @Override
    protected BlockState updateShape(BlockState state, Direction lado, BlockState vecino, LevelAccessor level, BlockPos pos, BlockPos posVecino) {
        if (lado.getAxis() == state.getValue(EJE) && !sigue(vecino, lado.getAxis()))
            return Blocks.AIR.defaultBlockState();
        return state;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity e) {
        if (!level.isClientSide && e instanceof Enemy && e instanceof LivingEntity le && le.invulnerableTime <= 10) {
            PosteEnergiaBlockEntity p = poste(level, pos, state);
            if (p != null)
                p.calambrazo(le);
        }
    }

    /** El poste del que sale este trozo (el del oeste o el del norte). */
    @Nullable
    public static PosteEnergiaBlockEntity poste(Level level, BlockPos pos, BlockState state) {
        Direction d = state.getValue(EJE) == Direction.Axis.X ? Direction.WEST : Direction.NORTH;
        BlockPos.MutableBlockPos p = pos.mutable();
        for (int i = 0; i <= PosteEnergiaBlockEntity.LARGO; i++) {
            p.move(d);
            if (level.getBlockEntity(p) instanceof PosteEnergiaBlockEntity b)
                return b;
            if (!level.getBlockState(p).is(state.getBlock()))
                return null;
        }
        return null;
    }
}

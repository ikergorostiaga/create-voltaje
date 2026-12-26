package com.voltaje.central;

import com.mojang.serialization.MapCodec;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Válvula de refrigerante: suelta un chorro helado hacia delante que congela y empuja a los monstruos. A Argos, si está cerca, le
 * da un choque térmico y se cae. Tarda un rato en volver a tener presión (o al momento, con una señal de redstone).
 */
public class ValvulaBlock extends HorizontalDirectionalBlock {

    public static final MapCodec<ValvulaBlock> CODEC = simpleCodec(ValvulaBlock::new);
    public static final BooleanProperty LISTA = BlockStateProperties.ENABLED;
    public static final int RECARGA = 700, ALCANCE = 9;
    private static final VoxelShape[] FORMAS = { box(1, 1, 0, 15, 15, 9), box(7, 1, 1, 16, 15, 15), box(1, 1, 7, 15, 15, 16), box(0, 1, 1, 9, 15, 15) };

    public ValvulaBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LISTA, true));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING, LISTA);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    /** El 2D de cada dirección: sur, oeste, norte, este; la válvula está pegada a la pared de detrás. */
    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FORMAS[state.getValue(FACING).get2DDataValue()];
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level instanceof ServerLevel s))
            return InteractionResult.SUCCESS;
        if (!state.getValue(LISTA)) {
            player.displayClientMessage(Component.literal("Todavía no hay presión").withStyle(ChatFormatting.RED), true);
            return InteractionResult.CONSUME;
        }
        soltar(s, pos, state);
        return InteractionResult.CONSUME;
    }

    public void soltar(ServerLevel s, BlockPos pos, BlockState state) {
        s.setBlockAndUpdate(pos, state.setValue(LISTA, false));
        s.scheduleTick(pos, this, RECARGA);
        Vec3 d = Vec3.atLowerCornerOf(state.getValue(FACING).getNormal()), c = pos.getCenter();
        s.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 2f, 0.6f);
        s.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1f, 0.7f);
        for (int i = 1; i <= ALCANCE; i++) {
            Vec3 p = c.add(d.scale(i * 0.9));
            s.sendParticles(ParticleTypes.CLOUD, p.x, p.y, p.z, 10, 0.12 * i, 0.12 * i, 0.12 * i, 0.03);
            s.sendParticles(ParticleTypes.SNOWFLAKE, p.x, p.y, p.z, 8, 0.12 * i, 0.12 * i, 0.12 * i, 0.03);
        }
        AABB zona = new AABB(c, c.add(d.scale(ALCANCE))).inflate(2.2, 1.6, 2.2);
        for (LivingEntity e : s.getEntitiesOfClass(LivingEntity.class, zona, x -> x.isAlive() && x instanceof Enemy && !(x instanceof ArgosEntity))) {
            e.setTicksFrozen(e.getTicksRequiredToFreeze() + 140);
            e.hurt(s.damageSources().freeze(), 5);
            e.knockback(1.1, -d.x, -d.z);
        }
        // Argos es enorme: basta con que le roce
        for (Entity e : s.getEntities((Entity) null, zona.inflate(2.5, 3, 2.5), x -> x instanceof ArgosEntity))
            ((ArgosEntity) e).choqueTermico();
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (level instanceof ServerLevel s && state.getValue(LISTA) && level.hasNeighborSignal(pos))
            soltar(s, pos, state);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(LISTA))
            return;
        level.setBlockAndUpdate(pos, state.setValue(LISTA, true));
        level.playSound(null, pos, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.BLOCKS, 1.5f, 1.4f);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(LISTA) && random.nextInt(8) == 0) {
            Vec3 c = pos.getCenter().subtract(Vec3.atLowerCornerOf(state.getValue(FACING).getNormal()).scale(0.2));
            level.addParticle(ParticleTypes.SNOWFLAKE, c.x + random.nextGaussian() * 0.2, c.y - 0.2, c.z + random.nextGaussian() * 0.2, 0, -0.02, 0);
        }
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation r) {
        return state.setValue(FACING, r.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror m) {
        return state.rotate(m.getRotation(state.getValue(FACING)));
    }
}

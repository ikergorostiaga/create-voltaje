package com.voltaje.cromo.ciudad.bloque;

import java.util.HashMap;
import java.util.Map;

import com.mojang.serialization.MapCodec;
import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.ciudad.Busqueda;
import com.voltaje.cromo.ciudad.CiudadItems;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** El cajero: cambia esmeraldas por créditos y al revés. Con la Cubierta de hackeo suelta lo que lleva, y viene la policía. */
public class CajeroBlock extends HorizontalDirectionalBlock {

    /** Lo que dan por una esmeralda, y lo que piden por ella. */
    public static final int CAMBIO = 8, VUELTA = 10;
    private static final long VACIO = 24_000;
    public static final MapCodec<CajeroBlock> CODEC = simpleCodec(CajeroBlock::new);
    private static final VoxelShape FORMA = Block.box(1, 0, 1, 15, 30, 15);
    /** Los que ya han vaciado, y cuándo. Se olvida al cerrar el mundo. */
    private static final Map<GlobalPos, Long> VACIOS = new HashMap<>();

    public CajeroBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite());
    }

    @Override
    protected boolean canSurvive(BlockState st, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.above()).canBeReplaced();
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter level, BlockPos pos, CollisionContext c) {
        return FORMA;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack s, BlockState st, Level level, BlockPos pos, Player p, InteractionHand mano, BlockHitResult hit) {
        boolean compra = s.is(Items.EMERALD), vende = s.is(CiudadItems.CREDITO.get());
        if (!compra && !vende)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        int cada = compra ? 1 : VUELTA, n = Math.min(s.getCount() / cada, p.isShiftKeyDown() ? 64 : 1);
        if (n == 0) {
            p.displayClientMessage(Component.literal("Hacen falta " + VUELTA + " créditos por esmeralda").withStyle(ChatFormatting.GOLD), true);
            return ItemInteractionResult.CONSUME;
        }
        s.shrink(n * cada);
        CiudadItems.dar(p, compra ? CiudadItems.CREDITO.get() : Items.EMERALD, compra ? n * CAMBIO : n);
        level.playSound(null, pos, CromoRegistro.SON_CAJERO.get(), SoundSource.BLOCKS, 0.8f, 1);
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState st, Level level, BlockPos pos, Player p, BlockHitResult hit) {
        if (!level.isClientSide)
            p.displayClientMessage(Component.literal("Una esmeralda, " + CAMBIO + " créditos. " + VUELTA + " créditos, una esmeralda. Agachado, todo el montón").withStyle(ChatFormatting.AQUA), true);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Lo que pasa cuando el virus ha terminado de subir. */
    public static void hackear(ServerLevel level, BlockPos pos, LivingEntity quien) {
        GlobalPos aqui = GlobalPos.of(level.dimension(), pos.immutable());
        long ahora = level.getGameTime();
        Long antes = VACIOS.get(aqui);
        if (antes != null && ahora >= antes && ahora - antes < VACIO) {
            if (quien instanceof Player p)
                p.displayClientMessage(Component.literal("Este ya está vacío").withStyle(ChatFormatting.GRAY), true);
            return;
        }
        VACIOS.put(aqui, ahora);
        Direction d = level.getBlockState(pos).getValue(FACING);
        int n = 14 + level.random.nextInt(19);
        while (n > 0) {
            int k = Math.min(n, 1 + level.random.nextInt(4));
            n -= k;
            ItemEntity e = new ItemEntity(level, pos.getX() + 0.5 + d.getStepX() * 0.7, pos.getY() + 1, pos.getZ() + 0.5 + d.getStepZ() * 0.7, CiudadItems.CREDITO.asStack(k));
            e.setDeltaMovement(d.getStepX() * (0.1 + level.random.nextDouble() * 0.15) + level.random.nextGaussian() * 0.05, 0.15 + level.random.nextDouble() * 0.1, d.getStepZ() * (0.1 + level.random.nextDouble() * 0.15) + level.random.nextGaussian() * 0.05);
            level.addFreshEntity(e);
        }
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5 + d.getStepX() * 0.6, pos.getY() + 1.2, pos.getZ() + 0.5 + d.getStepZ() * 0.6, 40, 0.3, 0.4, 0.3, 0.2);
        level.playSound(null, pos, CromoRegistro.SON_ALARMA.get(), SoundSource.BLOCKS, 2, 1);
        if (quien instanceof ServerPlayer p) {
            Busqueda.delito(p, 1, "Robar un cajero");
            com.voltaje.cromo.LogrosCromo.dar(p, "cajero");
        }
    }
}

package com.voltaje.espacio.europa;

import com.voltaje.espacio.EspacioItems;
import com.voltaje.espacio.EspacioRegistro;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** La baliza de sónar: con un cristal abisal manda cinco pitidos por el mar de Europa. Lo que contesta es el leviatán. */
public class BalizaSonarBlock extends Block {

    /** 0, en silencio; de 1 a 5, los pitidos que lleva. */
    public static final IntegerProperty PITIDOS = IntegerProperty.create("pitidos", 0, 5);
    private static final VoxelShape FORMA = net.minecraft.world.phys.shapes.Shapes.or(box(1, 0, 1, 15, 4, 15), box(4, 4, 4, 12, 16, 12));

    public BalizaSonarBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(PITIDOS, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(PITIDOS);
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return FORMA;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack s, BlockState st, Level level, BlockPos pos, Player p, InteractionHand mano, BlockHitResult hit) {
        if (!s.is(EspacioItems.CRISTAL_ABISAL.get()))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!(level instanceof ServerLevel server))
            return ItemInteractionResult.SUCCESS;
        String pega = llamar(server, pos, st);
        if (pega == null && !p.isCreative())
            s.shrink(1);
        p.displayClientMessage(pega == null ? Component.literal("Algo muy grande te ha oído…").withStyle(ChatFormatting.AQUA) : Component.literal(pega).withStyle(ChatFormatting.GOLD), true);
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState st, Level level, BlockPos pos, Player p, BlockHitResult hit) {
        if (!level.isClientSide)
            p.displayClientMessage(Component.literal("Úsala con un cristal abisal para llamar al leviatán").withStyle(ChatFormatting.GRAY), true);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Empieza a pitar. Devuelve lo que se lo impide, o null. */
    public static String llamar(ServerLevel server, BlockPos pos, BlockState st) {
        if (!Europa.es(server))
            return "Aquí no hay nadie que conteste: solo sirve en Europa";
        if (pos.getY() > Europa.HIELO)
            return "Tiene que estar por debajo del hielo, en el agua o en una base";
        if (st.getValue(PITIDOS) > 0)
            return "Ya está llamando";
        if (!server.getEntitiesOfClass(LeviatanEntity.class, new AABB(pos).inflate(160)).isEmpty())
            return "El leviatán ya está aquí";
        server.setBlock(pos, st.setValue(PITIDOS, 1), 3);
        server.scheduleTick(pos, st.getBlock(), 1);
        return null;
    }

    @Override
    protected void tick(BlockState st, ServerLevel server, BlockPos pos, RandomSource r) {
        int n = st.getValue(PITIDOS);
        if (n == 0)
            return;
        server.playSound(null, pos, EspacioRegistro.SON_SONAR.get(), SoundSource.BLOCKS, 4, 0.7f + n * 0.06f);
        for (int i = 0; i < 48; i++) {
            double a = i * Math.PI / 24;
            server.sendParticles(server.getFluidState(pos.above()).is(FluidTags.WATER) ? ParticleTypes.BUBBLE : ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 0, Math.cos(a), 0.05, Math.sin(a), 0.7);
        }
        if (n < 5) {
            server.setBlock(pos, st.setValue(PITIDOS, n + 1), 3);
            server.scheduleTick(pos, this, 38);
            return;
        }
        server.setBlock(pos, st.setValue(PITIDOS, 0), 3);
        LeviatanEntity l = LeviatanEntity.llamar(server, pos);
        for (ServerPlayer p : server.players())
            if (p.distanceToSqr(pos.getCenter()) < 100 * 100)
                p.displayClientMessage(Component.literal(l == null ? "Nadie contesta: hace falta mar abierto alrededor" : "¡El leviatán ha contestado!").withStyle(l == null ? ChatFormatting.GOLD : ChatFormatting.RED), true);
    }

    @Override
    public void animateTick(BlockState st, Level level, BlockPos pos, RandomSource r) {
        if (r.nextInt(6) == 0)
            level.addParticle(ParticleTypes.GLOW, pos.getX() + 0.2 + r.nextDouble() * 0.6, pos.getY() + 1, pos.getZ() + 0.2 + r.nextDouble() * 0.6, 0, 0.03, 0);
    }
}

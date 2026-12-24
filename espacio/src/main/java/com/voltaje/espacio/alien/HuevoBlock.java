package com.voltaje.espacio.alien;

import com.voltaje.espacio.EspacioRegistro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Huevo de selenita: brilla un poco. Si lo pisan, lo rompen sin toque de seda o pasa alguien corriendo cerca, sale una larva. */
public class HuevoBlock extends Block {

    private static final VoxelShape FORMA = Block.box(3, 0, 3, 13, 14, 13);

    public HuevoBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FORMA;
    }

    /** Se abre: quita el bloque y salen una o dos larvas. */
    public static void abrir(ServerLevel server, BlockPos pos, LivingEntity contra) {
        server.setBlock(pos, server.getFluidState(pos).createLegacyBlock(), Block.UPDATE_ALL);
        server.playSound(null, pos, SoundEvents.SNIFFER_EGG_HATCH, SoundSource.HOSTILE, 1, 0.7f);
        server.sendParticles(ParticleTypes.ITEM_SLIME, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 20, 0.3, 0.3, 0.3, 0.05);
        if (server.getDifficulty() == Difficulty.PEACEFUL)
            return;
        for (int i = server.random.nextInt(3) == 0 ? 2 : 1; i > 0; i--) {
            LarvaEntity l = EspacioRegistro.LARVA.get().create(server);
            if (l == null)
                return;
            l.moveTo(pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5, server.random.nextFloat() * 360, 0);
            l.setPersistenceRequired();
            if (contra != null && contra.isAlive() && !(contra instanceof Player p && p.isCreative()))
                l.setTarget(contra);
            server.addFreshEntity(l);
        }
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity e) {
        if (level instanceof ServerLevel server && e instanceof Player p && !p.isSteppingCarefully())
            abrir(server, pos, p);
        super.stepOn(level, pos, state, e);
    }

    @Override
    public void playerDestroy(Level level, Player p, BlockPos pos, BlockState state, BlockEntity be, ItemStack con) {
        super.playerDestroy(level, p, pos, state, be, con);
        if (level instanceof ServerLevel server && !net.minecraft.world.item.enchantment.EnchantmentHelper.hasTag(con, net.minecraft.tags.EnchantmentTags.PREVENTS_BEE_SPAWNS_WHEN_MINING))
            abrir(server, pos, p);
    }

    /** De vez en cuando nota que hay alguien cerca que no va agachado. */
    @Override
    protected void randomTick(BlockState state, ServerLevel server, BlockPos pos, RandomSource r) {
        Player p = server.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 7, e -> e instanceof Player q && !q.isCreative() && !q.isSpectator() && !q.isSteppingCarefully());
        if (p != null)
            abrir(server, pos, p);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource r) {
        if (r.nextInt(5) == 0)
            level.addParticle(ParticleTypes.GLOW, pos.getX() + 0.3 + r.nextDouble() * 0.4, pos.getY() + 0.9, pos.getZ() + 0.3 + r.nextDouble() * 0.4, 0, 0.02, 0);
    }
}

package com.voltaje.defensa.barrera;

import com.voltaje.VoltajeItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Muro blindado: las explosiones y los golpes del Coloso no lo rompen de golpe, sino que lo agrietan. Aguanta tres y cae
 * a la cuarta. Se repara con un lingote de hierro o acero en la mano.
 */
public class MuroBlindadoBlock extends Block {

    public static final IntegerProperty GRIETAS = IntegerProperty.create("grietas", 0, 3);

    public MuroBlindadoBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(GRIETAS, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(GRIETAS);
    }

    /** Una grieta más; si ya no aguanta, se rompe. */
    public static void agrietar(ServerLevel level, BlockPos pos) {
        BlockState st = level.getBlockState(pos);
        if (!(st.getBlock() instanceof MuroBlindadoBlock))
            return;
        int g = st.getValue(GRIETAS);
        if (g >= 3) {
            level.destroyBlock(pos, false);
            return;
        }
        level.setBlock(pos, st.setValue(GRIETAS, g + 1), Block.UPDATE_ALL);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                20, 0.4, 0.4, 0.4, 0.05);
        level.playSound(null, pos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.5f, 0.6f + level.random.nextFloat() * 0.2f);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(GRIETAS) > 0 && (stack.is(Items.IRON_INGOT) || stack.is(VoltajeItems.LINGOTE_ACERO.get()))) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(GRIETAS, 0), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 0.8f, 1.1f);
                if (!player.isCreative())
                    stack.shrink(1);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }
}

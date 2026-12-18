package com.voltaje.amatista;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Cultivador de amatista: hace crecer mucho más rápido los brotes de los bloques de amatista con brote que tenga
 * cerca (como si les tocaran muchos más ticks aleatorios) y recoge los racimos ya crecidos (4 fragmentos cada uno, como
 * con un pico). Los brotes pequeños los deja crecer. Huecos: 0-8 los fragmentos.
 */
public class CultivadorAmatistaBlockEntity extends MaquinaGranja {

    private final List<BlockPos> brotes = new ArrayList<>();
    private int buscarTimer = 0, timer = 0;
    private int nBrotes = 0;

    public CultivadorAmatistaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 50_000, 0, 9);
    }

    @Override
    protected int radioBase() {
        return VoltajeConfig.get(VoltajeConfig.AMATISTA_RADIO);
    }

    private void buscar(ServerLevel level) {
        brotes.clear();
        int r = radio();
        for (BlockPos p : BlockPos.betweenClosed(worldPosition.offset(-r, -r, -r), worldPosition.offset(r, r, r)))
            if (level.getBlockState(p).is(Blocks.BUDDING_AMETHYST))
                brotes.add(p.immutable());
        nBrotes = brotes.size();
    }

    @Override
    protected void trabajar(ServerLevel level) {
        if (--buscarTimer <= 0) {
            buscar(level);
            buscarTimer = 200;
        }
        trabajando = false;
        if (brotes.isEmpty() || ++timer < VoltajeConfig.get(VoltajeConfig.AMATISTA_TICKS))
            return;
        timer = 0;
        int fe = VoltajeConfig.get(VoltajeConfig.AMATISTA_FE);
        for (BlockPos p : brotes) {
            BlockState st = level.getBlockState(p);
            if (!st.is(Blocks.BUDDING_AMETHYST))
                continue;
            // Primero recoge los racimos ya crecidos de alrededor
            for (Direction d : Direction.values()) {
                BlockPos q = p.relative(d);
                BlockState c = level.getBlockState(q);
                if (!c.is(Blocks.AMETHYST_CLUSTER) || !hayHueco())
                    continue;
                guardar(Block.getDrops(c, level, q, null, null, new ItemStack(Items.IRON_PICKAXE)));
                level.setBlock(q, c.getFluidState().createLegacyBlock(), Block.UPDATE_ALL);
                level.playSound(null, q, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.BLOCKS, 0.6f, 1f);
                level.sendParticles(ParticleTypes.END_ROD, q.getX() + 0.5, q.getY() + 0.5, q.getZ() + 0.5, 3, 0.2, 0.2, 0.2, 0.02);
            }
            if (!hayHueco() || !gastar(fe))
                continue;
            trabajando = true;
            st.randomTick(level, p, level.random);
            if (level.random.nextInt(4) == 0)
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX() + 0.5, p.getY() + 1.0, p.getZ() + 0.5, 2, 0.3, 0.1, 0.3, 0.02);
        }
        setChanged();
    }

    @Override
    protected String nombre() {
        return "Cultivador de amatista";
    }

    @Override
    protected void info(List<Component> tooltip) {
        if (nBrotes == 0)
            tooltip.add(Component.literal("    No hay amatista con brote cerca (radio " + radio() + ")").withStyle(ChatFormatting.RED));
        else
            tooltip.add(Component.literal("    Amatista con brote: " + nBrotes).withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (clientPacket)
            tag.putInt("Brotes", nBrotes);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (clientPacket)
            nBrotes = tag.getInt("Brotes");
    }
}

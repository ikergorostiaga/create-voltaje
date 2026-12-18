package com.voltaje.apicultor;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Apicultor eléctrico: vacía las colmenas y nidos de abejas llenos que tenga cerca sin que se enfaden las abejas.
 * Con frascos vacíos en su hueco saca frascos de miel; sin frascos, panales (como con unas tijeras).
 * Huecos: 0 frascos vacíos, 1-9 lo que saca.
 */
public class ApicultorBlockEntity extends MaquinaGranja {

    private final List<BlockPos> colmenas = new ArrayList<>();
    private int buscarTimer = 0, trabajoTimer = 0, quieto = 0;
    /** Para las gafas. */
    private int nColmenas = 0, nLlenas = 0;

    public ApicultorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 50_000, 1, 9);
    }

    @Override
    protected boolean valeParaHueco(int slot, ItemStack stack) {
        return stack.is(Items.GLASS_BOTTLE);
    }

    @Override
    protected int radioBase() {
        return VoltajeConfig.get(VoltajeConfig.APICULTOR_RADIO);
    }

    private void buscar(ServerLevel level) {
        colmenas.clear();
        int r = radio();
        for (BlockPos p : BlockPos.betweenClosed(worldPosition.offset(-r, -3, -r), worldPosition.offset(r, 4, r)))
            if (level.getBlockState(p).hasProperty(BeehiveBlock.HONEY_LEVEL))
                colmenas.add(p.immutable());
        nColmenas = colmenas.size();
    }

    @Override
    protected void trabajar(ServerLevel level) {
        if (--buscarTimer <= 0) {
            buscar(level);
            buscarTimer = 100;
        }
        if (quieto > 0)
            quieto--;
        trabajando = quieto > 0;
        if (++trabajoTimer < 20)
            return;
        trabajoTimer = 0;
        int llenas = 0;
        BlockPos llena = null;
        for (BlockPos p : colmenas) {
            BlockState st = level.getBlockState(p);
            if (st.hasProperty(BeehiveBlock.HONEY_LEVEL) && st.getValue(BeehiveBlock.HONEY_LEVEL) >= BeehiveBlock.MAX_HONEY_LEVELS) {
                llenas++;
                if (llena == null)
                    llena = p;
            }
        }
        nLlenas = llenas;
        if (llena == null || !hayHueco() || !gastar(VoltajeConfig.get(VoltajeConfig.APICULTOR_FE)))
            return;
        BlockState st = level.getBlockState(llena);
        if (gastarEntrada(s -> s.is(Items.GLASS_BOTTLE))) {
            guardar(new ItemStack(Items.HONEY_BOTTLE));
            level.playSound(null, llena, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8f, 1f);
        } else {
            guardar(new ItemStack(Items.HONEYCOMB, 3));
            level.playSound(null, llena, SoundEvents.BEEHIVE_SHEAR, SoundSource.BLOCKS, 0.8f, 1f);
        }
        // Sin enfadar a las abejas: solo se vacía la miel
        level.setBlock(llena, st.setValue(BeehiveBlock.HONEY_LEVEL, 0), Block.UPDATE_ALL);
        level.sendParticles(ParticleTypes.DRIPPING_HONEY, llena.getX() + 0.5, llena.getY() + 0.6, llena.getZ() + 0.5, 6, 0.3, 0.2, 0.3, 0);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, worldPosition.getX() + 0.5, worldPosition.getY() + 1.1,
                worldPosition.getZ() + 0.5, 4, 0.2, 0.1, 0.2, 0.05);
        nLlenas = llenas - 1;
        quieto = 40;
        trabajando = true;
        setChanged();
    }

    @Override
    protected String nombre() {
        return "Apicultor eléctrico";
    }

    @Override
    protected void info(List<Component> tooltip) {
        if (nColmenas == 0)
            tooltip.add(Component.literal("    No hay colmenas cerca (radio " + radio() + ")").withStyle(ChatFormatting.RED));
        else
            tooltip.add(Component.literal("    Colmenas: " + nColmenas + " (llenas: " + nLlenas + ")").withStyle(ChatFormatting.GOLD));
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return tipo != com.voltaje.item.MejoraItem.Tipo.VELOCIDAD;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (clientPacket) {
            tag.putInt("Colmenas", nColmenas);
            tag.putInt("Llenas", nLlenas);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (clientPacket) {
            nColmenas = tag.getInt("Colmenas");
            nLlenas = tag.getInt("Llenas");
        }
    }
}

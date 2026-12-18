package com.voltaje.xp;

import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Banco de experiencia: guarda tus niveles para no perderlos al morir y para gastarlos cuando quieras. Los botones de
 * su pantalla guardan o sacan un nivel o todo. Con frascos vacíos hace frascos de experiencia. El matadero y la
 * aspiradora que tenga pegados le meten la experiencia que recogen. Al romperlo se queda la experiencia dentro.
 */
public class BancoXpBlockEntity extends MaquinaGranja {

    public static final long MAXIMO = 2_000_000_000L;
    private long puntos = 0;
    private int timer = 0;

    public BancoXpBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 0, 1, 1);
    }

    public long puntos() {
        return puntos;
    }

    /** Mete experiencia (devuelve la que no cabe). */
    public int meterXp(int n) {
        long cabe = Math.max(0, MAXIMO - puntos);
        int metido = (int) Math.min(cabe, n);
        if (metido > 0) {
            puntos += metido;
            setChanged();
        }
        return n - metido;
    }

    @Override
    protected boolean valeParaEntrada(ItemStack stack) {
        return stack.is(Items.GLASS_BOTTLE);
    }

    @Override
    protected void trabajar(ServerLevel level) {
        trabajando = puntos > 0;
        if (++timer < 10)
            return;
        timer = 0;
        int coste = VoltajeConfig.get(VoltajeConfig.BOTELLA_XP);
        ItemStack sale = items.getStackInSlot(1);
        if (!items.getStackInSlot(0).isEmpty() && puntos >= coste && (sale.isEmpty() || sale.getCount() < sale.getMaxStackSize())) {
            items.extractItem(0, 1, false);
            items.insertItem(1, new ItemStack(Items.EXPERIENCE_BOTTLE), false);
            puntos -= coste;
            setChanged();
            level.playSound(null, worldPosition, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.4f, 1.2f);
        }
    }

    /** Botones: 0 guardar un nivel, 1 guardar todo, 2 sacar un nivel, 3 sacar todo. */
    @Override
    public void botonGui(Player player, int id) {
        if (!(player instanceof ServerPlayer sp))
            return;
        long tiene = Experiencia.puntos(sp);
        switch (id) {
            case 0, 1 -> {
                if (tiene <= 0)
                    return;
                long objetivo = id == 1 ? 0
                        : sp.experienceProgress > 0 ? Experiencia.puntosNivel(sp.experienceLevel)
                        : Experiencia.puntosNivel(Math.max(0, sp.experienceLevel - 1));
                long n = Math.min(tiene - objetivo, MAXIMO - puntos);
                if (n <= 0)
                    return;
                Experiencia.poner(sp, tiene - n);
                puntos += n;
                sonido(0.8f);
            }
            case 2, 3 -> {
                if (puntos <= 0)
                    return;
                long n = id == 3 ? puntos : Math.max(1, Experiencia.puntosNivel(sp.experienceLevel + 1) - tiene);
                n = Math.min(n, puntos);
                n = Math.min(n, Integer.MAX_VALUE - 1);
                Experiencia.poner(sp, tiene + n);
                puntos -= n;
                sonido(1.2f);
            }
            default -> {
            }
        }
        setChanged();
        sendData();
    }

    private void sonido(float tono) {
        if (level != null)
            level.playSound(null, worldPosition, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.6f, tono);
    }

    // En la pantalla: los puntos guardados en dos mitades (cada número solo lleva 16 bits)
    @Override
    public int getExtraGui(int i) {
        int p = (int) Math.min(Integer.MAX_VALUE, puntos);
        return i == 0 ? p & 0xFFFF : p >>> 16;
    }

    @Override
    protected String nombre() {
        return "Banco de experiencia";
    }

    @Override
    protected void info(List<Component> tooltip) {
        tooltip.add(Component.literal("    Guardada: " + puntos + " puntos (nivel " + Experiencia.nivelCon(puntos) + ")")
                .withStyle(ChatFormatting.GREEN));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    " + nombre()).withStyle(ChatFormatting.WHITE));
        info(tooltip);
        return true;
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return false;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putLong("Puntos", puntos);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        puntos = tag.getLong("Puntos");
    }

    /** Al romperlo, la experiencia se va con el objeto (ver la loot table). */
    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (puntos <= 0)
            return;
        CompoundTag tag = new CompoundTag();
        tag.putLong("Puntos", puntos);
        BlockEntity.addEntityType(tag, getType());
        components.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(tag));
    }
}

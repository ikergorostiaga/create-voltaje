package com.voltaje.genbloques;

import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Generador de bloques: mezcla agua y lava por dentro (como un generador de roca, pero sin gastarlas) y saca bloques
 * de piedra sin parar. En su pantalla se elige cuál con las flechas.
 */
public class GeneradorBloquesBlockEntity extends MaquinaGranja {

    /** Lo que sabe hacer: el bloque, los ticks que tarda cada uno y la energía por tick. */
    public record Bloque(String id, int ticks, int fe) {
        public ItemStack resultado() {
            Item it = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
            return it == Items.AIR ? ItemStack.EMPTY : new ItemStack(it);
        }
    }

    public static final List<Bloque> BLOQUES = List.of(
            new Bloque("minecraft:cobblestone", 8, 15),
            new Bloque("minecraft:stone", 12, 25),
            new Bloque("minecraft:cobbled_deepslate", 12, 25),
            new Bloque("minecraft:andesite", 12, 25),
            new Bloque("minecraft:granite", 12, 25),
            new Bloque("minecraft:diorite", 12, 25),
            new Bloque("minecraft:tuff", 14, 30),
            new Bloque("minecraft:calcite", 16, 30),
            new Bloque("minecraft:basalt", 14, 30),
            new Bloque("minecraft:blackstone", 14, 30),
            new Bloque("minecraft:netherrack", 8, 15),
            new Bloque("create:limestone", 14, 30),
            new Bloque("create:scoria", 14, 30),
            new Bloque("minecraft:obsidian", 160, 80));

    private int elegido = 0, progreso = 0;

    public GeneradorBloquesBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 100_000, 0, 9);
    }

    public static Bloque bloque(int i) {
        return BLOQUES.get(Math.floorMod(i, BLOQUES.size()));
    }

    private int ticks(Bloque b) {
        return Math.max(1, b.ticks() * 100 / Math.max(1, VoltajeConfig.get(VoltajeConfig.GENBLOQUES_VELOCIDAD)));
    }

    @Override
    protected void trabajar(ServerLevel level) {
        Bloque b = bloque(elegido);
        ItemStack sale = b.resultado();
        trabajando = false;
        if (sale.isEmpty() || (!hayHueco() && !cabe(sale)))
            return;
        if (!gastar(b.fe()))
            return;
        trabajando = true;
        if (++progreso < ticks(b))
            return;
        progreso = 0;
        guardar(sale);
        if (level.random.nextInt(6) == 0) {
            level.playSound(null, worldPosition, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.15f, 1.6f);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, worldPosition.getX() + 0.5, worldPosition.getY() + 1.05,
                    worldPosition.getZ() + 0.5, 2, 0.15, 0.02, 0.15, 0.01);
        }
    }

    private boolean cabe(ItemStack s) {
        for (int i = entradas; i < entradas + salidas; i++) {
            ItemStack h = items.getStackInSlot(i);
            if (ItemStack.isSameItemSameComponents(h, s) && h.getCount() < h.getMaxStackSize())
                return true;
        }
        return false;
    }

    @Override
    public void botonGui(Player player, int id) {
        if (id == 0)
            elegido = Math.floorMod(elegido - 1, BLOQUES.size());
        else if (id == 1)
            elegido = Math.floorMod(elegido + 1, BLOQUES.size());
        // Si un bloque no existe (por ejemplo, sin Create), se salta
        for (int i = 0; i < BLOQUES.size() && bloque(elegido).resultado().isEmpty(); i++)
            elegido = Math.floorMod(elegido + (id == 0 ? -1 : 1), BLOQUES.size());
        progreso = 0;
        setChanged();
        sendData();
    }

    @Override
    public int getExtraGui(int i) {
        return i == 0 ? elegido : 0;
    }

    @Override
    public int getProgresoGui() {
        return (int) ((long) progreso * 1000 / ticks(bloque(elegido)));
    }

    @Override
    public int getProgresoMaxGui() {
        return 1000;
    }

    @Override
    protected String nombre() {
        return "Generador de bloques";
    }

    @Override
    protected void info(List<Component> tooltip) {
        ItemStack s = bloque(elegido).resultado();
        if (!s.isEmpty())
            tooltip.add(Component.literal("    Hace: ").append(s.getHoverName()).withStyle(ChatFormatting.AQUA));
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return tipo != com.voltaje.item.MejoraItem.Tipo.AREA;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Elegido", elegido);
        tag.putInt("Progreso", progreso);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        elegido = tag.getInt("Elegido");
        progreso = tag.getInt("Progreso");
    }
}

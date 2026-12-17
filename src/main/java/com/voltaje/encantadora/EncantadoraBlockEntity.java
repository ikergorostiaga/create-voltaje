package com.voltaje.encantadora;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Mesa de encantar eléctrica: encanta el objeto de su hueco con el encantamiento que elijas en su pantalla, pagando
 * con energía y lapislázuli (uno por nivel) en vez de con niveles de experiencia. Con un libro hace un libro encantado.
 */
public class EncantadoraBlockEntity extends MaquinaGranja {

    private int seleccion = 0, nivel = 1;

    public EncantadoraBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 1_000_000, 2, 0);
    }

    @Override
    protected boolean valeParaHueco(int slot, ItemStack stack) {
        return slot == 0 ? stack.is(Items.BOOK) || stack.isEnchantable() || stack.isEnchanted() : stack.is(Items.LAPIS_LAZULI);
    }

    @Override
    protected int limiteHueco(int slot) {
        return slot == 0 ? 1 : 64;
    }

    @Override
    protected void alCambiarHueco(int slot) {
        if (slot == 0) {
            seleccion = 0;
            nivel = 1;
        }
    }

    /** Los encantamientos que se le pueden poner a ese objeto (el mismo orden en el servidor y en la pantalla). */
    public static List<Holder<Enchantment>> opciones(ItemStack stack, RegistryAccess ra) {
        List<Holder<Enchantment>> l = new ArrayList<>();
        if (stack.isEmpty())
            return l;
        Registry<Enchantment> reg = ra.registryOrThrow(Registries.ENCHANTMENT);
        boolean libro = stack.is(Items.BOOK);
        ItemEnchantments actuales = EnchantmentHelper.getEnchantmentsForCrafting(stack);
        for (Holder<Enchantment> h : reg.getTagOrEmpty(EnchantmentTags.IN_ENCHANTING_TABLE)) {
            if (!libro && !stack.supportsEnchantment(h))
                continue;
            if (actuales.getLevel(h) >= h.value().getMaxLevel())
                continue;
            List<Holder<Enchantment>> otros = new ArrayList<>(actuales.keySet());
            otros.remove(h);
            if (!EnchantmentHelper.isEnchantmentCompatible(otros, h))
                continue;
            l.add(h);
        }
        l.sort(Comparator.comparing(h -> h.unwrapKey().map(k -> k.location().toString()).orElse("")));
        return l;
    }

    public static int coste(int nivel) {
        return nivel * VoltajeConfig.get(VoltajeConfig.ENCANTADORA_FE_POR_NIVEL);
    }

    @Override
    protected void trabajar(ServerLevel level) {
        trabajando = false;
    }

    @Override
    public int getExtraGui(int i) {
        return i == 0 ? seleccion : nivel;
    }

    @Override
    public void botonGui(Player player, int id) {
        if (level == null)
            return;
        ItemStack stack = items.getStackInSlot(0);
        List<Holder<Enchantment>> ops = opciones(stack, level.registryAccess());
        if (ops.isEmpty())
            return;
        seleccion = Math.floorMod(seleccion, ops.size());
        Holder<Enchantment> h = ops.get(seleccion);
        int max = h.value().getMaxLevel();
        switch (id) {
            case 0 -> { seleccion = Math.floorMod(seleccion - 1, ops.size()); nivel = Math.min(nivel, ops.get(seleccion).value().getMaxLevel()); }
            case 1 -> { seleccion = Math.floorMod(seleccion + 1, ops.size()); nivel = Math.min(nivel, ops.get(seleccion).value().getMaxLevel()); }
            case 2 -> nivel = Math.max(1, nivel - 1);
            case 3 -> nivel = Math.min(max, nivel + 1);
            case 4 -> encantar(player, stack, h);
            default -> {
            }
        }
        setChanged();
    }

    private void encantar(Player player, ItemStack stack, Holder<Enchantment> h) {
        int n = Math.max(1, Math.min(nivel, h.value().getMaxLevel()));
        int fe = coste(n);
        ItemStack lapis = items.getStackInSlot(1);
        if (lapis.getCount() < n && !player.isCreative()) {
            player.displayClientMessage(Component.literal("Faltan lapislázuli: necesita " + n).withStyle(ChatFormatting.RED), true);
            return;
        }
        if (energy.getEnergyStored() < fe && !player.isCreative()) {
            player.displayClientMessage(Component.literal("Falta energía: necesita " + fe + " FE").withStyle(ChatFormatting.RED), true);
            return;
        }
        ItemStack resultado;
        if (stack.is(Items.BOOK)) {
            resultado = new ItemStack(Items.ENCHANTED_BOOK);
            ItemEnchantments.Mutable m = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
            m.set(h, n);
            EnchantmentHelper.setEnchantments(resultado, m.toImmutable());
        } else {
            resultado = stack.copy();
            ItemEnchantments.Mutable m = new ItemEnchantments.Mutable(EnchantmentHelper.getEnchantmentsForCrafting(resultado));
            m.set(h, Math.max(n, m.getLevel(h)));
            EnchantmentHelper.setEnchantments(resultado, m.toImmutable());
        }
        if (!player.isCreative()) {
            energy.consume(fe);
            lapis.shrink(n);
            items.setStackInSlot(1, lapis);
        }
        items.setStackInSlot(0, resultado);
        seleccion = 0;
        nivel = 1;
        setChanged();
        sendData();
        if (level instanceof ServerLevel sl) {
            sl.playSound(null, worldPosition, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1f, 1f);
            sl.sendParticles(ParticleTypes.ENCHANT, worldPosition.getX() + 0.5, worldPosition.getY() + 1.2, worldPosition.getZ() + 0.5,
                    40, 0.4, 0.4, 0.4, 0.5);
        }
    }

    @Override
    protected String nombre() {
        return "Mesa de encantar eléctrica";
    }

    @Override
    protected void info(List<Component> tooltip) {
        tooltip.add(Component.literal("    " + VoltajeConfig.get(VoltajeConfig.ENCANTADORA_FE_POR_NIVEL) + " FE y 1 lapislázuli por nivel")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return false;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Seleccion", seleccion);
        tag.putInt("Nivel", nivel);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        seleccion = tag.getInt("Seleccion");
        nivel = Math.max(1, tag.getInt("Nivel"));
    }
}

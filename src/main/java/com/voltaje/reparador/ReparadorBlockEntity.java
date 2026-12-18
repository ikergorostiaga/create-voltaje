package com.voltaje.reparador;

import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Reparador eléctrico: arregla herramientas, armas y armaduras con energía, sin gastar experiencia ni materiales.
 * Cuando está como nuevo pasa al hueco de salida (los tubos y tolvas pueden meter y sacar).
 */
public class ReparadorBlockEntity extends MaquinaGranja {

    public ReparadorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 200_000, 1, 1);
    }

    @Override
    protected boolean valeParaEntrada(ItemStack stack) {
        return stack.isDamageableItem();
    }

    @Override
    protected int limiteHueco(int slot) {
        return 1;
    }

    @Override
    protected void trabajar(ServerLevel level) {
        ItemStack s = items.getStackInSlot(0);
        trabajando = false;
        if (s.isEmpty())
            return;
        if (!s.isDamaged()) {
            // Ya está bien: a la salida
            if (items.getStackInSlot(1).isEmpty()) {
                items.setStackInSlot(1, s.copy());
                items.setStackInSlot(0, ItemStack.EMPTY);
                level.playSound(null, worldPosition, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.3f, 1.6f);
            }
            return;
        }
        int puntos = Math.min(s.getDamageValue(), VoltajeConfig.get(VoltajeConfig.REPARADOR_PUNTOS));
        if (!gastar(VoltajeConfig.get(VoltajeConfig.REPARADOR_FE) * puntos))
            return;
        trabajando = true;
        s.setDamageValue(s.getDamageValue() - puntos);
        setChanged();
        if (level.getGameTime() % 8 == 0)
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, worldPosition.getX() + 0.5, worldPosition.getY() + 1.05,
                    worldPosition.getZ() + 0.5, 3, 0.2, 0.05, 0.2, 0.05);
        if (level.getGameTime() % 30 == 0)
            level.playSound(null, worldPosition, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.15f, 1.5f);
    }

    @Override
    public int getProgresoGui() {
        ItemStack s = items.getStackInSlot(0);
        if (s.isEmpty() || s.getMaxDamage() <= 0)
            return 0;
        return (int) ((long) (s.getMaxDamage() - s.getDamageValue()) * 1000 / s.getMaxDamage());
    }

    @Override
    public int getProgresoMaxGui() {
        return 1000;
    }

    @Override
    protected String nombre() {
        return "Reparador eléctrico";
    }

    /** Lo que se está reparando, para las gafas (en el juego del jugador no se ven los huecos). */
    private ItemStack objCliente = ItemStack.EMPTY;

    @Override
    protected void write(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (clientPacket)
            tag.put("Obj", items.getStackInSlot(0).saveOptional(registries));
    }

    @Override
    protected void read(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (clientPacket)
            objCliente = ItemStack.parseOptional(registries, tag.getCompound("Obj"));
    }

    @Override
    protected void info(List<Component> tooltip) {
        ItemStack s = objCliente;
        if (!s.isEmpty())
            tooltip.add(Component.literal("    Reparando: ").append(s.getHoverName())
                    .append(" (" + (s.getMaxDamage() - s.getDamageValue()) + " / " + s.getMaxDamage() + ")").withStyle(ChatFormatting.AQUA));
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return tipo != com.voltaje.item.MejoraItem.Tipo.AREA;
    }
}

package com.voltaje.granja;

import java.util.List;

import com.voltaje.VoltajeConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Criadora de animales: con la comida de sus huecos alimenta a parejas de animales adultos
 * de su área para que críen. Cuando hay demasiados animales, para.
 */
public class CriadoraBlockEntity extends MaquinaGranja {

    private int timer = 0;
    private int animales = 0;

    public CriadoraBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 20_000, 9, 0);
    }

    @Override
    protected String nombre() {
        return "Criadora de animales";
    }

    @Override
    protected void trabajar(ServerLevel level) {
        if (++timer < 40)
            return;
        timer = 0;
        int fe = VoltajeConfig.get(VoltajeConfig.CRIADORA_FE_POR_COMIDA) * 2;
        List<Animal> lista = level.getEntitiesOfClass(Animal.class, area(1, 2), Animal::isAlive);
        animales = lista.size();
        if (animales >= VoltajeConfig.get(VoltajeConfig.CRIADORA_MAX_ANIMALES) || !tieneEnergia(fe)) {
            trabajando = false;
            return;
        }
        trabajando = true;
        for (Animal a : lista) {
            if (!listo(a))
                continue;
            for (Animal b : lista) {
                if (b == a || b.getType() != a.getType() || !listo(b))
                    continue;
                if (contar(a) < 2)
                    break;
                gastarEntrada(a::isFood);
                gastarEntrada(a::isFood);
                a.setInLove(null);
                b.setInLove(null);
                gastar(fe);
                return;
            }
        }
    }

    private static boolean listo(Animal a) {
        return a.getAge() == 0 && a.canFallInLove();
    }

    /** Cuánta comida hay para ese animal. */
    private int contar(Animal a) {
        int n = 0;
        for (int i = 0; i < entradas; i++) {
            ItemStack s = items.getStackInSlot(i);
            if (!s.isEmpty() && a.isFood(s))
                n += s.getCount();
        }
        return n;
    }

    @Override
    protected void info(List<Component> tooltip) {
        tooltip.add(Component.literal("    Animales cerca: " + animales + " / " + VoltajeConfig.get(VoltajeConfig.CRIADORA_MAX_ANIMALES))
                .withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected void write(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Animales", animales);
    }

    @Override
    protected void read(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        animales = tag.getInt("Animales");
    }
}

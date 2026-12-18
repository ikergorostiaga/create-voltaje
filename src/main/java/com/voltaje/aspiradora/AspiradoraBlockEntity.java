package com.voltaje.aspiradora;

import java.util.List;

import com.simibubi.create.content.logistics.filter.FilterItemStack;
import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;
import com.voltaje.xp.BancoXpBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Aspiradora: recoge los objetos tirados por el suelo a su alrededor y los guarda (y los pasa a un cofre o tubo
 * pegado). En el hueco de filtro puedes poner un objeto (solo coge ese) o un filtro de Create. La experiencia que
 * encuentra la pasa a un banco de experiencia pegado, si lo hay.
 */
public class AspiradoraBlockEntity extends MaquinaGranja {

    private FilterItemStack filtroCache;
    private ItemStack filtroDe = ItemStack.EMPTY;
    private int quieta = 0;

    public AspiradoraBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 50_000, 1, 9);
    }

    /** El hueco del filtro solo lo cambia el jugador, no los tubos. */
    @Override
    protected boolean exteriorPuedeMeter(int slot) {
        return false;
    }

    @Override
    protected int limiteHueco(int slot) {
        return slot == 0 ? 1 : 64;
    }

    @Override
    protected int radioBase() {
        return VoltajeConfig.get(VoltajeConfig.ASPIRADORA_RADIO);
    }

    private boolean pasa(ServerLevel level, ItemStack stack) {
        ItemStack f = items.getStackInSlot(0);
        if (f.isEmpty())
            return true;
        if (f.getItem() instanceof com.simibubi.create.content.logistics.filter.FilterItem) {
            if (filtroCache == null || !ItemStack.matches(filtroDe, f)) {
                filtroCache = FilterItemStack.of(f);
                filtroDe = f.copy();
            }
            return filtroCache.test(level, stack);
        }
        return stack.is(f.getItem());
    }

    @Override
    protected void trabajar(ServerLevel level) {
        if (level.getGameTime() % 5 != 0)
            return;
        int r = radio();
        AABB zona = new AABB(worldPosition).inflate(r);
        int fe = VoltajeConfig.get(VoltajeConfig.ASPIRADORA_FE);
        boolean algo = false;
        for (ItemEntity it : level.getEntitiesOfClass(ItemEntity.class, zona, e -> e.isAlive() && !e.hasPickUpDelay())) {
            ItemStack s = it.getItem();
            if (!pasa(level, s) || !hayHueco() && !cabe(s))
                continue;
            if (!tieneEnergia(fe))
                break;
            ItemStack resto = meterEnSalidas(s);
            if (resto.getCount() == s.getCount())
                continue;
            gastar(fe);
            algo = true;
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, it.getX(), it.getY() + 0.2, it.getZ(), 6, 0.15, 0.15, 0.15, 0.02);
            if (resto.isEmpty())
                it.discard();
            else
                it.setItem(resto);
        }
        // La experiencia, a un banco pegado
        BancoXpBlockEntity banco = null;
        for (Direction d : Direction.values())
            if (level.getBlockEntity(worldPosition.relative(d)) instanceof BancoXpBlockEntity b) {
                banco = b;
                break;
            }
        if (banco != null)
            for (ExperienceOrb orb : level.getEntitiesOfClass(ExperienceOrb.class, zona, ExperienceOrb::isAlive)) {
                if (banco.meterXp(orb.getValue()) > 0)
                    break;
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, orb.getX(), orb.getY() + 0.2, orb.getZ(), 3, 0.1, 0.1, 0.1, 0);
                orb.discard();
                algo = true;
            }
        if (algo) {
            quieta = 0;
            trabajando = true;
            level.sendParticles(ParticleTypes.CLOUD, worldPosition.getX() + 0.5, worldPosition.getY() + 1.1, worldPosition.getZ() + 0.5,
                    2, 0.2, 0.05, 0.2, 0.01);
        } else if (++quieta > 8) {
            trabajando = false;
        }
    }

    /** Si cabe en algún hueco de salida que ya tenga eso. */
    private boolean cabe(ItemStack s) {
        for (int i = entradas; i < entradas + salidas; i++) {
            ItemStack h = items.getStackInSlot(i);
            if (ItemStack.isSameItemSameComponents(h, s) && h.getCount() < h.getMaxStackSize())
                return true;
        }
        return false;
    }

    @Override
    protected String nombre() {
        return "Aspiradora";
    }

    @Override
    protected void info(List<Component> tooltip) {
        tooltip.add(Component.literal("    Radio: " + radio() + " bloques").withStyle(ChatFormatting.GRAY));
        ItemStack f = items.getStackInSlot(0);
        tooltip.add(Component.literal(f.isEmpty() ? "    Recoge todo" : "    Solo recoge: " + f.getHoverName().getString())
                .withStyle(ChatFormatting.AQUA));
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return tipo != com.voltaje.item.MejoraItem.Tipo.VELOCIDAD;
    }
}

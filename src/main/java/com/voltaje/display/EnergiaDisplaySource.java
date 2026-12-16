package com.voltaje.display;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.PercentOrProgressBarDisplaySource;
import com.simibubi.create.content.trains.display.FlapDisplayBlockEntity;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Para el Display Link de Create: muestra la energía guardada en una batería, generador...
 * Modos: barra de progreso, porcentaje, FE guardados o capacidad total.
 */
public class EnergiaDisplaySource extends PercentOrProgressBarDisplaySource {

    @Nullable
    private static IEnergyStorage energia(DisplayLinkContext context) {
        return context.level().getCapability(Capabilities.EnergyStorage.BLOCK, context.getSourcePos(), null);
    }

    private static int modo(DisplayLinkContext context) {
        return context.sourceConfig().getInt("Mode");
    }

    @Override
    protected Float getProgress(DisplayLinkContext context) {
        IEnergyStorage e = energia(context);
        if (e == null)
            return null;
        if (e.getMaxEnergyStored() <= 0)
            return 0f;
        return (float) e.getEnergyStored() / e.getMaxEnergyStored();
    }

    @Override
    protected MutableComponent formatNumeric(DisplayLinkContext context, Float currentLevel) {
        int modo = modo(context);
        IEnergyStorage e = energia(context);
        if (modo == 1 || e == null)
            return Component.literal(Mth.clamp((int) (currentLevel * 100), 0, 100) + "%");
        long valor = modo == 3 ? e.getMaxEnergyStored() : e.getEnergyStored();
        String espacio = context.getTargetBlockEntity() instanceof FlapDisplayBlockEntity ? " " : "";
        return Component.literal(Formato.miles(valor) + espacio + " FE");
    }

    @Override
    protected boolean progressBarActive(DisplayLinkContext context) {
        return modo(context) == 0;
    }

    @Override
    protected boolean allowsLabeling(DisplayLinkContext context) {
        return true;
    }

    @Override
    protected String getTranslationKey() {
        return "energia";
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initConfigurationWidgets(DisplayLinkContext context, ModularGuiLineBuilder builder, boolean isFirstLine) {
        super.initConfigurationWidgets(context, builder, isFirstLine);
        if (isFirstLine)
            return;
        builder.addSelectionScrollInput(0, 120, (si, l) -> si
                .forOptions(List.of(
                        Component.translatable("voltaje.display_source.energia.barra"),
                        Component.translatable("voltaje.display_source.energia.porcentaje"),
                        Component.translatable("voltaje.display_source.energia.actual"),
                        Component.translatable("voltaje.display_source.energia.capacidad")))
                .titled(Component.translatable("voltaje.display_source.energia.mostrar")), "Mode");
    }
}

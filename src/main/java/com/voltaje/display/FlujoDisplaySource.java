package com.voltaje.display;

import java.util.List;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.NumericSingleLineDisplaySource;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.content.trains.display.FlapDisplayBlockEntity;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;
import com.voltaje.medidor.MedidorBlockEntity;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** Para el Display Link: los FE/t que pasan por un Medidor (o el total que ha pasado). */
public class FlujoDisplaySource extends NumericSingleLineDisplaySource {

    @Override
    protected MutableComponent provideLine(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof MedidorBlockEntity medidor))
            return EMPTY_LINE;
        String espacio = context.getTargetBlockEntity() instanceof FlapDisplayBlockEntity ? " " : "";
        if (context.sourceConfig().getInt("Mode") == 1)
            return Component.literal(Formato.miles(medidor.getTotal()) + espacio + " FE");
        return Component.literal(Formato.miles(medidor.getFlow()) + espacio + " FE/t");
    }

    @Override
    protected boolean allowsLabeling(DisplayLinkContext context) {
        return true;
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }

    @Override
    protected String getTranslationKey() {
        return "flujo";
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initConfigurationWidgets(DisplayLinkContext context, ModularGuiLineBuilder builder, boolean isFirstLine) {
        super.initConfigurationWidgets(context, builder, isFirstLine);
        if (isFirstLine)
            return;
        builder.addSelectionScrollInput(0, 120, (si, l) -> si
                .forOptions(List.of(
                        Component.translatable("voltaje.display_source.flujo.ahora"),
                        Component.translatable("voltaje.display_source.flujo.total")))
                .titled(Component.translatable("voltaje.display_source.energia.mostrar")), "Mode");
    }
}

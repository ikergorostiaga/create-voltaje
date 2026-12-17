package com.voltaje.ascensor;

import com.simibubi.create.api.contraption.ContraptionType;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.render.ContraptionEntityRenderer;
import com.simibubi.create.content.contraptions.render.ContraptionVisual;
import com.tterrag.registrate.util.entry.EntityEntry;
import com.voltaje.Voltaje;

import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registro del tipo de "contraption" del ascensor y de su entidad. */
public final class AscensorRegistro {

    public static final DeferredRegister<ContraptionType> TIPOS =
            DeferredRegister.create(CreateRegistries.CONTRAPTION_TYPE, Voltaje.MOD_ID);

    public static final DeferredHolder<ContraptionType, ContraptionType> TIPO =
            TIPOS.register("ascensor", () -> new ContraptionType(AscensorContraption::new));

    public static final EntityEntry<AscensorContraptionEntity> ENTIDAD = Voltaje.REGISTRATE
            .entity("ascensor", AscensorContraptionEntity::new, MobCategory.MISC)
            .visual(() -> ContraptionVisual::new)
            .properties(b -> b.setTrackingRange(10).setUpdateInterval(20).setShouldReceiveVelocityUpdates(false))
            .properties(AbstractContraptionEntity::build)
            .properties(b -> b.fireImmune())
            .renderer(() -> ContraptionEntityRenderer::new)
            .register();

    private AscensorRegistro() {
    }

    public static void register(IEventBus bus) {
        TIPOS.register(bus);
    }
}

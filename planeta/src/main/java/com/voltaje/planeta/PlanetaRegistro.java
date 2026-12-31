package com.voltaje.planeta;

import java.util.function.Supplier;

import com.voltaje.TieneEnergia;
import com.voltaje.planeta.desastre.OlaEntity;
import com.voltaje.planeta.desastre.TornadoEntity;
import com.voltaje.planeta.item.BotellaEntity;
import com.voltaje.planeta.item.SondaEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Lo que no son bloques ni objetos: el tornado, la ola, la sonda y los sonidos. */
public class PlanetaRegistro {

    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, VoltajePlaneta.MOD_ID);
    private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, VoltajePlaneta.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<TornadoEntity>> TORNADO = ENTIDADES.register("tornado",
            () -> EntityType.Builder.<TornadoEntity>of(TornadoEntity::new, MobCategory.MISC).sized(2, 8).clientTrackingRange(24).updateInterval(2).fireImmune().build("tornado"));
    public static final DeferredHolder<EntityType<?>, EntityType<OlaEntity>> OLA = ENTIDADES.register("ola",
            () -> EntityType.Builder.<OlaEntity>of(OlaEntity::new, MobCategory.MISC).sized(1, 1).clientTrackingRange(24).updateInterval(2).fireImmune().build("ola"));
    public static final DeferredHolder<EntityType<?>, EntityType<SondaEntity>> SONDA = ENTIDADES.register("sonda_tornados",
            () -> EntityType.Builder.<SondaEntity>of(SondaEntity::new, MobCategory.MISC).sized(0.8f, 1).clientTrackingRange(12).updateInterval(2).build("sonda_tornados"));
    public static final DeferredHolder<EntityType<?>, EntityType<BotellaEntity>> BOTELLA = ENTIDADES.register("tornado_embotellado",
            () -> EntityType.Builder.<BotellaEntity>of(BotellaEntity::new, MobCategory.MISC).sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10).build("tornado_embotellado"));

    // ---------------------------------------------------------------- sonidos

    public static final Supplier<SoundEvent> SON_TORNADO = sonido("tornado");
    public static final Supplier<SoundEvent> SON_TERREMOTO = sonido("terremoto");
    public static final Supplier<SoundEvent> SON_CRUJIDO = sonido("crujido");
    public static final Supplier<SoundEvent> SON_OLA = sonido("ola");
    public static final Supplier<SoundEvent> SON_ALERTA = sonido("alerta");
    public static final Supplier<SoundEvent> SON_ESTABILIZA = sonido("estabilizador");
    public static final Supplier<SoundEvent> SON_GENERADOR = sonido("generador_desastres");

    private static Supplier<SoundEvent> sonido(String nombre) {
        return SONIDOS.register(nombre, () -> SoundEvent.createVariableRangeEvent(VoltajePlaneta.rl(nombre)));
    }

    public static void register(IEventBus bus) {
        ENTIDADES.register(bus);
        SONIDOS.register(bus);
        bus.addListener(PlanetaRegistro::capacidades);
    }

    private static <T extends BlockEntity & TieneEnergia> void energia(RegisterCapabilitiesEvent e, BlockEntityType<T> t) {
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, t, (be, cara) -> be.getEnergyStorage());
    }

    /** Los cables ven las máquinas por aquí. */
    private static void capacidades(RegisterCapabilitiesEvent e) {
        energia(e, PlanetaBlockEntities.ESTACION.get());
        energia(e, PlanetaBlockEntities.SISMOGRAFO.get());
        energia(e, PlanetaBlockEntities.ESTABILIZADOR.get());
        energia(e, PlanetaBlockEntities.GENERADOR.get());
    }
}

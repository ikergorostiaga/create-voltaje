package com.voltaje.feria;

import net.minecraft.world.level.block.Block;
import net.minecraft.tags.TagKey;
import com.voltaje.feria.carrera.BolidoEntity;
import java.util.function.Supplier;

import com.mojang.serialization.Codec;
import com.voltaje.TieneEnergia;
import com.voltaje.feria.choque.AutoChoqueEntity;
import com.voltaje.feria.gente.VisitanteEntity;
import com.voltaje.feria.montana.VagonEntity;
import com.voltaje.feria.noria.CabinaEntity;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Las entidades, los sonidos y lo demás que hay que apuntar en el juego. */
public class FeriaRegistro {

    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, VoltajeFeria.MOD_ID);
    private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, VoltajeFeria.MOD_ID);
    private static final DeferredRegister.DataComponents COMPONENTES = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, VoltajeFeria.MOD_ID);

    /** El color de un coche de choque o de un globo, y el sabor de un algodón de azúcar. */
    public static final Supplier<DataComponentType<Integer>> COLOR = COMPONENTES.registerComponentType("color", b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** El número pintado en un bólido guardado. */
    public static final Supplier<DataComponentType<Integer>> DORSAL = COMPONENTES.registerComponentType("dorsal", b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    /** El suelo de una pista, donde se corre a tope; y el suelo natural que la torre puede cambiar por asfalto. */
    public static final TagKey<Block> ASFALTO = TagKey.create(Registries.BLOCK, VoltajeFeria.rl("asfalto")), ASFALTABLE = TagKey.create(Registries.BLOCK, VoltajeFeria.rl("asfaltable"));

    // los vagones y las cabinas no se guardan: los pone su estación, y así nunca hay de más
    public static final DeferredHolder<EntityType<?>, EntityType<VagonEntity>> VAGON = ENTIDADES.register("vagon",
            () -> EntityType.Builder.<VagonEntity>of(VagonEntity::new, MobCategory.MISC).sized(1.6f, 1.3f).clientTrackingRange(12).updateInterval(20).fireImmune().noSave().noSummon().build("vagon"));
    public static final DeferredHolder<EntityType<?>, EntityType<CabinaEntity>> CABINA = ENTIDADES.register("cabina",
            () -> EntityType.Builder.<CabinaEntity>of(CabinaEntity::new, MobCategory.MISC).sized(1.7f, 1.9f).clientTrackingRange(12).updateInterval(20).fireImmune().noSave().noSummon().build("cabina"));
    public static final DeferredHolder<EntityType<?>, EntityType<AutoChoqueEntity>> AUTO = ENTIDADES.register("coche_choque",
            () -> EntityType.Builder.<AutoChoqueEntity>of(AutoChoqueEntity::new, MobCategory.MISC).sized(1.5f, 0.95f).clientTrackingRange(8).updateInterval(1).fireImmune().build("coche_choque"));
    public static final DeferredHolder<EntityType<?>, EntityType<VisitanteEntity>> VISITANTE = ENTIDADES.register("visitante",
            () -> EntityType.Builder.<VisitanteEntity>of(VisitanteEntity::new, MobCategory.MISC).sized(0.6f, 1.85f).eyeHeight(1.62f).ridingOffset(-0.6f).clientTrackingRange(8).updateInterval(3).noSave().build("visitante"));

    public static final DeferredHolder<EntityType<?>, EntityType<BolidoEntity>> BOLIDO = ENTIDADES.register("bolido",
            () -> EntityType.Builder.<BolidoEntity>of(BolidoEntity::new, MobCategory.MISC).sized(1.9f, 0.95f).clientTrackingRange(12).updateInterval(1).fireImmune().build("bolido"));

    // ---------------------------------------------------------------- sonidos

    public static final Supplier<SoundEvent> SON_RAIL = sonido("rail");
    public static final Supplier<SoundEvent> SON_CADENA = sonido("cadena");
    public static final Supplier<SoundEvent> SON_VIENTO = sonido("viento");
    public static final Supplier<SoundEvent> SON_IMPULSO = sonido("impulso");
    public static final Supplier<SoundEvent> SON_SALIDA = sonido("salida");
    public static final Supplier<SoundEvent> SON_LLEGADA = sonido("llegada");
    public static final Supplier<SoundEvent> SON_PITIDO = sonido("pitido");
    public static final Supplier<SoundEvent> SON_GRITO = sonido("grito");
    public static final Supplier<SoundEvent> SON_PIEZA = sonido("pieza");
    public static final Supplier<SoundEvent> SON_QUITA = sonido("quita");
    public static final Supplier<SoundEvent> SON_FANFARRIA = sonido("fanfarria");
    public static final Supplier<SoundEvent> SON_ORGANILLO = sonido("organillo");
    public static final Supplier<SoundEvent> SON_CHOQUE = sonido("choque");
    public static final Supplier<SoundEvent> SON_BOCINA = sonido("bocina");
    public static final Supplier<SoundEvent> SON_CAJA = sonido("caja");
    public static final Supplier<SoundEvent> SON_MAZO = sonido("mazo");
    public static final Supplier<SoundEvent> SON_CAMPANA = sonido("campana");
    public static final Supplier<SoundEvent> SON_PELUCHE = sonido("peluche");

    public static final Supplier<SoundEvent> SON_BOLIDO = sonido("bolido");
    public static final Supplier<SoundEvent> SON_SEMAFORO = sonido("semaforo");
    public static final Supplier<SoundEvent> SON_GOMA = sonido("goma");
    public static final Supplier<SoundEvent> SON_DERRAPE = sonido("derrape");
    public static final Supplier<SoundEvent> SON_LLAVE = sonido("llave");

    private static Supplier<SoundEvent> sonido(String nombre) {
        return SONIDOS.register(nombre, () -> SoundEvent.createVariableRangeEvent(VoltajeFeria.rl(nombre)));
    }

    public static void register(IEventBus bus) {
        ENTIDADES.register(bus);
        SONIDOS.register(bus);
        COMPONENTES.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> e.put(VISITANTE.get(), VisitanteEntity.atributos().build()));
        bus.addListener(FeriaRegistro::capacidades);
        // al pasar pegado al suelo o a un muro, el que va en el tren o en la noria no se ahoga
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent e) -> {
            if (e.getSource().is(net.minecraft.world.damagesource.DamageTypes.IN_WALL) && (e.getEntity().getVehicle() instanceof VagonEntity || e.getEntity().getVehicle() instanceof CabinaEntity))
                e.setCanceled(true);
        });
    }

    private static <T extends BlockEntity & TieneEnergia> void energia(RegisterCapabilitiesEvent e, BlockEntityType<T> t) {
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, t, (be, cara) -> be.getEnergyStorage());
    }

    /** Los cables ven las máquinas por aquí. */
    private static void capacidades(RegisterCapabilitiesEvent e) {
        energia(e, FeriaBlockEntities.ESTACION.get());
        energia(e, FeriaBlockEntities.NORIA.get());
        energia(e, FeriaBlockEntities.CHOQUE.get());
        energia(e, FeriaBlockEntities.TAQUILLA.get());
        energia(e, FeriaBlockEntities.ALGODON.get());
        energia(e, FeriaBlockEntities.MARTILLO.get());
        energia(e, FeriaBlockEntities.META.get());
        energia(e, FeriaBlockEntities.TALLER.get());
    }
}

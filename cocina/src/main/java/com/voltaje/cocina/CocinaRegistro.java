package com.voltaje.cocina;

import java.util.function.Supplier;

import com.mojang.serialization.Codec;
import com.voltaje.TieneEnergia;
import com.voltaje.cocina.robot.CamareroEntity;
import com.voltaje.cocina.sala.AsientoEntity;
import com.voltaje.cocina.sala.ClienteEntity;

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
public class CocinaRegistro {

    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, VoltajeCocina.MOD_ID);
    private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, VoltajeCocina.MOD_ID);
    private static final DeferredRegister.DataComponents COMPONENTES = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, VoltajeCocina.MOD_ID);

    /** Lo bien que ha salido un plato, de 1 a 3. */
    public static final Supplier<DataComponentType<Integer>> ESTRELLAS = numero("estrellas");
    /** La batería y el color de un robot camarero guardado. */
    public static final Supplier<DataComponentType<Integer>> ENERGIA = numero("energia"), COLOR = numero("color");

    private static Supplier<DataComponentType<Integer>> numero(String id) {
        return COMPONENTES.registerComponentType(id, b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    }

    // los clientes no se guardan con el mundo: vuelven a venir cuando el restaurante está abierto
    public static final DeferredHolder<EntityType<?>, EntityType<ClienteEntity>> CLIENTE = ENTIDADES.register("cliente",
            () -> EntityType.Builder.<ClienteEntity>of(ClienteEntity::new, MobCategory.MISC).sized(0.6f, 1.85f).eyeHeight(1.62f).ridingOffset(-0.6f).clientTrackingRange(8).updateInterval(3).noSave().build("cliente"));
    public static final DeferredHolder<EntityType<?>, EntityType<AsientoEntity>> ASIENTO = ENTIDADES.register("asiento",
            () -> EntityType.Builder.<AsientoEntity>of(AsientoEntity::new, MobCategory.MISC).sized(0.25f, 0.35f).clientTrackingRange(8).updateInterval(20).fireImmune().noSave().noSummon().build("asiento"));
    public static final DeferredHolder<EntityType<?>, EntityType<CamareroEntity>> CAMARERO = ENTIDADES.register("robot_camarero",
            () -> EntityType.Builder.<CamareroEntity>of(CamareroEntity::new, MobCategory.MISC).sized(0.7f, 1.6f).eyeHeight(1.4f).clientTrackingRange(8).updateInterval(2).fireImmune().build("robot_camarero"));

    // ---------------------------------------------------------------- sonidos

    public static final Supplier<SoundEvent> SON_CORTE = sonido("corte");
    public static final Supplier<SoundEvent> SON_SARTEN = sonido("sarten");
    public static final Supplier<SoundEvent> SON_FRIE = sonido("frie");
    public static final Supplier<SoundEvent> SON_HIERVE = sonido("hierve");
    public static final Supplier<SoundEvent> SON_TIMBRE = sonido("timbre");
    public static final Supplier<SoundEvent> SON_PLATO = sonido("plato");
    public static final Supplier<SoundEvent> SON_CAJA = sonido("caja");
    public static final Supplier<SoundEvent> SON_PEDIDO = sonido("pedido");
    public static final Supplier<SoundEvent> SON_ESTRELLA = sonido("estrella");
    public static final Supplier<SoundEvent> SON_ROBOT = sonido("robot");
    public static final Supplier<SoundEvent> SON_RUEDAS = sonido("ruedas");
    public static final Supplier<SoundEvent> SON_SERVO = sonido("servo");
    public static final Supplier<SoundEvent> SON_ALIENTO = sonido("aliento");
    public static final Supplier<SoundEvent> SON_GAS = sonido("gas");
    public static final Supplier<SoundEvent> SON_CHISPAZO = sonido("chispazo");
    public static final Supplier<SoundEvent> SON_PISOTON = sonido("pisoton");
    public static final Supplier<SoundEvent> SON_BONK = sonido("bonk");

    private static Supplier<SoundEvent> sonido(String nombre) {
        return SONIDOS.register(nombre, () -> SoundEvent.createVariableRangeEvent(VoltajeCocina.rl(nombre)));
    }

    public static void register(IEventBus bus) {
        ENTIDADES.register(bus);
        SONIDOS.register(bus);
        COMPONENTES.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(CLIENTE.get(), ClienteEntity.atributos().build());
            e.put(CAMARERO.get(), CamareroEntity.atributos().build());
        });
        bus.addListener(CocinaRegistro::capacidades);
    }

    private static <T extends BlockEntity & TieneEnergia> void energia(RegisterCapabilitiesEvent e, BlockEntityType<T> t) {
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, t, (be, cara) -> be.getEnergyStorage());
    }

    /** Los cables ven las máquinas por aquí. */
    private static void capacidades(RegisterCapabilitiesEvent e) {
        energia(e, CocinaBlockEntities.FUEGO.get());
        energia(e, CocinaBlockEntities.PASE.get());
        energia(e, CocinaBlockEntities.CHEF.get());
        energia(e, CocinaBlockEntities.CAJA.get());
    }
}

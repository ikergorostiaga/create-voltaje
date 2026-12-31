package com.voltaje.cocina.efecto;

import com.voltaje.cocina.VoltajeCocina;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Los efectos que solo dan los platos de la carta. Lo que hacen está en ComidaLoca. */
public final class Efectos {

    private static final DeferredRegister<MobEffect> EFECTOS = DeferredRegister.create(Registries.MOB_EFFECT, VoltajeCocina.MOD_ID);

    /** Un efecto sin más: el juego no deja crear MobEffect directamente. */
    private static class Efecto extends MobEffect {
        Efecto(int color) {
            super(MobEffectCategory.BENEFICIAL, color);
        }
    }

    public static final Holder<MobEffect> GIGANTE = EFECTOS.register("gigante", () -> new Efecto(0xE8A03C)
            .addAttributeModifier(Attributes.SCALE, VoltajeCocina.rl("gigante_talla"), 1.1, Operation.ADD_VALUE)
            .addAttributeModifier(Attributes.STEP_HEIGHT, VoltajeCocina.rl("gigante_paso"), 0.8, Operation.ADD_VALUE)
            .addAttributeModifier(Attributes.ATTACK_DAMAGE, VoltajeCocina.rl("gigante_golpe"), 6, Operation.ADD_VALUE)
            .addAttributeModifier(Attributes.ATTACK_KNOCKBACK, VoltajeCocina.rl("gigante_empuje"), 1.5, Operation.ADD_VALUE)
            .addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, VoltajeCocina.rl("gigante_firme"), 0.8, Operation.ADD_VALUE)
            .addAttributeModifier(Attributes.BLOCK_INTERACTION_RANGE, VoltajeCocina.rl("gigante_alcance"), 3, Operation.ADD_VALUE)
            .addAttributeModifier(Attributes.ENTITY_INTERACTION_RANGE, VoltajeCocina.rl("gigante_brazo"), 2.5, Operation.ADD_VALUE)
            .addAttributeModifier(Attributes.MOVEMENT_SPEED, VoltajeCocina.rl("gigante_zancada"), 0.25, Operation.ADD_MULTIPLIED_TOTAL)
            .addAttributeModifier(Attributes.JUMP_STRENGTH, VoltajeCocina.rl("gigante_salto"), 0.18, Operation.ADD_VALUE)
            .addAttributeModifier(Attributes.SAFE_FALL_DISTANCE, VoltajeCocina.rl("gigante_caida"), 8, Operation.ADD_VALUE));
    public static final Holder<MobEffect> DIMINUTO = EFECTOS.register("diminuto", () -> new Efecto(0xF08AC8)
            .addAttributeModifier(Attributes.SCALE, VoltajeCocina.rl("diminuto_talla"), -0.72, Operation.ADD_VALUE)
            .addAttributeModifier(Attributes.MOVEMENT_SPEED, VoltajeCocina.rl("diminuto_paso"), 0.1, Operation.ADD_MULTIPLIED_TOTAL)
            .addAttributeModifier(Attributes.SAFE_FALL_DISTANCE, VoltajeCocina.rl("diminuto_caida"), 20, Operation.ADD_VALUE));
    public static final Holder<MobEffect> VOLAR = EFECTOS.register("volar", () -> new Efecto(0xD8F0FF)
            .addAttributeModifier(NeoForgeMod.CREATIVE_FLIGHT, VoltajeCocina.rl("alitas"), 1, Operation.ADD_VALUE));
    public static final Holder<MobEffect> ALIENTO = EFECTOS.register("aliento_fuego", () -> new Efecto(0xFF6A1E));
    public static final Holder<MobEffect> GASES = EFECTOS.register("gases", () -> new Efecto(0x8CB83C));
    public static final Holder<MobEffect> ELECTRICO = EFECTOS.register("electrico", () -> new Efecto(0x6AD8FF));
    public static final Holder<MobEffect> HELADOR = EFECTOS.register("helador", () -> new Efecto(0xA8E8FF));
    public static final Holder<MobEffect> TREPA = EFECTOS.register("trepa", () -> new Efecto(0xC8507A));
    public static final Holder<MobEffect> ECO = EFECTOS.register("eco", () -> new Efecto(0xFFD84A));

    private Efectos() {
    }

    public static void register(IEventBus bus) {
        EFECTOS.register(bus);
        NeoForge.EVENT_BUS.register(ComidaLoca.class);
    }
}

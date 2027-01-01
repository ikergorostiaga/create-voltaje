package com.voltaje.enjambre.ser;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.Nullable;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.Tags;

/** Una criatura en la que puede convertirse el alien: cómo es de grande, lo que sabe hacer y lo que hace con el botón derecho. */
public final class Forma {

    /** Lo que se sabe hacer sin tocar nada. */
    public static final int VUELA = 1, TREPA = 2, NADA = 4, IGNIFUGA = 8, PLANEA = 16, MONSTRUO = 32, VE = 64, SIN_CAIDA = 128;
    public static final String[] DONES = { "vuela", "trepa", "nada", "ignifuga", "planea", "monstruo", "ve", "sin_caida" };

    /** Lo del botón derecho: lo que gasta de masa y lo que tarda en volver. */
    public enum Boton {
        VOZ(0, 20), ECO(2, 80), TELEPORTE(6, 14), FUEGO(3, 14), BOLA(9, 36), EXPLOTA(35, 160), SONICO(14, 80), EMBESTIDA(4, 36), LANZA(4, 24), TELA(3, 28), HUEVO(1, 8), TINTA(3, 60), MORDISCO(1, 14), VENENO(2, 18), PASTA(0, 12), FLECHA(2, 16);

        public final float masa;
        public final int espera;

        Boton(float masa, int espera) {
            this.masa = masa;
            this.espera = espera;
        }

        public MutableComponent texto() {
            return Component.translatable("boton.voltaje_enjambre." + name().toLowerCase(java.util.Locale.ROOT));
        }
    }

    private record Mano(int dones, @Nullable Boton boton, float prisa, float salto, float pega) {
    }

    private static final Map<String, Mano> A_MANO = new HashMap<>();
    private static final Map<EntityType<?>, Forma> SABIDAS = new HashMap<>();

    static {
        m(VUELA | VE, Boton.ECO, 0, 0, 0, "bat");
        m(VUELA, Boton.VOZ, 0, 0, 0, "parrot", "allay");
        m(VUELA, Boton.VENENO, 0, 0, 0, "bee");
        m(VUELA | VE, Boton.MORDISCO, 0, 0, 4, "phantom", "vex");
        m(VUELA | IGNIFUGA, Boton.BOLA, 0, 0, 0, "ghast");
        m(VUELA | IGNIFUGA, Boton.FUEGO, 0, 0, 3, "blaze");
        m(PLANEA | SIN_CAIDA, Boton.HUEVO, 0.1f, 0.05f, 0, "chicken");
        m(TREPA | VE, Boton.TELA, 0.3f, 0.1f, 2, "spider");
        m(TREPA | VE, Boton.VENENO, 0.3f, 0.1f, 2, "cave_spider");
        m(TREPA, Boton.MORDISCO, 0.2f, 0, 1, "silverfish", "endermite");
        m(VE, Boton.TELEPORTE, 0.25f, 0.05f, 5, "enderman");
        m(0, Boton.EXPLOTA, 0, 0, 0, "creeper");
        m(NADA, Boton.ECO, 0, 0, 2, "dolphin");
        m(NADA | VE, Boton.TINTA, 0, 0, 0, "squid", "glow_squid");
        m(NADA | VE, Boton.SONICO, 0, 0, 3, "guardian", "elder_guardian");
        m(0, Boton.EMBESTIDA, 1.1f, 0.24f, 2, "horse", "donkey", "mule", "skeleton_horse", "zombie_horse", "camel");
        m(VE, Boton.ECO, 0.6f, 0.08f, 3, "wolf", "fox");
        m(SIN_CAIDA | VE, Boton.VOZ, 0.6f, 0.12f, 1, "cat", "ocelot");
        m(SIN_CAIDA, Boton.PASTA, 0.5f, 0.32f, 0, "rabbit");
        m(SIN_CAIDA | NADA, Boton.VOZ, 0.2f, 0.36f, 0, "frog");
        m(SIN_CAIDA, Boton.EMBESTIDA, 0.3f, 0.34f, 3, "goat");
        m(SIN_CAIDA, Boton.EMBESTIDA, 0.1f, 0.34f, 3, "slime");
        m(SIN_CAIDA | IGNIFUGA, Boton.EMBESTIDA, 0.1f, 0.34f, 4, "magma_cube");
        m(0, Boton.LANZA, -0.1f, 0, 12, "iron_golem");
        m(0, Boton.EMBESTIDA, 0.15f, 0, 11, "ravager");
        m(0, Boton.LANZA, 0.1f, 0, 6, "hoglin", "zoglin", "polar_bear");
        m(VE, Boton.SONICO, 0, 0, 16, "warden");
        m(IGNIFUGA, Boton.LANZA, 0.15f, 0, 2, "strider");
        m(0, Boton.FLECHA, 0, 0, 1, "skeleton", "stray", "bogged", "pillager");
        m(IGNIFUGA, Boton.MORDISCO, 0, 0, 7, "wither_skeleton");
        m(SIN_CAIDA, Boton.EMBESTIDA, 0.3f, 0.34f, 3, "breeze");
        m(NADA, Boton.VOZ, 0, 0, 0, "turtle", "axolotl");
    }

    private static void m(int dones, Boton b, float prisa, float salto, float pega, String... quienes) {
        for (String q : quienes)
            A_MANO.put(q, new Mano(dones, b, prisa, salto, pega));
    }

    public final EntityType<?> tipo;
    public final String id;
    public final int dones;
    public final Boton boton;
    /** Lo que corre, salta y pega de más que un cuerpo normal. */
    public final float prisa, salto, pega;
    /** Lo que mide, ya encogida si era demasiado grande, y cuánto se ha encogido. */
    public final EntityDimensions medida;
    public final float escala;

    private Forma(EntityType<?> tipo, LivingEntity e) {
        this.tipo = tipo;
        ResourceLocation r = BuiltInRegistries.ENTITY_TYPE.getKey(tipo);
        this.id = r.toString();
        int d = (e instanceof FlyingMob || e instanceof FlyingAnimal ? VUELA | SIN_CAIDA : 0) | (e instanceof WaterAnimal || tipo.is(net.minecraft.tags.EntityTypeTags.AQUATIC) ? NADA : 0) | (tipo.fireImmune() ? IGNIFUGA : 0) | (e instanceof Enemy ? MONSTRUO : 0);
        Mano a = r.getNamespace().equals("minecraft") ? A_MANO.get(r.getPath()) : null;
        double corre = e.getAttributes().hasAttribute(Attributes.MOVEMENT_SPEED) ? e.getAttributeBaseValue(Attributes.MOVEMENT_SPEED) : 0.25, duele = e.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? e.getAttributeBaseValue(Attributes.ATTACK_DAMAGE) : 0;
        EntityDimensions m = tipo.getDimensions();
        this.escala = Math.min(1, Math.min(3.6f / m.height(), 2.6f / m.width()));
        this.medida = m.scale(escala);
        if (a != null) {
            this.dones = d | a.dones;
            this.boton = a.boton;
            this.prisa = a.prisa;
            this.salto = a.salto;
            this.pega = a.pega;
        } else {
            boolean grande = m.width() > 1.5f;
            this.dones = d;
            this.prisa = (float) Mth.clamp((corre - 0.25) * 2.2, -0.2, 0.9);
            this.salto = 0;
            this.pega = (float) Mth.clamp(duele - 1, 0, 14);
            this.boton = duele >= 5 && grande ? Boton.EMBESTIDA : duele > 0 ? Boton.MORDISCO : e instanceof Animal ? Boton.PASTA : Boton.VOZ;
        }
    }

    /** La de esa criatura, o nada si no se puede copiar. */
    @Nullable
    public static Forma de(EntityType<?> t, Level l) {
        if (SABIDAS.containsKey(t))
            return SABIDAS.get(t);
        Forma f = null;
        try {
            if (t != EntityType.PLAYER && !t.is(Tags.EntityTypes.BOSSES) && t.create(l) instanceof LivingEntity e && vale(e))
                f = new Forma(t, e);
        } catch (RuntimeException | LinkageError x) {
            // hay criaturas de otros mods que no se pueden crear así: esas no se copian
        }
        SABIDAS.put(t, f);
        return f;
    }

    @Nullable
    public static Forma de(String id, Level l) {
        if (id.isEmpty())
            return null;
        ResourceLocation r = ResourceLocation.tryParse(id);
        return r == null ? null : BuiltInRegistries.ENTITY_TYPE.getOptional(r).map(t -> de(t, l)).orElse(null);
    }

    private static boolean vale(Entity e) {
        return e instanceof Mob m && !(e instanceof ArmorStand) && !(e instanceof Player) && !(e instanceof ReplicaEntity) && !(e instanceof CriaEntity) && m.getMaxHealth() <= 500 && m.getType().getDimensions().height() > 0.1f;
    }

    public boolean sabe(int don) {
        return (dones & don) != 0;
    }

    public Component nombre() {
        return tipo.getDescription();
    }
}

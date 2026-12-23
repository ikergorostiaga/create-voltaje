package com.voltaje.defensa.nucleo;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.VoltajeDefensa;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

/** Qué enemigos trae cada oleada y con qué equipo. */
public final class Oleadas {

    /** Dónde guarda cada enemigo la posición del núcleo que ataca. */
    public static final String ETIQUETA = "NucleoDefensa";
    /** Cada cuántas oleadas viene el jefe. */
    public static final int CADA_JEFE = 5;
    private static final int MAXIMO = 40;

    /** Los jefes. Cada uno es un bit, porque en las oleadas altas vienen los dos juntos. */
    public static final int COLOSO = 1, DIRIGIBLE = 2;

    /** Los tipos de enemigo: desde qué oleada salen y cuánto salen (cuanto más peso, más). */
    public enum Enemigo {
        ZOMBI("Zombis", 1, 10),
        ESQUELETO("Arqueros", 2, 6),
        ARANA("Arañas", 3, 4),
        ZAPADOR("Zapadores (creepers que vuelan los muros)", 4, 3),
        PHANTOM("Phantoms (por el aire)", 5, 2),
        BRUJA("Brujas", 6, 2),
        TALADRADOR("Taladradores (abren agujeros en los muros)", 7, 2),
        VINDICADOR("Vindicadores", 8, 3),
        ESCUDERO("Escuderos (su burbuja para los disparos)", 9, 1);

        public final String nombre;
        public final int desde, peso;

        Enemigo(String nombre, int desde, int peso) {
            this.nombre = nombre;
            this.desde = desde;
            this.peso = peso;
        }

        EntityType<? extends Mob> tipo() {
            return switch (this) {
                case ZOMBI -> EntityType.ZOMBIE;
                case ESQUELETO -> EntityType.SKELETON;
                case ARANA -> EntityType.SPIDER;
                case ZAPADOR -> EntityType.CREEPER;
                case PHANTOM -> EntityType.PHANTOM;
                case BRUJA -> EntityType.WITCH;
                case TALADRADOR -> DefensaRegistro.TALADRADOR.get();
                case ESCUDERO -> DefensaRegistro.ESCUDERO.get();
                case VINDICADOR -> EntityType.VINDICATOR;
            };
        }
    }

    private Oleadas() {
    }

    public static int cuantos(int oleada) {
        return Math.min(MAXIMO, 4 + 2 * oleada);
    }

    public static boolean hayJefe(int oleada) {
        return oleada % CADA_JEFE == 0;
    }

    /** Qué jefes vienen: el Coloso cada 5 oleadas, el Dirigible cada 10 (y desde la 20, los dos a la vez). */
    public static int jefes(int oleada) {
        if (!hayJefe(oleada))
            return 0;
        return oleada % 10 != 0 ? COLOSO : oleada < 20 ? DIRIGIBLE : COLOSO | DIRIGIBLE;
    }

    /** Todos los que vienen en esa oleada, con los jefes. */
    public static int total(int oleada) {
        return cuantos(oleada) + Integer.bitCount(jefes(oleada));
    }

    /** Si es uno de los jefes: a esos no se les congela ni se les arrastra. */
    public static boolean esJefe(LivingEntity e) {
        return e instanceof ColosoEntity || e instanceof DirigibleEntity;
    }

    public static String nombreJefes(int jefes) {
        return switch (jefes) {
            case COLOSO -> "un Coloso de asedio";
            case DIRIGIBLE -> "un Dirigible de guerra";
            case COLOSO | DIRIGIBLE -> "un Coloso de asedio y un Dirigible de guerra";
            default -> "";
        };
    }

    /** Los tipos que pueden salir en esa oleada. */
    public static List<Enemigo> tipos(int oleada) {
        List<Enemigo> l = new ArrayList<>();
        for (Enemigo e : Enemigo.values())
            if (oleada >= e.desde)
                l.add(e);
        return l;
    }

    private static Enemigo elegir(int oleada, RandomSource azar) {
        List<Enemigo> l = tipos(oleada);
        int total = l.stream().mapToInt(e -> e.peso).sum();
        int n = azar.nextInt(total);
        for (Enemigo e : l) {
            n -= e.peso;
            if (n < 0)
                return e;
        }
        return Enemigo.ZOMBI;
    }

    /** Crea un enemigo de esa oleada en ese sitio y lo manda contra el núcleo. */
    @Nullable
    public static Mob crear(ServerLevel level, BlockPos nucleo, BlockPos sitio, int oleada) {
        Enemigo tipo = elegir(oleada, level.random);
        Mob m = tipo.tipo().create(level);
        if (m == null)
            return null;
        BlockPos p = sitio;
        if (tipo == Enemigo.PHANTOM) // da vueltas encima del núcleo
            p = nucleo.offset(level.random.nextInt(21) - 10, 16, level.random.nextInt(21) - 10);
        return soltar(level, m, nucleo, p, oleada);
    }

    @Nullable
    public static Mob crearJefe(ServerLevel level, BlockPos nucleo, BlockPos sitio, int oleada, int cual) {
        Mob m = cual == DIRIGIBLE ? DefensaRegistro.DIRIGIBLE.get().create(level) : DefensaRegistro.COLOSO.get().create(level);
        return m == null ? null : soltar(level, m, nucleo, cual == DIRIGIBLE ? sitio.above(14) : sitio, oleada);
    }

    /** Un zombi que cae del Dirigible, despacio. Si hay un núcleo en marcha cuenta para su oleada. */
    static void paracaidista(ServerLevel level, @Nullable NucleoBlockEntity nucleo, Vec3 sitio) {
        Zombie z = EntityType.ZOMBIE.create(level);
        if (z == null)
            return;
        z.moveTo(sitio.x, sitio.y, sitio.z, level.random.nextFloat() * 360, 0);
        int oleada = nucleo == null ? 5 : nucleo.getOleada();
        equipar(z, oleada, level.random);
        z.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20 * 30));
        z.setPersistenceRequired();
        z.setCanPickUpLoot(false);
        if (nucleo != null)
            z.getPersistentData().putLong(ETIQUETA, nucleo.getBlockPos().asLong());
        if (level.addFreshEntity(z) && nucleo != null)
            nucleo.refuerzo(z);
    }

    @Nullable
    private static Mob soltar(ServerLevel level, Mob m, BlockPos nucleo, BlockPos p, int oleada) {
        m.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, level.random.nextFloat() * 360, 0);
        EventHooks.finalizeMobSpawn(m, level, level.getCurrentDifficultyAt(p), MobSpawnType.EVENT, null);
        if (m instanceof Zombie z)
            z.setBaby(false);
        if (m instanceof Creeper)
            m.setCustomName(Component.literal("Zapador"));
        equipar(m, oleada, level.random);
        fortalecer(m, oleada);
        m.setPersistenceRequired();
        m.setCanPickUpLoot(false);
        m.getPersistentData().putLong(ETIQUETA, nucleo.asLong());
        return level.addFreshEntity(m) ? m : null;
    }

    /** Más vida con cada oleada, y ven más lejos para encontrar el camino. */
    private static void fortalecer(Mob m, int oleada) {
        AttributeInstance lejos = m.getAttribute(Attributes.FOLLOW_RANGE);
        if (lejos != null)
            lejos.setBaseValue(Math.max(lejos.getBaseValue(), 48));
        AttributeInstance vida = m.getAttribute(Attributes.MAX_HEALTH);
        if (vida != null && oleada > 1) {
            double extra = Math.min(1.5, 0.06 * (oleada - 1));
            vida.addPermanentModifier(new AttributeModifier(ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "oleada"),
                    extra, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            m.setHealth(m.getMaxHealth());
        }
    }

    private static void equipar(Mob m, int oleada, RandomSource azar) {
        boolean zombi = m instanceof Zombie;
        if (!zombi && m.getType() != EntityType.SKELETON)
            return;
        // material: cuero, cota de malla, hierro y diamante según avanza
        Item[][] ropa = {
                { Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS },
                { Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_BOOTS },
                { Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS },
                { Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS } };
        Item[] conjunto = ropa[Math.min(3, oleada / 5)];
        // casco siempre: así no arden si amanece a mitad de la oleada
        poner(m, EquipmentSlot.HEAD, conjunto[0]);
        float suerte = Math.min(0.9f, 0.1f * oleada);
        if (azar.nextFloat() < suerte)
            poner(m, EquipmentSlot.CHEST, conjunto[1]);
        if (azar.nextFloat() < suerte)
            poner(m, EquipmentSlot.LEGS, conjunto[2]);
        if (azar.nextFloat() < suerte)
            poner(m, EquipmentSlot.FEET, conjunto[3]);
        if (zombi && azar.nextFloat() < suerte)
            poner(m, EquipmentSlot.MAINHAND, oleada >= 12 ? Items.DIAMOND_AXE : oleada >= 6 ? Items.IRON_AXE : Items.STONE_SWORD);
    }

    /** El equipo no se cae al morir: si no, las oleadas serían una fábrica de armaduras. */
    private static void poner(Mob m, EquipmentSlot hueco, Item item) {
        m.setItemSlot(hueco, new ItemStack(item));
        m.setDropChance(hueco, 0f);
    }
}

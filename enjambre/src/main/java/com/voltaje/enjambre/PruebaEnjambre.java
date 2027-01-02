package com.voltaje.enjambre;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.mojang.authlib.GameProfile;
import com.voltaje.enjambre.llegada.CapsulaBlockEntity;
import com.voltaje.enjambre.llegada.Llegada;
import com.voltaje.enjambre.ser.Ataque;
import com.voltaje.enjambre.ser.Alimento;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.CuerpoEventos;
import com.voltaje.enjambre.ser.Devorar;
import com.voltaje.enjambre.ser.Evolucion;
import com.voltaje.enjambre.ser.Habilidad;
import com.voltaje.enjambre.ser.Materia;
import com.voltaje.enjambre.ser.Ordenes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Las pruebas del enjambre: la caída, la masa, absorber, el árbol, los modos de devorar y los ataques. Van tick a tick, porque al jugador de mentira no lo mueve el juego. */
final class PruebaEnjambre {

    private static final int Y = -60;
    private static final BlockPos CAMPO = new BlockPos(2400, Y, 1300), CRATER = new BlockPos(2440, Y + 6, 1300);
    private static int reloj = -1;
    private static FakePlayer p;
    private static Cuerpo c;
    private static final List<Husk> fila = new ArrayList<>();
    private static float antes;

    private PruebaEnjambre() {
    }

    static void decir(ServerLevel l, boolean bien, String que) {
        l.getServer().getCommands().performPrefixedCommand(l.getServer().createCommandSourceStack(), "say " + (bien ? "OK " : "FALLO ") + que);
    }

    /** Las tres últimas van a la vez: cuando acaba la que queda, ya no hay más que esperar. */
    private static int acabadas = 0;

    static void acaba(ServerLevel l) {
        if (++acabadas == ULTIMAS)
            decir(l, true, "ENJAMBRE TERMINADO");
    }

    private static final int ULTIMAS = 3;

    static <T extends Mob> T bicho(ServerLevel l, EntityType<T> t, Vec3 d) {
        T v = t.create(l);
        v.moveTo(d);
        v.setPersistenceRequired();
        v.setNoAi(true);
        v.addTag("luna");
        v.addTag("feria");
        l.addFreshEntity(v);
        return v;
    }

    private static Vec3 campo(double x, double z) {
        return CAMPO.getBottomCenter().add(x, 0, z);
    }

    private static void mirar(Vec3 desde, float yaw, float pitch) {
        p.moveTo(desde.x, desde.y, desde.z, yaw, pitch);
        p.setYHeadRot(yaw);
        p.setOnGround(true);
    }

    private static void mirarA(Vec3 desde, Vec3 a) {
        Vec3 d = a.subtract(desde.add(0, p.getEyeHeight(), 0));
        mirar(desde, (float) Math.toDegrees(Math.atan2(-d.x, d.z)), (float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())));
    }

    /** Un golpe de mentira: devuelve lo que llega al núcleo. */
    private static float golpe(DamageSource s, float n) {
        var caja = new DamageContainer(s, n);
        var e = new LivingIncomingDamageEvent(p, caja);
        CuerpoEventos.alRecibir(e);
        if (e.isCanceled())
            return 0;
        var d = new LivingDamageEvent.Pre(p, caja);
        d.setNewDamage(e.getAmount());
        CuerpoEventos.alDoler(d);
        return d.getNewDamage();
    }

    private static void aprende(Habilidad h, int hasta) {
        while (c.nivel(h) < hasta) {
            for (Habilidad.Coste k : h.coste(c.nivel(h)))
                c.materias[k.materia().ordinal()] += k.cuanto();
            if (!Evolucion.aprender(p, c, h))
                return;
        }
    }

    /** Absorbe lo que mira hasta acabar. Devuelve los ticks que ha tardado. */
    private static int absorber(BlockPos q, int tope) {
        Ordenes.cumplir(p, Ordenes.ABSORBER, 1);
        int n = 0;
        while (n < tope && !p.level().getBlockState(q).isAir()) {
            p.tickCount++;
            CuerpoEventos.tick(p, c);
            n++;
        }
        Ordenes.cumplir(p, Ordenes.ABSORBER, 0);
        CuerpoEventos.tick(p, c);
        return n;
    }

    static int empezar(ServerLevel l) {
        p = FakePlayerFactory.get(l, new GameProfile(UUID.fromString("7d0e4c1a-5b6f-4f0a-8c1d-00000000a0e2"), "[Enjambre]"));
        p.getInventory().clearContent();
        c = Cuerpo.de(p);
        c.leer(new Cuerpo().guardar(true));
        fila.clear();
        mirar(campo(0, 0), 0, 0);
        List<String> falta = new ArrayList<>();
        for (String n : List.of("nanites", "aleacion_viva", "semilla_nanites"))
            if (l.getRecipeManager().byKey(VoltajeEnjambre.rl(n)).isEmpty())
                falta.add(n);
        for (String n : List.of("root", "alien", "absorber", "ocho", "todas", "evolucion", "perfecto", "crecer", "enorme", "poca_cosa", "arbol", "tunel", "energia", "rayo", "pinchos", "tentaculo", "lanzar", "martillo", "nube", "piel", "adaptado", "liquido", "rendija", "copiar", "criatura", "volar", "explotar", "zoo", "renacer"))
            if (l.getServer().getAdvancements().get(VoltajeEnjambre.rl(n)) == null)
                falta.add("logro " + n);
        decir(l, falta.isEmpty(), "las recetas y los logros del enjambre están completos " + falta);
        // lo que alimenta cada cosa
        falta.clear();
        Object[] que = { Items.IRON_INGOT, Materia.HIERRO, Items.RAW_COPPER, Materia.COBRE, Items.DIAMOND_ORE, Materia.DIAMANTE, Items.OAK_LOG, Materia.ORGANICO, Items.STONE, Materia.PIEDRA, Items.OBSIDIAN, Materia.OBSIDIANA, Items.ENDER_PEARL, Materia.ENDER, Items.SLIME_BALL,
                Materia.SLIME, Items.REDSTONE, Materia.REDSTONE, Items.COAL, Materia.CARBON, Items.BLAZE_ROD, Materia.FUEGO, Items.AMETHYST_SHARD, Materia.CRISTAL, Items.NETHERITE_SCRAP, Materia.NETHERITA, Items.GOLD_INGOT, Materia.ORO,
                com.voltaje.VoltajeItems.LINGOTE_ACERO.get(), Materia.ACERO, EnjambreBlocks.ALEACION.get().asItem(), Materia.ALEACION, Items.APPLE, Materia.ORGANICO, Items.IRON_CHESTPLATE, Materia.HIERRO };
        for (int i = 0; i < que.length; i += 2) {
            Alimento.Da d = Alimento.de(new ItemStack((net.minecraft.world.level.ItemLike) que[i]));
            if (d == null || d.materia() != que[i + 1])
                falta.add(que[i] + "=" + d);
        }
        decir(l, falta.isEmpty() && Alimento.de(Blocks.DIRT.defaultBlockState()).materia() == null, "cada cosa da su materia " + falta);
        // convertirse
        Evolucion.convertir(p, c);
        decir(l, c.ser == Cuerpo.ALIEN && !c.formado() && c.masa == Cuerpo.AL_NACER && golpe(l.damageSources().generic(), 20) == 0, "las nanites se juntan, y mientras no le hace daño nada");
        // el cráter
        int sinAire = 0;
        for (BlockPos q : BlockPos.betweenClosed(CRATER.offset(-10, 0, -10), CRATER.offset(10, 6, 10)))
            l.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
        for (BlockPos q : BlockPos.betweenClosed(CRATER.offset(-10, -6, -10), CRATER.offset(10, -1, 10)))
            if (l.getBlockState(q).getDestroySpeed(l, q) >= 0)
                l.setBlock(q, Blocks.STONE.defaultBlockState(), 2);
        Llegada.estrellar(l, CRATER, null);
        CapsulaBlockEntity capsula = null;
        int trozos = 0;
        for (BlockPos q : BlockPos.betweenClosed(CRATER.offset(-9, -6, -9), CRATER.offset(9, 4, 9))) {
            BlockState st = l.getBlockState(q);
            if (st.is(EnjambreBlocks.ALEACION.get()))
                trozos++;
            if (l.getBlockEntity(q) instanceof CapsulaBlockEntity b)
                capsula = b;
            if (!st.isAir() && q.getY() >= CRATER.getY() && q.distSqr(CRATER) < 16)
                sinAire++;
        }
        decir(l, capsula != null && trozos >= 5, "la cápsula se estrella, hace un cráter y deja trozos de la nave (" + trozos + ", encima " + sinAire + ")");
        if (capsula != null) {
            var e = l.getCapability(Capabilities.EnergyStorage.BLOCK, capsula.getBlockPos(), null);
            float m = capsula.masa;
            if (e != null)
                for (int i = 0; i < 20; i++) {
                    e.receiveEnergy(2_000, false);
                    capsula.tick();
                }
            decir(l, e != null && capsula.masa > m + 5, "con energía la cápsula fabrica masa (" + m + " a " + capsula.masa + ")");
            float mia = c.masa;
            capsula.usar(p, false);
            decir(l, c.masa > mia && capsula.masa < 30, "y se la da a quien la toca (" + mia + " a " + c.masa + ")");
        }
        reloj = 0;
        return 1;
    }

    static void tick(ServerLevel l) {
        if (reloj < 0)
            return;
        reloj++;
        p.tickCount++;
        CuerpoEventos.tick(p, c);
        switch (reloj) {
            case 80 -> {
                decir(l, c.formado() && p.getMaxHealth() == 8 && p.getTags().contains(CuerpoEventos.AIRE), "ya formado: un núcleo de cuatro corazones y sin necesidad de aire");
                c.masa = 90;
                float pasa = golpe(l.damageSources().generic(), 10);
                decir(l, pasa == 0 && Math.abs(c.masa - 60) < 0.01, "un golpe de 10 le quita 30 de masa y no llega al núcleo (" + c.masa + ")");
                c.masa = 9;
                pasa = golpe(l.damageSources().generic(), 10);
                decir(l, pasa == 7 && c.masa == 0, "sin masa, el golpe llega al núcleo (" + pasa + ")");
                c.masa = 60;
                decir(l, golpe(l.damageSources().drown(), 10) == 0 && golpe(l.damageSources().starve(), 10) == 0, "ni se ahoga ni pasa hambre");
            }
            case 82 -> {
                // el bloque que mira
                BlockPos q = CAMPO.offset(0, 1, 2);
                l.setBlockAndUpdate(q, Blocks.IRON_BLOCK.defaultBlockState());
                mirarA(campo(0, 0), q.getCenter());
                float m = c.masa;
                int t = absorber(q, 200);
                decir(l, l.getBlockState(q).isAir() && c.tiene(Materia.HIERRO) == 9 && c.masa > m + 20 && t > 10, "absorbe un bloque de hierro en " + t + " ticks y se queda el hierro (" + c.tiene(Materia.HIERRO) + ", masa " + c.masa + ")");
                // lo irrompible y lo que guarda cosas, no
                l.setBlockAndUpdate(q, Blocks.CHEST.defaultBlockState());
                t = absorber(q, 60);
                decir(l, t == 60 && l.getBlockState(q).is(Blocks.CHEST), "un cofre no se lo come");
                l.setBlockAndUpdate(q, Blocks.BEDROCK.defaultBlockState());
                t = absorber(q, 60);
                decir(l, t == 60 && l.getBlockState(q).is(Blocks.BEDROCK), "la piedra base tampoco");
                l.setBlockAndUpdate(q, Blocks.AIR.defaultBlockState());
            }
            case 84 -> {
                // lo de la mano y lo que hay tirado
                p.getInventory().setItem(p.getInventory().selected, new ItemStack(Items.DIAMOND, 3));
                Ordenes.cumplir(p, Ordenes.ABSORBER, 1);
            }
            case 124 -> {
                decir(l, p.getMainHandItem().isEmpty() && c.tiene(Materia.DIAMANTE) == 3, "se come tres diamantes de la mano (" + c.tiene(Materia.DIAMANTE) + ")");
                ItemStack s = new ItemStack(Items.DIAMOND_SWORD);
                s.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("Favorita"));
                p.getInventory().setItem(p.getInventory().selected, s);
            }
            case 150 -> {
                decir(l, p.getMainHandItem().is(Items.DIAMOND_SWORD), "pero no una espada con nombre");
                p.getInventory().clearContent();
                mirarA(campo(0, 0), campo(0, 2).add(0, 0.1, 0));
                ItemEntity e = new ItemEntity(l, campo(0, 2).x, Y, campo(0, 2).z, new ItemStack(Items.GOLD_INGOT, 2), 0, 0, 0);
                e.setPickUpDelay(32767);
                e.addTag("luna");
                e.addTag("feria");
                l.addFreshEntity(e);
            }
            case 185 -> {
                decir(l, c.tiene(Materia.ORO) == 2, "y dos lingotes de oro que había en el suelo (" + c.tiene(Materia.ORO) + ")");
                Ordenes.cumplir(p, Ordenes.ABSORBER, 0);
                // el árbol
                c.materias[Materia.ALEACION.ordinal()] = 2;
                c.materias[Materia.PIEDRA.ordinal()] = 20;
                Ordenes.cumplir(p, Ordenes.EVOLUCIONAR, Habilidad.VETA.ordinal());
                decir(l, c.nivel(Habilidad.VETA) == 0, "no se puede aprender Vetas sin la Garra");
                float max = c.max();
                Ordenes.cumplir(p, Ordenes.EVOLUCIONAR, Habilidad.DENSIDAD.ordinal());
                decir(l, c.nivel(Habilidad.DENSIDAD) == 1 && c.max() == max + 50 && c.tiene(Materia.PIEDRA) == 8 && c.tiene(Materia.ALEACION) == 1, "aprende Densidad: cabe más masa y se gasta lo que cuesta (" + max + " a " + c.max() + ")");
                Ordenes.cumplir(p, Ordenes.EVOLUCIONAR, Habilidad.DENSIDAD.ordinal());
                decir(l, c.nivel(Habilidad.DENSIDAD) == 1, "y el segundo nivel no, que no le llega");
                for (Habilidad h : List.of(Habilidad.GARRA, Habilidad.AREA, Habilidad.VETA, Habilidad.ARBOL, Habilidad.TUNEL, Habilidad.FILO, Habilidad.PINCHOS, Habilidad.TENTACULO, Habilidad.MARTILLO, Habilidad.VORACIDAD))
                    aprende(h, h == Habilidad.GARRA ? 3 : 1);
                CompoundTag t = c.guardar(false);
                Cuerpo otro = new Cuerpo();
                otro.leer(t);
                decir(l, otro.nivel(Habilidad.GARRA) == 3 && otro.ser == Cuerpo.ALIEN && otro.vistas == c.vistas && otro.nivel(Habilidad.MARTILLO) == 1, "se guarda y se lee entero (" + otro.nivel(Habilidad.GARRA) + ")");
            }
            case 190 -> modos(l);
            case 200 -> {
                c.masa = 100;
                c.ataque = Ataque.PINCHOS.ordinal();
                mirar(campo(0, -20), 180, 0);
                for (int i = 0; i < 4; i++)
                    fila.add(bicho(l, EntityType.HUSK, campo(0, -23 - i * 1.6)));
                Ordenes.cumplir(p, Ordenes.ATACAR, 0);
                decir(l, Math.abs(c.masa - 95) < 0.5 && c.enfria[0] > 0, "los pinchos gastan masa y tardan en volver (" + c.masa + ")");
            }
            case 225 -> {
                long n = fila.stream().filter(h -> h.getHealth() < h.getMaxHealth()).count();
                decir(l, n >= 3, "la fila de pinchos alcanza a los de delante (" + n + " de 4)");
                fila.forEach(net.minecraft.world.entity.Entity::discard);
                fila.clear();
                c.ataque = Ataque.TENTACULO.ordinal();
                mirar(campo(20, -20), 180, 0);
                Husk h = bicho(l, EntityType.HUSK, campo(20, -29));
                h.setNoAi(false);
                h.targetSelector.removeAllGoals(g -> true);
                h.goalSelector.removeAllGoals(g -> true);
                fila.add(h);
                Ordenes.cumplir(p, Ordenes.ATACAR, 0);
                decir(l, c.presa == h.getId(), "el tentáculo agarra a un zombi a nueve bloques");
            }
            case 250 -> {
                double d = fila.get(0).distanceTo(p);
                decir(l, d < 4.5 && c.presa >= 0, "y se lo trae (" + Math.round(d * 10) / 10.0 + " bloques)");
                mirar(campo(20, -20), 180, -25);
                Ordenes.cumplir(p, Ordenes.ATACAR, 0);
                antes = (float) fila.get(0).getZ();
                decir(l, c.presa < 0, "con otro clic lo suelta");
            }
            case 262 -> {
                double d = antes - fila.get(0).getZ();
                decir(l, d > 3, "y sale volando (" + Math.round(d * 10) / 10.0 + " bloques)");
                fila.forEach(net.minecraft.world.entity.Entity::discard);
                fila.clear();
                c.ataque = Ataque.MARTILLO.ordinal();
                mirar(campo(-20, -20), 180, 0);
                for (int i = -1; i <= 1; i++)
                    fila.add(bicho(l, EntityType.HUSK, campo(-20 + i * 1.5, -22.5)));
                Ordenes.cumplir(p, Ordenes.ATACAR, 0);
                decir(l, c.golpe > 0, "levanta el brazo martillo");
            }
            case 285 -> {
                long n = fila.stream().filter(h -> h.getHealth() < h.getMaxHealth() - 4).count();
                decir(l, n == 3 && c.golpe == 0 || n == 3 && c.golpe > Cuerpo.PEGA, "y aplasta a los tres de golpe (" + n + ")");
                fila.forEach(net.minecraft.world.entity.Entity::discard);
                // crecer y encoger
                c.masa = 5;
            }
            case 360 -> {
                double chico = p.getAttributeValue(Attributes.SCALE);
                decir(l, chico < 0.6, "con poca masa encoge (" + chico + ")");
                aprende(Habilidad.DENSIDAD, 5);
                c.masa = 500;
            }
            case 480 -> {
                double grande = p.getAttributeValue(Attributes.SCALE);
                decir(l, grande > 1.05, "y con mucha crece (" + grande + ")");
                // el rayo
                c.masa = 100;
                golpe(l.damageSources().lightningBolt(), 5);
                float duele = 100 - c.masa;
                aprende(Habilidad.CONDUCTOR, 1);
                c.masa = 100;
                golpe(l.damageSources().lightningBolt(), 5);
                decir(l, duele > 25 && c.masa > 105, "un rayo le duele el doble, hasta que aprende a beberse la electricidad (" + duele + ", " + c.masa + ")");
                Evolucion.humano(p, c);
                decir(l, p.getMaxHealth() == 20 && p.getAttributeValue(Attributes.SCALE) == 1 && !p.getTags().contains(CuerpoEventos.AIRE) && c.nivel(Habilidad.GARRA) == 3, "vuelve a ser humano y no olvida lo aprendido");
                reloj = -1;
                l.getEntitiesOfClass(Husk.class, new AABB(CAMPO).inflate(60), h -> h.getTags().contains("feria")).forEach(net.minecraft.world.entity.Entity::discard);
                decir(l, true, "la prueba del enjambre ha llegado al final");
                PruebaFormas.empezar(l);
            }
            default -> {
            }
        }
    }

    /** Un hueco de tres por tres, una veta, un árbol y un túnel. */
    private static void modos(ServerLevel l) {
        c.masa = 60;
        // un muro de piedra de 3 de fondo, con una veta de carbón
        for (BlockPos q : BlockPos.betweenClosed(CAMPO.offset(-3, 0, 4), CAMPO.offset(3, 4, 12)))
            l.setBlock(q, Blocks.STONE.defaultBlockState(), 2);
        BlockPos q = CAMPO.offset(0, 1, 4);
        mirarA(campo(0, 1.6), q.getCenter());
        Ordenes.cumplir(p, Ordenes.MODO, Devorar.AREA.ordinal());
        absorber(q, 300);
        int n = 0;
        for (BlockPos x : BlockPos.betweenClosed(q.offset(-1, -1, 0), q.offset(1, 1, 0)))
            n += l.getBlockState(x).isAir() ? 1 : 0;
        decir(l, n == 9, "el modo de área abre un hueco de tres por tres (" + n + ")");
        q = CAMPO.offset(0, 1, 5);
        mirarA(campo(0, 2.6), q.getCenter());
        Ordenes.cumplir(p, Ordenes.MODO, Devorar.TUNEL.ordinal());
        absorber(q, 900);
        n = 0;
        for (BlockPos x : BlockPos.betweenClosed(q.offset(-1, -1, 0), q.offset(1, 1, 6)))
            n += l.getBlockState(x).isAir() ? 1 : 0;
        decir(l, n == 63, "el túnel se come siete filas de golpe (" + n + ")");
        // la veta
        q = CAMPO.offset(-10, 1, 3);
        int[][] v = { { 0, 0, 0 }, { 1, 0, 0 }, { 1, 1, 0 }, { 0, 0, 1 }, { -1, 1, 1 } };
        for (BlockPos x : BlockPos.betweenClosed(q.offset(-2, -1, 0), q.offset(2, 2, 2)))
            l.setBlock(x, Blocks.STONE.defaultBlockState(), 2);
        for (int[] o : v)
            l.setBlock(q.offset(o[0], o[1], o[2]), Blocks.COAL_ORE.defaultBlockState(), 2);
        int habia = c.tiene(Materia.CARBON);
        mirarA(campo(-10, 0), q.getCenter());
        Ordenes.cumplir(p, Ordenes.MODO, Devorar.VETA.ordinal());
        absorber(q, 300);
        n = 0;
        for (int[] o : v)
            n += l.getBlockState(q.offset(o[0], o[1], o[2])).isAir() ? 1 : 0;
        decir(l, n == 5 && c.tiene(Materia.CARBON) == habia + 10 && l.getBlockState(q.above()).is(Blocks.STONE), "la veta entera y solo la veta (" + n + ", carbón " + (c.tiene(Materia.CARBON) - habia) + ")");
        // un árbol
        q = CAMPO.offset(10, 0, 3);
        for (int i = 0; i < 5; i++)
            l.setBlock(q.above(i), Blocks.OAK_LOG.defaultBlockState(), 2);
        for (BlockPos x : BlockPos.betweenClosed(q.offset(-2, 3, -2), q.offset(2, 5, 2)))
            if (l.getBlockState(x).isAir())
                l.setBlock(x, Blocks.OAK_LEAVES.defaultBlockState(), 2);
        mirarA(campo(10, 0), q.getCenter());
        Ordenes.cumplir(p, Ordenes.MODO, Devorar.ARBOL.ordinal());
        absorber(q, 600);
        n = 0;
        for (BlockPos x : BlockPos.betweenClosed(q.offset(-3, 0, -3), q.offset(3, 6, 3)))
            n += l.getBlockState(x).isAir() ? 0 : 1;
        decir(l, n == 0, "el árbol entero, con sus hojas (quedan " + n + ")");
        // con la mano saca los bloques, sin tragárselos
        q = CAMPO.offset(-10, 0, -4);
        l.setBlockAndUpdate(q, Blocks.DIAMOND_ORE.defaultBlockState());
        decir(l, p.hasCorrectToolForDrops(l.getBlockState(q), l, q), "con la Garra al nivel 3 se saca diamante con la mano");
        decir(l, Devorar.AREA.zona(l, CAMPO.below(), Direction.UP).size() == 9, "hacia abajo también son nueve");
        Ordenes.cumplir(p, Ordenes.MODO, 0);
    }
}

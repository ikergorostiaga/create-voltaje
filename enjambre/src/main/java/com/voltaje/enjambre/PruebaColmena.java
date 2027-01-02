package com.voltaje.enjambre;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.mojang.authlib.GameProfile;
import com.voltaje.enjambre.caza.Caza;
import com.voltaje.enjambre.caza.CazadorEntity;
import com.voltaje.enjambre.caza.RedEntity;
import com.voltaje.enjambre.colmena.Colmena;
import com.voltaje.enjambre.colmena.CorazonBlockEntity;
import com.voltaje.enjambre.colmena.ReinaEntity;
import com.voltaje.enjambre.colmena.RivalEntity;
import com.voltaje.enjambre.nido.NidoBlockEntity;
import com.voltaje.enjambre.ser.CriaEntity;
import com.voltaje.enjambre.ser.Crias;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.CuerpoEventos;
import com.voltaje.enjambre.ser.Evolucion;
import com.voltaje.enjambre.ser.Habilidad;
import com.voltaje.enjambre.ser.Materia;
import com.voltaje.enjambre.ser.Ordenes;
import com.voltaje.enjambre.ser.Piel;
import com.voltaje.enjambre.ser.Titan;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Las pruebas de la tercera entrega: las crías, el nido, los cazadores, la otra colmena y el titán. Empiezan cuando acaba {@link PruebaFormas}. */
final class PruebaColmena {

    private static final BlockPos CAMPO = new BlockPos(2400, -60, 1270), NIDO = CAMPO.offset(-14, 0, 14), OTRA = new BlockPos(2452, -60, 1318);
    private static int reloj = -1, redes = 0;
    private static String chivato = "";
    private static double bajada = 0;
    private static FakePlayer p;
    private static Cuerpo c;
    private static NidoBlockEntity nido;
    private static BlockPos corazon;
    private static ReinaEntity reina;
    private static LivingEntity malo;
    private static float antes, hierro;
    private static boolean calambrazo;

    private PruebaColmena() {
    }

    private static Vec3 campo(double x, double z) {
        return CAMPO.getBottomCenter().add(x, 0, z);
    }

    private static void mirar(Vec3 desde, float yaw) {
        p.moveTo(desde.x, desde.y, desde.z, yaw, 0);
        p.setYHeadRot(yaw);
        p.setOnGround(true);
    }

    private static void decir(ServerLevel l, boolean bien, String que) {
        PruebaEnjambre.decir(l, bien, que);
    }

    private static void aprende(Habilidad h, int n) {
        c.niveles[h.ordinal()] = n;
        c.avisar();
    }

    private static <T extends Entity> List<T> hay(ServerLevel l, Class<T> t) {
        return l.getEntitiesOfClass(t, new AABB(CAMPO).inflate(90), Entity::isAlive);
    }

    private static int objetos(ServerLevel l, Item i) {
        int n = 0;
        for (ItemEntity e : hay(l, ItemEntity.class))
            if (e.getItem().is(i))
                n += e.getItem().getCount();
        return n;
    }

    /** La masa que le quita un golpe. */
    private static float golpe(DamageSource s, float n) {
        c.masa = 200;
        var caja = new DamageContainer(s, n);
        var e = new LivingIncomingDamageEvent(p, caja);
        CuerpoEventos.alRecibir(e);
        if (!e.isCanceled()) {
            var d = new LivingDamageEvent.Pre(p, caja);
            d.setNewDamage(e.getAmount());
            CuerpoEventos.alDoler(d);
        }
        float quita = 200 - c.masa;
        c.masa = 200;
        return quita;
    }

    static void empezar(ServerLevel l) {
        p = FakePlayerFactory.get(l, new GameProfile(UUID.fromString("7d0e4c1a-5b6f-4f0a-8c1d-00000000a0e4"), "[Colmena]"));
        p.getInventory().clearContent();
        c = Cuerpo.de(p);
        c.leer(new Cuerpo().guardar(true));
        mirar(campo(0, 0), 0);
        Evolucion.convertir(p, c);
        c.forma = Cuerpo.FORMAR;
        for (Materia m : Materia.TODAS) {
            c.materias[m.ordinal()] = 200;
            c.vistas |= m.bit();
        }
        aprende(Habilidad.DENSIDAD, 5);
        aprende(Habilidad.GARRA, 4);
        c.masa = 200;
        redes = 0;
        calambrazo = false;
        bajada = 0;
        // las pruebas de antes dejan un cráter: se tapa
        for (BlockPos q : BlockPos.betweenClosed(CAMPO.offset(-9, -3, -9), CAMPO.offset(9, -1, 9)))
            if (l.getBlockState(q).isAir())
                l.setBlock(q, Blocks.DIRT.defaultBlockState(), 2);
        reloj = 0;
    }

    static void tick(ServerLevel l) {
        if (reloj < 0)
            return;
        reloj++;
        p.tickCount++;
        CuerpoEventos.tick(p, c);
        // las limpiezas de las otras pruebas no se llevan lo nuestro, y sin jugadores de verdad los cazadores no se van
        for (Mob m : hay(l, Mob.class))
            if (m instanceof CriaEntity || m instanceof CazadorEntity || m instanceof ReinaEntity) {
                m.addTag("luna");
                m.addTag("feria");
                m.setPersistenceRequired();
            }
        for (RedEntity r : hay(l, RedEntity.class))
            if (r.tickCount <= 1)
                redes++;
        if (reina != null && reloj > 1300)
            bajada = Math.max(bajada, reina.position().subtract(corazon.getBottomCenter()).horizontalDistance());
        switch (reloj) {
            case 5 -> criasNacen(l);
            case 100 -> {
                decir(l, !malo.isAlive() || malo.getHealth() < malo.getMaxHealth() - 5, "las crías luchan (" + malo.getHealth() + ")");
                malo.discard();
                for (int i = 0; i < 3; i++)
                    l.setBlock(CAMPO.offset(7, 0, i - 1), Blocks.IRON_ORE.defaultBlockState(), 3);
                hierro = c.tiene(Materia.HIERRO);
                c.masa = 100;
                Ordenes.cumplir(p, Ordenes.CRIA_TODAS, CriaEntity.MINAR);
            }
            case 380 -> {
                int quedan = 0;
                for (int i = 0; i < 3; i++)
                    if (l.getBlockState(CAMPO.offset(7, 0, i - 1)).is(Blocks.IRON_ORE))
                        quedan++;
                decir(l, quedan == 0 && c.tiene(Materia.HIERRO) > hierro && c.masa > 100, "minan la veta y traen lo que sacan (quedan " + quedan + ", hierro " + hierro + " a " + c.tiene(Materia.HIERRO) + ", masa " + c.masa + ")");
                Ordenes.cumplir(p, Ordenes.CRIA_TODAS, CriaEntity.RECOGER);
                // que no haya restos de otras pruebas
                l.getEntitiesOfClass(ItemEntity.class, new AABB(CAMPO).inflate(24)).forEach(Entity::discard);
                diamantes(l);
            }
            // otras pruebas barren los objetos de todo el mundo: se vuelven a tirar
            case 420, 460 -> diamantes(l);
            case 385, 400, 415, 440, 475 -> {
                // corto, que "say" no admite más de 256 letras
                chivato += " |" + objetos(l, Items.DIAMOND);
                for (CriaEntity x : Crias.de(p))
                    chivato += " " + x.trabajo() + (x.lleva().isEmpty() ? "-" : "+") + (x.nube() ? "n" : "") + Math.round(x.getX() - campo(0, 0).x) + "," + Math.round(x.getY() - CAMPO.getY()) + "," + Math.round(x.getZ() - campo(0, 0).z);
            }
            case 500 -> {
                decir(l, p.getInventory().countItem(Items.DIAMOND) >= 3 && p.getMainHandItem().isEmpty(), "recogen lo que hay por el suelo y se lo dan (" + p.getInventory().countItem(Items.DIAMOND) + chivato + ")");
                p.getInventory().clearContent();
                antes = c.masa = 100;
                Ordenes.cumplir(p, Ordenes.CRIA_TODAS, Crias.ADENTRO);
                decir(l, Crias.de(p).isEmpty() && c.masa > antes, "y vuelven adentro con su masa (" + c.masa + ")");
                nidoNace(l);
            }
            case 760 -> nidoCrece(l);
            case 830 -> nidoGrande(l);
            case 835 -> {
                // come hasta que le oyen
                mirar(campo(0, 0), 0);
                c.atencion = 99.5f;
                Caza.comer(p, c, 60);
                decir(l, c.atencion >= 100, "comer mucho llama la atención (" + c.atencion + ")");
            }
            case 860 -> {
                List<CazadorEntity> v = hay(l, CazadorEntity.class);
                decir(l, v.size() >= 3 && v.stream().anyMatch(x -> x.tipo() == CazadorEntity.CAPITAN) && v.stream().anyMatch(x -> x.tipo() == CazadorEntity.RIFLE) && c.atencion == 0 && c.tregua > 0, "caen cazadores del cielo (" + v.size() + ")");
                Caza.comer(p, c, 60);
                decir(l, c.atencion == 0, "y luego dejan una tregua");
            }
            case 1000 -> {
                List<CazadorEntity> v = hay(l, CazadorEntity.class);
                decir(l, !v.isEmpty() && v.stream().noneMatch(CazadorEntity::cae) && v.stream().allMatch(x -> x.getHealth() == x.getMaxHealth()), "aterrizan enteros");
                aprende(Habilidad.CRIAS, 1);
                Ordenes.cumplir(p, Ordenes.CRIA_HACER, 0);
                Ordenes.cumplir(p, Ordenes.CRIA_HACER, 0);
                malo = Crias.de(p).isEmpty() ? null : Crias.de(p).get(0);
                if (malo != null)
                    for (CazadorEntity x : v)
                        if (x.tipo() != CazadorEntity.CAPITAN)
                            x.setTarget(malo);
                // el capitán, a tiro de red
                for (CazadorEntity x : v)
                    if (x.tipo() == CazadorEntity.CAPITAN) {
                        x.moveTo(campo(0, 9));
                        x.setTarget(p);
                    }
            }
            case 1200 -> cazadoresMueren(l);
            case 1202 -> {
                // como si la hubiera encontrado desde el nido: se hace sola al acercarse
                Colmena.apuntar(l, OTRA);
                c.colmena = OTRA;
            }
            case 1225 -> colmena(l);
            case 1300 -> reinaSale(l);
            case 1480 -> reinaPelea(l);
            case 1500 -> reinaMuere(l);
            case 1525 -> titan(l);
            case 1575 -> titanPega(l);
            case 1605 -> {
                decir(l, malo.getHealth() < malo.getMaxHealth() - 15, "el puñetazo del titán hunde a cualquiera (" + malo.getHealth() + ")");
                malo.setHealth(malo.getMaxHealth());
                malo.moveTo(campo(4, 0));
                c.enfriaForma = 0;
                p.setShiftKeyDown(true);
                Ordenes.cumplir(p, Ordenes.ATACAR, 0);
                p.setShiftKeyDown(false);
                decir(l, malo.getHealth() < malo.getMaxHealth() - 5, "y el pisotón tira a todos los de alrededor (" + malo.getHealth() + ")");
                malo.discard();
                c.masa = 45.1f;
            }
            case 1655 -> {
                p.refreshDimensions();
                decir(l, !c.titan && p.getBbHeight() < 2.6, "sin masa vuelve a su tamaño (" + p.getBbHeight() + ")");
                Cuerpo otro = new Cuerpo();
                otro.leer(c.guardar(false));
                decir(l, otro.reina && otro.nivel(Habilidad.TITAN) == 1 && otro.hogar != null && otro.hogar.pos().equals(NIDO), "se guarda dónde está el nido y lo que dio la reina");
                l.setBlockAndUpdate(NIDO, Blocks.AIR.defaultBlockState());
            }
            case 1700 -> {
                decir(l, c.nido == 0 && c.hogar == null, "si le rompen el nido, se entera");
                Evolucion.humano(p, c);
                for (Mob m : hay(l, Mob.class))
                    if (m instanceof CriaEntity || m instanceof CazadorEntity || m instanceof ReinaEntity || m instanceof IronGolem && m.getTags().contains("colmena"))
                        m.discard();
                reloj = -1;
                PruebaEnjambre.acaba(l);
                decir(l, true, "la prueba de la colmena ha llegado al final");
            }
            default -> {
                if (reloj > 1000 && reloj < 1200 && malo != null && malo.getHealth() < malo.getMaxHealth() - 2)
                    calambrazo = true;
            }
        }
    }

    private static void diamantes(ServerLevel l) {
        ItemEntity d = new ItemEntity(l, CAMPO.getX() - 6.5, CAMPO.getY() + 0.2, CAMPO.getZ() + 3.5, new ItemStack(Items.DIAMOND, 3));
        d.setDeltaMovement(Vec3.ZERO);
        d.addTag("luna");
        d.addTag("feria");
        l.addFreshEntity(d);
    }

    private static void criasNacen(ServerLevel l) {
        Ordenes.cumplir(p, Ordenes.CRIA_HACER, 0);
        decir(l, Crias.de(p).isEmpty(), "sin aprenderlo no salen crías");
        aprende(Habilidad.CRIAS, 1);
        int cabe = Crias.tope(p, c);
        for (int i = 0; i < cabe + 2; i++)
            Ordenes.cumplir(p, Ordenes.CRIA_HACER, 0);
        decir(l, cabe > 0 && Crias.de(p).size() == cabe && c.masa < 200, "salen " + cabe + " crías de su masa, y ni una más (" + c.masa + ")");
        malo = PruebaEnjambre.bicho(l, EntityType.HUSK, campo(5, 5));
        Ordenes.cumplir(p, Ordenes.CRIA_TODAS, CriaEntity.LUCHAR);
    }

    private static void nidoNace(ServerLevel l) {
        l.setBlockAndUpdate(NIDO, EnjambreBlocks.NIDO.getDefaultState());
        nido = (NidoBlockEntity) l.getBlockEntity(NIDO);
        mirar(NIDO.getBottomCenter().add(3, 0, 0), 90);
        nido.usar(p, false);
        decir(l, nido.es(p) && c.nido == 1 && c.hogar != null && c.hogar.pos().equals(NIDO), "el nido arraiga y sabe de quién es");
        for (int i = 0; i < 30; i++)
            nido.getEnergyStorage().receiveEnergy(8_000, false);
        p.getInventory().add(new ItemStack(Items.RAW_IRON, 8));
        p.getInventory().add(new ItemStack(Items.DIRT, 8));
        nido.pedir(p, c, NidoBlockEntity.METER);
        decir(l, p.getInventory().countItem(Items.RAW_IRON) == 0 && p.getInventory().countItem(Items.DIRT) == 8 && nido.entra.getStackInSlot(0).getCount() == 8, "le mete el mineral, y la tierra no");
        antes = nido.masa;
    }

    private static void nidoCrece(ServerLevel l) {
        int lingotes = nido.sale.getStackInSlot(0).is(Items.IRON_INGOT) ? nido.sale.getStackInSlot(0).getCount() : 0, hechos = 8 - nido.entra.getStackInSlot(0).getCount();
        decir(l, hechos >= 2 && lingotes == hechos * 2, "de cada mineral saca dos lingotes (" + hechos + " y " + lingotes + ")");
        decir(l, nido.masa > antes + 20, "hace masa con la energía (" + antes + " a " + nido.masa + ")");
        nido.pedir(p, c, NidoBlockEntity.SACAR);
        decir(l, p.getInventory().countItem(Items.IRON_INGOT) == lingotes, "y los lingotes se cogen");
        c.masa = 50;
        nido.recargar(l, p);
        decir(l, c.masa > 50, "al lado del nido se recarga (" + c.masa + ")");
        nido.masa = 200;
        int acero = c.tiene(Materia.HIERRO);
        nido.pedir(p, c, NidoBlockEntity.SUBIR);
        decir(l, nido.nivel == 2 && c.nido == 2 && nido.masa < 100 && c.tiene(Materia.HIERRO) < acero, "el nido crece, y cuesta (" + nido.masa + ")");
        nido.masa = 100;
        malo = PruebaEnjambre.bicho(l, EntityType.HUSK, NIDO.getBottomCenter().add(-4, 0, 1));
        malo.setOnGround(true);
    }

    private static void nidoGrande(ServerLevel l) {
        decir(l, malo.getHealth() < malo.getMaxHealth(), "se defiende con pinchos (" + malo.getHealth() + ")");
        malo.discard();
        int manto = 0;
        for (BlockPos q : BlockPos.betweenClosed(NIDO.offset(-6, -1, -6), NIDO.offset(6, 1, 6)))
            if (l.getBlockState(q).is(EnjambreBlocks.MANTO.get()))
                manto++;
        decir(l, manto >= 2, "y se va extendiendo por el suelo (" + manto + ")");
        nido.masa = 400;
        nido.pedir(p, c, NidoBlockEntity.SUBIR);
        nido.pedir(p, c, NidoBlockEntity.BUSCAR);
        decir(l, nido.nivel == 3 && c.colmena != null && c.colmena.distSqr(NIDO) > 200 * 200, "el nido completo nota dónde está la otra colmena");
        c.colmena = null;
    }

    private static void cazadoresMueren(ServerLevel l) {
        List<CazadorEntity> v = hay(l, CazadorEntity.class);
        decir(l, calambrazo || malo != null && !malo.isAlive(), "los cazadores disparan y dan");
        decir(l, redes > 0, "y el capitán lanza la red (" + redes + ")");
        // lo que le hace a un enjambre la electricidad
        DamageSource s = Caza.electrico(l, null);
        Piel.poner(p, c, null);
        aprende(Habilidad.CONDUCTOR, 0);
        float sin = golpe(s, 10);
        aprende(Habilidad.PIEL, 1);
        Ordenes.cumplir(p, Ordenes.PIEL, Materia.COBRE.ordinal());
        float con = golpe(s, 10);
        decir(l, sin > 40 && con < sin * 0.4f && con > 0, "la electricidad duele de verdad, y la piel de cobre la para (" + sin + " y " + con + ")");
        Ordenes.cumplir(p, Ordenes.PIEL, -1);
        Caza.calambre(p, c, RedEntity.CALAMBRE);
        boolean quieto = c.calambre > 40;
        aprende(Habilidad.LIQUIDO, 1);
        Ordenes.cumplir(p, Ordenes.LIQUIDO, 0);
        CuerpoEventos.tick(p, c);
        decir(l, quieto && c.liquido && c.calambre == 0, "la red le deja clavado, y hecho un charco se escapa");
        Ordenes.cumplir(p, Ordenes.LIQUIDO, 0);
        // uno se va y los demás caen
        boolean primero = true;
        for (CazadorEntity x : v)
            if (primero && x.tipo() != CazadorEntity.CAPITAN) {
                x.marchar();
                primero = false;
            } else {
                x.invulnerableTime = 0;
                x.hurt(l.damageSources().playerAttack(p), 9999);
            }
        decir(l, v.stream().filter(x -> !x.isAlive()).count() == v.size() - 1 && objetos(l, EnjambreItems.MODULO.get()) > 0, "al caer, el capitán suelta su módulo (" + objetos(l, EnjambreItems.MODULO.get()) + ")");
        c.tregua = 0;
        c.atencion = 60;
        ItemStack m = new ItemStack(EnjambreItems.MODULO.get(), 2);
        p.setItemInHand(InteractionHand.MAIN_HAND, m);
        m.use(l, p, InteractionHand.MAIN_HAND);
        decir(l, c.atencion == 0 && c.tregua > 0 && m.getCount() == 1, "con el módulo se borra el rastro");
        p.getInventory().clearContent();
        Ordenes.cumplir(p, Ordenes.CRIA_TODAS, Crias.ADENTRO);
    }

    private static void colmena(ServerLevel l) {
        corazon = c.colmena;
        int costra = 0, vena = 0, cofres = 0;
        for (BlockPos q : BlockPos.betweenClosed(corazon.offset(-18, -6, -18), corazon.offset(18, 20, 18))) {
            var st = l.getBlockState(q);
            if (st.is(EnjambreBlocks.COSTRA.get()))
                costra++;
            else if (st.is(EnjambreBlocks.VENA.get()))
                vena++;
            else if (st.is(Blocks.BARREL))
                cofres++;
        }
        decir(l, costra > 1500 && vena > 100 && cofres > 0 && Colmena.viva(l, corazon) && l.getBlockState(corazon).is(EnjambreBlocks.CORAZON.get()), "crece la otra colmena (" + costra + " de costra, " + vena + " venas, " + cofres + " barriles)");
        if (l.getBlockEntity(corazon) instanceof CorazonBlockEntity be)
            be.despertar(p);
    }

    private static void reinaSale(ServerLevel l) {
        List<ReinaEntity> v = hay(l, ReinaEntity.class);
        reina = v.isEmpty() ? null : v.get(0);
        decir(l, v.size() == 1, "al tocar el corazón sale la reina");
        if (reina == null)
            return;
        IronGolem g = EntityType.IRON_GOLEM.create(l);
        g.moveTo(corazon.getBottomCenter().add(8, -2, 0));
        g.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(900);
        g.setHealth(900);
        g.addTag("luna");
        g.addTag("feria");
        g.addTag("colmena");
        l.addFreshEntity(g);
        malo = g;
        reina.setTarget(g);
        g.setTarget(reina);
    }

    private static void reinaPelea(ServerLevel l) {
        if (reina == null)
            return;
        decir(l, malo.getHealth() < 900 - 15, "la reina ataca (" + malo.getHealth() + ")");
        decir(l, bajada > 1.5, "y se baja de su trono (" + bajada + ")");
        reina.invulnerableTime = 0;
        reina.setHealth(reina.getMaxHealth() * 0.5f);
        float v = reina.getHealth();
        reina.atacar(ReinaEntity.NADA);
        reina.hurt(l.damageSources().generic(), 10);
        float uno = v - reina.getHealth();
        v = reina.getHealth();
        reina.invulnerableTime = 0;
        reina.hurt(l.damageSources().lightningBolt(), 10);
        decir(l, uno > 0 && v - reina.getHealth() > uno * 1.5f, "los rayos le duelen el doble (" + uno + " y " + (v - reina.getHealth()) + ")");
        RivalEntity.soltar(l, reina.position().add(2, 1, 0), corazon, malo);
    }

    private static void reinaMuere(ServerLevel l) {
        if (reina == null)
            return;
        decir(l, reina.fase() == 2, "con media vida cambia de forma de luchar (" + reina.fase() + ")");
        int crias = hay(l, RivalEntity.class).size();
        reina.hurt(l.damageSources().genericKill(), 99_999);
        decir(l, !reina.isAlive() && !Colmena.viva(l, corazon) && !l.getBlockState(corazon).getValue(com.voltaje.enjambre.colmena.CorazonBlock.LATE) && crias > 0 && hay(l, RivalEntity.class).isEmpty(), "al caer la reina se apaga la colmena y sus crías (" + crias + ")");
        decir(l, objetos(l, EnjambreItems.NUCLEO_REINA.get()) == 1, "y suelta su núcleo");
        for (ItemEntity e : new ArrayList<>(hay(l, ItemEntity.class)))
            if (e.getItem().is(EnjambreItems.NUCLEO_REINA.get()))
                e.discard();
        malo.discard();
    }

    private static void titan(ServerLevel l) {
        mirar(campo(0, 0), 0);
        c.calambre = 0;
        if (c.liquido)
            Ordenes.cumplir(p, Ordenes.LIQUIDO, 0);
        decir(l, !c.reina && !c.abierta(Habilidad.TITAN), "el titán no se aprende sin el núcleo de una reina");
        ItemStack n = new ItemStack(EnjambreItems.NUCLEO_REINA.get());
        p.setItemInHand(InteractionHand.MAIN_HAND, n);
        c.masa = 100;
        n.use(l, p, InteractionHand.MAIN_HAND);
        decir(l, c.reina && n.isEmpty() && c.abierta(Habilidad.TITAN) && c.masa > 200, "lo absorbe (" + c.masa + ")");
        p.getInventory().clearContent();
        aprende(Habilidad.TITAN, 1);
        c.masa = 100;
        Ordenes.cumplir(p, Ordenes.TITAN, 0);
        decir(l, !c.titan, "con poca masa no se puede");
        c.masa = c.max();
        Ordenes.cumplir(p, Ordenes.TITAN, 0);
    }

    private static void titanPega(ServerLevel l) {
        p.refreshDimensions();
        decir(l, c.titan && c.masa < c.max() && p.getBbHeight() > 5.5 && p.getScale() >= Titan.TALLA * 0.9f, "con masa de sobra se hace un titán (" + p.getBbHeight() + " de alto, " + c.masa + ")");
        malo = PruebaEnjambre.bicho(l, EntityType.HUSK, campo(0, 5));
        ((Mob) malo).getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(200);
        malo.setHealth(200);
        Ordenes.cumplir(p, Ordenes.ATACAR, 0);
    }
}

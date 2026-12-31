package com.voltaje.cromo.ciudad;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cromo.CromoItems;
import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.LogrosCromo;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.ciudad.Encargo.Tipo;
import com.voltaje.cromo.ciudad.Plano.Local;
import com.voltaje.cromo.ciudad.Plano.Manzana;
import com.voltaje.cromo.ciudad.Plano.Solar;
import com.voltaje.cromo.cuerpo.Calidad;
import com.voltaje.cromo.cuerpo.Implante;
import com.voltaje.cromo.gente.Calle;
import com.voltaje.cromo.gente.PandilleroEntity;
import com.voltaje.cromo.item.ImplanteItem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Los trabajos que dan las bandas: qué ofrecen, cómo va cada uno y lo que pagan. */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID)
public final class Encargos {

    /** Cada cuánto cambian las ofertas. */
    public static final long TANDA = 12_000;
    /** La marca que llevan los que forman parte del encargo de alguien. */
    private static final String MARCA = "VoltajeEncargo";
    private static final String[] BANDAS = { "los Neones", "los Oxidados" };

    private Encargos() {
    }

    // ------------------------------------------------------------------ las ofertas

    /** Las cinco de ahora, una de cada clase. Salen siempre las mismas hasta que cambia la tanda. */
    public static Encargo[] ofertas(ServerPlayer p) {
        Ficha f = Ficha.de(p);
        long tanda = p.level().getGameTime() / TANDA;
        if (f.tanda != tanda) {
            f.tanda = tanda;
            f.cogidas = 0;
        }
        RandomSource r = RandomSource.create(Plano.mezcla(p.getUUID().getMostSignificantBits(), tanda, 3, 1));
        List<Tipo> l = new ArrayList<>(List.of(Tipo.values()));
        net.minecraft.Util.shuffle(l, r);
        Encargo[] o = new Encargo[l.size()];
        int turno = r.nextInt(2);
        for (int i = 0; i < o.length; i++) {
            Encargo e = new Encargo();
            e.tipo = l.get(i);
            e.banda = (i + turno) % 2;
            int base = switch (e.tipo) {
                case ENTREGA -> 14 + r.nextInt(11);
                case ROBO -> 45 + r.nextInt(21);
                case ESCOLTA -> 30 + r.nextInt(16);
                case AJUSTE -> 32 + r.nextInt(19);
                case COCHE -> 35 + r.nextInt(21);
            };
            e.paga = Math.round(base * (1 + 0.12f * f.rango(e.banda)));
            e.fama = switch (e.tipo) {
                case ENTREGA -> 4;
                case ROBO -> 8;
                case ESCOLTA, COCHE -> 6;
                case AJUSTE -> 7;
            };
            o[i] = e;
        }
        return o;
    }

    /** Se lo manda al teléfono. */
    public static void pedir(ServerPlayer p) {
        Ficha f = Ficha.de(p);
        f.ofertas = ofertas(p);
        f.avisar(p);
    }

    public static void aceptar(ServerPlayer p, int n) {
        Ficha f = Ficha.de(p);
        Encargo[] o = ofertas(p);
        if (n < 0 || n >= o.length || f.encargo != null || (f.cogidas >> n & 1) != 0)
            return;
        if (empezar(p, o[n]))
            f.cogidas |= 1 << n;
        pedir(p);
    }

    /** Lo pone en marcha desde donde esté el jugador. */
    public static boolean empezar(ServerPlayer p, Encargo e) {
        ServerLevel level = p.serverLevel();
        Plano plano = Ciudad.plano(level);
        Ficha f = Ficha.de(p);
        if (plano == null) {
            decir(p, "Los encargos son en la ciudad: coge el taxi", ChatFormatting.GOLD);
            return false;
        }
        long ahora = level.getGameTime();
        RandomSource r = level.random;
        Manzana m;
        switch (e.tipo) {
            case ENTREGA -> {
                m = una(plano, p.position(), 110, 420, r, Manzana::conLocales);
                e.destino = m.puerta(r.nextInt(4));
                e.limite = ahora + 20 * (45 + (long) (lejos(p, e.destino) / 2.8));
                e.ahora = "Lleva el paquete a su dueño";
                CiudadItems.dar(p, CiudadItems.PAQUETE.asStack());
            }
            case ROBO -> {
                m = una(plano, p.position(), 40, 700, r, q -> q.solar() == Solar.SEDE);
                e.destino = m.caja();
                e.ahora = "Fuerza la caja fuerte de la sede";
            }
            case ESCOLTA -> {
                m = una(plano, p.position(), 60, 220, r, Manzana::conLocales);
                e.destino = m.puerta(r.nextInt(4));
                Manzana b = una(plano, Vec3.atCenterOf(e.destino), 190, 430, r, Manzana::conLocales);
                e.luego = b.puerta(r.nextInt(4));
                e.ahora = "Recoge al cliente";
            }
            case AJUSTE -> {
                m = una(plano, p.position(), 90, 380, r, q -> q.solar() == Solar.PLAZA || q.solar() == Solar.MERCADO || q.solar() == Solar.APARCAMIENTO);
                e.destino = m.solar() == Solar.PLAZA ? new BlockPos(m.sx() + 4, Ciudad.CALLE, m.sz() + 14) : new BlockPos(m.sx() + 10, Ciudad.CALLE, m.sz() + 10);
                e.ahora = "Ve a donde se han metido";
                e.cuenta = 4 + f.rango(e.banda) / 2 + r.nextInt(2);
            }
            case COCHE -> {
                m = una(plano, p.position(), 110, 360, r, Manzana::conLocales);
                e.destino = new BlockPos(m.sx() + 17, Ciudad.CALLE, m.z() + 9);
                Manzana g = plano.busca(e.destino.getX(), e.destino.getZ(), 90, 1200, q -> q.solar() == Solar.APARCAMIENTO);
                if (g == null)
                    return false;
                e.luego = g.centro();
                e.ahora = "Llévate el aerocoche marcado";
            }
        }
        e.fase = 0;
        f.encargo = e;
        sonar(p, CromoRegistro.SON_ENCARGO.get());
        decir(p, e.tipo.nombre + ": " + e.ahora, ChatFormatting.AQUA);
        return true;
    }

    /** Una manzana cualquiera a esa distancia que cumpla eso; si no sale por sorteo, la más cercana. */
    private static Manzana una(Plano plano, Vec3 de, int minimo, int maximo, RandomSource r, Predicate<Manzana> como) {
        for (int i = 0; i < 60; i++) {
            double a = r.nextDouble() * Mth.TWO_PI, d = minimo + r.nextDouble() * (maximo - minimo);
            Manzana m = plano.en(de.x + Math.cos(a) * d, de.z + Math.sin(a) * d);
            double q = m.centro().distToCenterSqr(de.x, m.centro().getY(), de.z);
            if (q >= (double) minimo * minimo && como.test(m))
                return m;
        }
        Manzana m = plano.busca(de.x, de.z, minimo, 2400, como);
        return m != null ? m : plano.manzana(0, 1);
    }

    // ------------------------------------------------------------------ cómo va

    @SubscribeEvent
    public static void cadaTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.tickCount % 10 != 5 || !p.isAlive())
            return;
        Ficha f = Ficha.de(p);
        Encargo e = f.encargo;
        if (e == null)
            return;
        ServerLevel level = p.serverLevel();
        if (e.limite > 0 && level.getGameTime() > e.limite) {
            fallar(p, "Se ha acabado el tiempo");
            return;
        }
        if (!Ciudad.es(level))
            return;
        double d = lejos(p, e.destino);
        boolean cerca = d < 44 && level.isPositionEntityTicking(e.destino);
        switch (e.tipo) {
            case ENTREGA -> {
                if (cerca)
                    cliente(p, e);
                // a medio camino, los de la otra banda quieren el paquete
                if (e.cuenta == 0 && e.limite - level.getGameTime() < 20 * (30 + (long) (d / 2.8)) + 200 && p.onGround() && !p.isPassenger() && d > 60) {
                    e.cuenta = 1;
                    if (level.random.nextInt(3) > 0)
                        emboscada(p, e, 2 + f.rango(e.banda) / 2, "¡Ese paquete es nuestro!");
                }
            }
            case ROBO -> {
                if (e.fase == 1 && f.buscado == 0) {
                    pasar(p, e, 2, bar(level, p, e.banda), "Entrega los datos en " + (e.banda == 0 ? "el Club Neón" : "el Bar Óxido"));
                } else if (e.fase == 2 && cerca)
                    cliente(p, e);
            }
            case ESCOLTA -> {
                if (e.fase == 0) {
                    if (cerca)
                        cliente(p, e);
                    return;
                }
                Entity x = e.quien == null ? null : level.getEntity(e.quien);
                if (x == null) {
                    // se ha quedado en un trozo de ciudad sin cargar: si pasa mucho rato, se va
                    if (++e.cuenta > 240)
                        fallar(p, "El cliente se ha cansado de esperarte");
                    return;
                }
                if (x.distanceToSqr(Vec3.atCenterOf(e.destino)) < 81 && d < 14) {
                    if (x.isPassenger())
                        x.stopRiding();
                    ((CiudadanoEntity) x).seguir(null);
                    x.getPersistentData().remove(MARCA);
                    ((CiudadanoEntity) x).irse();
                    acabar(p);
                    return;
                }
                // dos emboscadas por el camino, si va a pie
                double total = Math.sqrt(e.destino.distSqr(e.luego));
                if (e.fase < 3 && d < total * (e.fase == 1 ? 0.7 : 0.35) && !p.isPassenger()) {
                    e.fase++;
                    emboscada(p, e, 2 + f.rango(e.banda) / 2, "¡A por el del maletín!");
                }
            }
            case AJUSTE -> {
                if (e.fase == 0 && cerca) {
                    int n = 0;
                    for (int i = 0; i < e.cuenta; i++)
                        if (malo(level, e.destino, 1, 9, 1 - e.banda, i % 3, p, null) != null)
                            n++;
                    if (n == 0)
                        return;
                    e.cuenta = n;
                    e.fase = 1;
                    e.ahora = "Echa a " + BANDAS[1 - e.banda] + ": quedan " + n;
                    f.avisar(p);
                }
            }
            case COCHE -> {
                Entity x = e.quien == null ? null : level.getEntity(e.quien);
                if (e.fase == 0 && x == null && cerca) {
                    AerococheEntity c = CromoRegistro.AEROCOCHE.get().create(level);
                    c.aparcado(level.random.nextBoolean() ? AerococheEntity.DEPORTIVO : AerococheEntity.BERLINA, DyeColor.byId(level.random.nextInt(16)), true);
                    c.moveTo(e.destino.getX() + 0.5, e.destino.getY() + 0.1, e.destino.getZ() + 0.5, 90, 0);
                    c.getPersistentData().putUUID(MARCA, p.getUUID());
                    level.addFreshEntity(c);
                    e.quien = c.getUUID();
                    f.avisar(p);
                } else if (e.fase == 0 && x != null && p.getVehicle() == x) {
                    Busqueda.delito(p, 1, "Robo con encargo");
                    pasar(p, e, 1, e.luego, "Llévalo al garaje");
                } else if (e.fase == 1 && x != null && x.distanceToSqr(Vec3.atCenterOf(e.destino)) < 64) {
                    x.ejectPassengers();
                    x.discard();
                    level.playSound(null, e.destino, net.minecraft.sounds.SoundEvents.PISTON_CONTRACT, SoundSource.NEUTRAL, 1, 0.6f);
                    acabar(p);
                } else if (e.fase == 1 && x == null && d < 200 && ++e.cuenta > 40)
                    fallar(p, "El coche se ha perdido");
            }
        }
    }

    private static void pasar(ServerPlayer p, Encargo e, int fase, BlockPos destino, String texto) {
        e.fase = fase;
        e.destino = destino;
        e.ahora = texto;
        e.quien = fase == 1 && e.tipo == Tipo.COCHE || e.tipo == Tipo.ESCOLTA ? e.quien : null;
        sonar(p, CromoRegistro.SON_ENCARGO.get());
        decir(p, texto, ChatFormatting.AQUA);
        Ficha.de(p).avisar(p);
    }

    /** El bar de esa banda que pille más cerca. */
    private static BlockPos bar(ServerLevel level, ServerPlayer p, int banda) {
        BlockPos b = Ciudad.plano(level).local(p.getX(), p.getZ(), 0, 1500, banda == 0 ? Local.BAR_NEON : Local.BAR_OXIDO);
        return b == null ? Ciudad.PARADA : b;
    }

    /** El que espera en la puerta. */
    private static void cliente(ServerPlayer p, Encargo e) {
        ServerLevel level = p.serverLevel();
        if (e.quien != null && level.getEntity(e.quien) != null)
            return;
        CiudadanoEntity c = CromoRegistro.CIUDADANO.get().create(level);
        c.de(CiudadanoEntity.CLIENTE);
        c.moveTo(e.destino.getX() + 0.5, e.destino.getY(), e.destino.getZ() + 0.5, level.random.nextFloat() * 360, 0);
        c.setPersistenceRequired();
        c.getPersistentData().putUUID(MARCA, p.getUUID());
        level.addFreshEntity(c);
        e.quien = c.getUUID();
        Ficha.de(p).avisar(p);
    }

    /** Clic derecho en un cliente. Dice si era el suyo. */
    static boolean hablar(ServerPlayer p, CiudadanoEntity c) {
        Encargo e = Ficha.de(p).encargo;
        if (e == null || !c.getUUID().equals(e.quien))
            return false;
        switch (e.tipo) {
            case ENTREGA -> {
                if (!quitar(p, CiudadItems.PAQUETE.asStack())) {
                    c.decir(p, "¿Y mi paquete?");
                    return true;
                }
                c.decir(p, "Por fin. Yo no te he visto y tú a mí tampoco.");
                soltar(c);
                acabar(p);
            }
            case ROBO -> {
                if (!quitar(p, CiudadItems.CHIP_DATOS.asStack())) {
                    c.decir(p, "Sin los datos no hay trato.");
                    return true;
                }
                c.decir(p, "Esto vale una fortuna. Bien hecho.");
                soltar(c);
                acabar(p);
            }
            case ESCOLTA -> {
                if (e.fase == 0) {
                    c.decir(p, "¿Eres tú? Vamos, y no te separes de mí. Si tienes coche, mejor.");
                    c.seguir(p);
                    BlockPos a = e.destino;
                    e.cuenta = 0;
                    pasar(p, e, 1, e.luego, "Lleva al cliente a su destino");
                    e.luego = a;
                }
            }
            default -> {
            }
        }
        return true;
    }

    private static void soltar(CiudadanoEntity c) {
        c.getPersistentData().remove(MARCA);
        c.irse();
    }

    private static boolean quitar(Player p, ItemStack que) {
        return p.getInventory().clearOrCountMatchingItems(s -> s.is(que.getItem()), 1, p.inventoryMenu.getCraftSlots()) > 0;
    }

    /** Ha empezado a forzar una caja fuerte. */
    public static void alarma(ServerPlayer p, BlockPos caja) {
        Encargo e = Ficha.de(p).encargo;
        if (e != null && e.tipo == Tipo.ROBO && e.fase == 0)
            decir(p, "¡La alarma! Aguanta diez segundos y sal corriendo", ChatFormatting.YELLOW);
    }

    /** La ha abierto. */
    public static void caja(ServerPlayer p, BlockPos caja) {
        Encargo e = Ficha.de(p).encargo;
        if (e == null || e.tipo != Tipo.ROBO || e.fase != 0)
            return;
        CiudadItems.dar(p, CiudadItems.CHIP_DATOS.asStack());
        pasar(p, e, 1, bar(p.serverLevel(), p, e.banda), "Despista a la policía");
    }

    // ------------------------------------------------------------------ los malos

    @Nullable
    private static PandilleroEntity malo(ServerLevel level, BlockPos sitio, int minimo, int maximo, int banda, int clase, ServerPlayer p, @Nullable LivingEntity aPor) {
        PandilleroEntity x = CromoRegistro.PANDILLERO.get().create(level);
        x.de(banda, clase);
        BlockPos s = null;
        // en la calle, no en un tejado
        for (int i = 0; i < 12 && (s == null || Math.abs(s.getY() - sitio.getY()) > 3); i++)
            s = Calle.sitio(level, sitio, minimo, maximo, x);
        if (s == null || Math.abs(s.getY() - sitio.getY()) > 3)
            return null;
        x.provocado();
        if (aPor == null) {
            x.setPersistenceRequired();
            x.getPersistentData().putUUID(MARCA, p.getUUID());
        } else
            x.setTarget(aPor);
        level.addFreshEntity(x);
        return x;
    }

    private static void emboscada(ServerPlayer p, Encargo e, int cuantos, String grito) {
        ServerLevel level = p.serverLevel();
        int n = 0;
        for (int i = 0; i < cuantos; i++) {
            Entity x = e.quien == null ? null : level.getEntity(e.quien);
            LivingEntity aPor = e.tipo == Tipo.ESCOLTA && i % 2 == 1 && x instanceof LivingEntity v ? v : p;
            if (malo(level, p.blockPosition(), 9, 20, 1 - e.banda, i % 3, p, aPor) != null)
                n++;
        }
        if (n > 0) {
            p.sendSystemMessage(Component.literal("«" + grito + "»").withStyle(e.banda == 0 ? ChatFormatting.GOLD : ChatFormatting.LIGHT_PURPLE));
            sonar(p, CromoRegistro.SON_EMBOSCADA.get());
        }
    }

    @SubscribeEvent
    public static void alMorir(LivingDeathEvent event) {
        LivingEntity x = event.getEntity();
        if (!(x.level() instanceof ServerLevel level) || !x.getPersistentData().hasUUID(MARCA))
            return;
        ServerPlayer p = level.getServer().getPlayerList().getPlayer(x.getPersistentData().getUUID(MARCA));
        Encargo e = p == null ? null : Ficha.de(p).encargo;
        if (e == null)
            return;
        if (e.tipo == Tipo.AJUSTE && e.fase == 1 && x instanceof PandilleroEntity) {
            if (--e.cuenta <= 0)
                acabar(p);
            else {
                e.ahora = "Echa a " + BANDAS[1 - e.banda] + ": quedan " + e.cuenta;
                Ficha.de(p).avisar(p);
            }
        } else if (x.getUUID().equals(e.quien) && x instanceof CiudadanoEntity)
            fallar(p, "El cliente ha muerto");
    }

    static void haMuerto(ServerPlayer p) {
        if (Ficha.de(p).encargo != null)
            fallar(p, "Has caído con el encargo a medias");
    }

    /** El coche de un encargo ha reventado. */
    static void roto(AerococheEntity c) {
        if (c.level() instanceof ServerLevel level && c.getPersistentData().hasUUID(MARCA)) {
            ServerPlayer p = level.getServer().getPlayerList().getPlayer(c.getPersistentData().getUUID(MARCA));
            Encargo e = p == null ? null : Ficha.de(p).encargo;
            if (e != null && c.getUUID().equals(e.quien))
                fallar(p, "Te has cargado el coche");
        }
    }

    // ------------------------------------------------------------------ el final

    public static void acabar(ServerPlayer p) {
        Ficha f = Ficha.de(p);
        Encargo e = f.encargo;
        if (e == null)
            return;
        f.encargo = null;
        f.hechos++;
        int extra = e.limite > 0 ? (int) Math.max(0, (e.limite - p.level().getGameTime()) / 200) : 0;
        CiudadItems.dar(p, CiudadItems.CREDITO.get(), e.paga + Math.min(12, extra));
        f.fama[e.banda] += e.fama;
        // a los otros no les hace gracia
        f.fama[1 - e.banda] -= e.tipo == Tipo.AJUSTE ? 3 : 1;
        sonar(p, CromoRegistro.SON_ENCARGO_HECHO.get());
        p.sendSystemMessage(Component.literal("✔ " + e.tipo.nombre + " ").withStyle(ChatFormatting.GREEN)
                .append(Component.literal("+" + (e.paga + Math.min(12, extra)) + " créditos").withStyle(ChatFormatting.GOLD))
                .append(Component.literal(extra > 0 ? " (con propina por llegar pronto)" : "").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(", +" + e.fama + " de fama con " + BANDAS[e.banda]).withStyle(ChatFormatting.AQUA)));
        LogrosCromo.dar(p, "encargo");
        if (e.tipo == Tipo.ROBO)
            LogrosCromo.dar(p, "robo");
        if (f.hechos >= 10)
            LogrosCromo.dar(p, "diez_encargos");
        rangos(p, f, e.banda);
        f.ofertas = ofertas(p);
        f.avisar(p);
    }

    public static void fallar(ServerPlayer p, String por) {
        Ficha f = Ficha.de(p);
        Encargo e = f.encargo;
        if (e == null)
            return;
        f.encargo = null;
        f.fama[e.banda] -= 1;
        if (e.tipo == Tipo.ENTREGA)
            quitar(p, CiudadItems.PAQUETE.asStack());
        p.sendSystemMessage(Component.literal("✘ " + e.tipo.nombre + ": " + por).withStyle(ChatFormatting.RED));
        sonar(p, CromoRegistro.SON_HACKEO_FALLO.get());
        // lo que quede por ahí deja de ser suyo
        if (e.quien != null && p.serverLevel().getEntity(e.quien) instanceof CiudadanoEntity c && c.isAlive()) {
            c.seguir(null);
            soltar(c);
        }
        f.avisar(p);
    }

    /** Cada rango nuevo trae un regalo, una sola vez. */
    static void rangos(ServerPlayer p, Ficha f, int banda) {
        int r = f.rango(banda);
        while (f.cobrado[banda] < r) {
            int n = ++f.cobrado[banda];
            ItemStack[] regalo = switch (n) {
                case 1 -> new ItemStack[] { CiudadItems.CREDITO.asStack(20), CromoItems.CONTACTO.asStack() };
                case 2 -> new ItemStack[] { CiudadItems.CREDITO.asStack(30), banda == 0 ? CromoItems.KATANA.asStack() : CromoItems.pistolaLlena() };
                case 3 -> new ItemStack[] { CiudadItems.CREDITO.asStack(50), ImplanteItem.con(banda == 0 ? Implante.CUCHILLAS_MANTIS : Implante.BRAZOS_GORILA, Calidad.RARO) };
                case 4 -> new ItemStack[] { CiudadItems.CREDITO.asStack(64), CromoItems.motoLlena() };
                default -> new ItemStack[] { CiudadItems.coche(AerococheEntity.DEPORTIVO, banda == 0 ? DyeColor.MAGENTA : DyeColor.ORANGE, AerococheEntity.CAPACIDAD),
                        ImplanteItem.con(banda == 0 ? Implante.CUBIERTA_HACKEO : Implante.LANZAMISILES, Calidad.LEGENDARIO) };
            };
            p.sendSystemMessage(Component.literal("Para " + BANDAS[banda] + " ya eres: " + Ficha.NOMBRES[n] + ". Te mandan un regalo").withStyle(ChatFormatting.LIGHT_PURPLE));
            for (ItemStack s : regalo)
                CiudadItems.dar(p, s);
            if (n >= 3)
                LogrosCromo.dar(p, "de_los_nuestros");
            if (n == 5)
                LogrosCromo.dar(p, "leyenda");
        }
    }

    private static double lejos(Player p, BlockPos b) {
        return Math.sqrt(b.distToCenterSqr(p.getX(), b.getY() + 0.5, p.getZ()));
    }

    private static void decir(ServerPlayer p, String t, ChatFormatting c) {
        p.displayClientMessage(Component.literal(t).withStyle(c), true);
    }

    private static void sonar(ServerPlayer p, SoundEvent s) {
        p.playNotifySound(s, SoundSource.PLAYERS, 0.8f, 1);
    }

    /** Para el código que solo tiene el número de alguien. */
    static boolean esDe(Entity x, UUID de) {
        return x.getPersistentData().hasUUID(MARCA) && x.getPersistentData().getUUID(MARCA).equals(de);
    }
}

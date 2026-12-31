package com.voltaje.cromo.ciudad;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.ciudad.Encargo.Tipo;
import com.voltaje.cromo.ciudad.Plano.Barrio;
import com.voltaje.cromo.ciudad.Plano.Local;
import com.voltaje.cromo.ciudad.Plano.Manzana;
import com.voltaje.cromo.ciudad.Plano.Solar;
import com.voltaje.cromo.ciudad.bloque.AnuncioBlockEntity;
import com.voltaje.cromo.gente.CirujanoEntity;
import com.voltaje.cromo.gente.PandilleroEntity;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Las órdenes de prueba de la ciudad: /voltaje_cromo ciudad ... */
public final class PruebaCiudad {

    /** Las manzanas que se están mirando: una de cada local, de cada solar y de cada barrio. */
    private static final Set<Manzana> MIRADAS = new LinkedHashSet<>();

    private PruebaCiudad() {
    }

    public static LiteralArgumentBuilder<CommandSourceStack> ordenes() {
        return Commands.literal("ciudad")
                .then(Commands.literal("plano").executes(c -> decir(c, "El plano", plano(mundo(c)))))
                .then(Commands.literal("preparar").executes(c -> preparar(mundo(c))))
                .then(Commands.literal("mirar").executes(c -> decir(c, "Los edificios", mirar(mundo(c)))))
                .then(Commands.literal("soltar").executes(c -> soltar(mundo(c))))
                .then(Commands.literal("probar").executes(c -> decir(c, "La vida en la ciudad", probar(mundo(c)))))
                .then(Commands.literal("cuenta").then(quien().executes(c -> {
                    if (Ciudad.es(jugador(c).level()))
                        LogUtils.getLogger().info("CUENTA {}", Vida.cuenta(jugador(c).serverLevel(), jugador(c)));
                    return 1;
                })))
                .then(Commands.literal("estado").then(quien().executes(c -> estado(jugador(c)))))
                .then(Commands.literal("estrellas").then(quien().executes(c -> Ficha.de(jugador(c)).buscado)
                        .then(Commands.argument("n", IntegerArgumentType.integer(0, 5)).executes(c -> {
                            Busqueda.limpiar(jugador(c), "Sin estrellas");
                            Busqueda.delito(jugador(c), IntegerArgumentType.getInteger(c, "n"), "Prueba");
                            return Ficha.de(jugador(c)).buscado;
                        }))))
                .then(Commands.literal("fama").then(quien().then(Commands.argument("banda", IntegerArgumentType.integer(0, 1)).then(Commands.argument("n", IntegerArgumentType.integer(-100, 1000)).executes(c -> {
                    Ficha f = Ficha.de(jugador(c));
                    int b = IntegerArgumentType.getInteger(c, "banda");
                    f.fama[b] = IntegerArgumentType.getInteger(c, "n");
                    Encargos.rangos(jugador(c), f, b);
                    f.avisar(jugador(c));
                    return f.rango(b);
                })))))
                .then(Commands.literal("taxi").then(quien().then(Commands.argument("sitio", IntegerArgumentType.integer(0, 11)).executes(c -> {
                    Viaje.pedir(jugador(c), IntegerArgumentType.getInteger(c, "sitio"));
                    return 1;
                }))))
                .then(Commands.literal("encargo").then(quien().then(Commands.argument("tipo", StringArgumentType.word()).then(Commands.argument("banda", IntegerArgumentType.integer(0, 1)).executes(c -> {
                    Encargo e = encargo(Tipo.valueOf(StringArgumentType.getString(c, "tipo").toUpperCase(Locale.ROOT)), IntegerArgumentType.getInteger(c, "banda"));
                    Ficha.de(jugador(c)).encargo = null;
                    boolean si = Encargos.empezar(jugador(c), e);
                    Encargos.pedir(jugador(c));
                    return si ? 1 : 0;
                })))))
                // lo lleva al sitio del encargo
                .then(Commands.literal("traer").then(quien().executes(c -> {
                    ServerPlayer p = jugador(c);
                    Encargo e = Ficha.de(p).encargo;
                    if (e == null)
                        return 0;
                    Entity x = e.quien == null ? null : p.serverLevel().getEntity(e.quien);
                    Vec3 a = x != null ? x.position().add(1.5, 0, 0.5) : Vec3.atBottomCenterOf(e.destino).add(e.tipo == Tipo.COCHE && e.fase == 0 ? 3 : 1, 0, e.tipo == Tipo.ROBO && e.fase == 0 ? -2 : 0);
                    p.teleportTo(p.serverLevel(), a.x, a.y, a.z, p.getYRot(), p.getXRot());
                    return 1;
                })))
                // clic derecho en quien lo espera, o en el coche del tráfico que tenga más cerca
                .then(Commands.literal("hablar").then(quien().executes(c -> {
                    ServerPlayer p = jugador(c);
                    Encargo e = Ficha.de(p).encargo;
                    Entity x = e == null || e.quien == null ? null : p.serverLevel().getEntity(e.quien);
                    return x != null && p.interactOn(x, InteractionHand.MAIN_HAND).consumesAction() ? 1 : 0;
                })))
                .then(Commands.literal("robar").then(quien().executes(c -> {
                    ServerPlayer p = jugador(c);
                    AerococheEntity x = null;
                    for (AerococheEntity q : p.serverLevel().getEntitiesOfClass(AerococheEntity.class, p.getBoundingBox().inflate(200), q -> q.modo() == AerococheEntity.TRAFICO))
                        if (x == null || q.distanceToSqr(p) < x.distanceToSqr(p))
                            x = q;
                    if (x == null)
                        return 0;
                    x.setDeltaMovement(Vec3.ZERO);
                    x.golpe(1);
                    p.interactOn(x, InteractionHand.MAIN_HAND);
                    return p.getVehicle() == x && x.modo() == AerococheEntity.LIBRE ? 1 : 0;
                })))
                // lo mismo que traer, pero montado en lo que lleve y con el cliente al lado
                .then(Commands.literal("llevar").then(quien().executes(c -> {
                    ServerPlayer p = jugador(c);
                    Encargo e = Ficha.de(p).encargo;
                    if (e == null)
                        return 0;
                    Vec3 a = Vec3.atBottomCenterOf(e.destino);
                    Entity x = e.quien == null ? null : p.serverLevel().getEntity(e.quien);
                    if (p.getVehicle() != null)
                        p.getVehicle().teleportTo(a.x, a.y + 0.2, a.z);
                    else {
                        p.teleportTo(p.serverLevel(), a.x + 1, a.y, a.z, p.getYRot(), p.getXRot());
                        if (x != null)
                            x.teleportTo(a.x, a.y, a.z);
                    }
                    return 1;
                })))
                // coloca a alguien delante de lo que se quiera ver: u a la derecha, v hacia dentro
                .then(Commands.literal("ir").then(quien().then(Commands.argument("sitio", StringArgumentType.word()).then(num("u").then(num("y").then(num("v").then(num("yaw").then(num("pitch").executes(PruebaCiudad::ir)))))))));
    }

    private static com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack, net.minecraft.commands.arguments.selector.EntitySelector> quien() {
        return Commands.argument("quien", EntityArgument.player());
    }

    private static com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack, Double> num(String n) {
        return Commands.argument(n, DoubleArgumentType.doubleArg());
    }

    private static ServerPlayer jugador(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        return EntityArgument.getPlayer(c, "quien");
    }

    private static ServerLevel mundo(CommandContext<CommandSourceStack> c) {
        return c.getSource().getServer().getLevel(Ciudad.MUNDO);
    }

    private static int decir(CommandContext<CommandSourceStack> c, String que, List<String> fallos) {
        if (!fallos.isEmpty())
            LogUtils.getLogger().warn("{}: {}", que, fallos);
        c.getSource().sendSuccess(() -> Component.literal(que + ": " + (fallos.isEmpty() ? "todo bien" : String.join("; ", fallos))), true);
        return fallos.size();
    }

    // ------------------------------------------------------------------ el plano

    /** Que haya de todo, y no muy lejos del principio. */
    private static List<String> plano(ServerLevel level) {
        List<String> fallos = new ArrayList<>();
        Plano p = Ciudad.plano(level);
        if (p == null)
            return List.of("el mundo no es la ciudad");
        BlockPos o = Ciudad.PARADA;
        for (Local l : Local.values()) {
            BlockPos b = p.local(o.getX(), o.getZ(), 0, 1000, l);
            if (b == null)
                fallos.add("no hay " + l + " a menos de 1000 bloques");
        }
        Map<Solar, Integer> cuantos = new EnumMap<>(Solar.class);
        Map<Barrio, Integer> barrios = new EnumMap<>(Barrio.class);
        for (int i = -20; i <= 20; i++)
            for (int j = -20; j <= 20; j++) {
                Manzana m = p.manzana(i, j);
                cuantos.merge(m.solar(), 1, Integer::sum);
                barrios.merge(m.barrio(), 1, Integer::sum);
                if (!m.equals(p.manzana(i, j)))
                    fallos.add("la manzana " + i + " " + j + " cambia");
            }
        for (Solar s : Solar.values())
            if (cuantos.getOrDefault(s, 0) < 20)
                fallos.add("casi no hay " + s);
        for (Barrio b : Barrio.values()) {
            if (barrios.getOrDefault(b, 0) < 120)
                fallos.add("casi no hay " + b);
            if (p.busca(o.getX(), o.getZ(), 0, 1200, q -> q.barrio() == b) == null)
                fallos.add("no hay " + b + " cerca");
        }
        LogUtils.getLogger().info("PLANO solares {} barrios {}", cuantos, barrios);
        return fallos;
    }

    private static void apuntar(Plano p, Predicate<Manzana> como) {
        for (Manzana m : MIRADAS)
            if (como.test(m))
                return;
        Manzana m = p.busca(Ciudad.PARADA.getX(), Ciudad.PARADA.getZ(), 0, 2000, como);
        if (m != null)
            MIRADAS.add(m);
    }

    /** Deja cargadas las manzanas que se van a mirar. Devuelve cuántas son. */
    private static int preparar(ServerLevel level) {
        Plano p = Ciudad.plano(level);
        MIRADAS.clear();
        for (Solar s : Solar.values())
            apuntar(p, m -> m.solar() == s);
        for (Local l : Local.values())
            apuntar(p, m -> {
                if (m.conLocales())
                    for (int n = 0; n < 4; n++)
                        if (m.local(n) == l)
                            return true;
                return false;
            });
        for (Barrio b : Barrio.values())
            for (Solar s : new Solar[] { Solar.TORRE, Solar.PAR, Solar.CUATRO })
                if (b != Barrio.CENTRO || s != Solar.CUATRO)
                    apuntar(p, m -> m.barrio() == b && m.solar() == s);
        for (int e = 0; e < 8; e++) {
            int estilo = e;
            apuntar(p, m -> m.estilo() == estilo && m.solar() == Solar.TORRE);
        }
        long t = System.nanoTime();
        int n = 0;
        // cuatro chunks nuevos, para ver lo que cuesta cada uno
        for (int k = 0; k < 4; k++)
            level.getChunk(200 + k, 200);
        LogUtils.getLogger().info("PLANO {} ms por cada chunk nuevo, con los de alrededor", (System.nanoTime() - t) / 4_000_000);
        for (Manzana m : MIRADAS) {
            forzar(level, m, true);
            n++;
        }
        return n;
    }

    private static void forzar(ServerLevel level, Manzana m, boolean si) {
        for (int x = m.x() >> 4; x <= m.x() + Plano.MANZANA + Plano.CALLE >> 4; x++)
            for (int z = m.z() >> 4; z <= m.z() + Plano.MANZANA + Plano.CALLE >> 4; z++)
                level.setChunkForced(x, z, si);
    }

    private static int soltar(ServerLevel level) {
        for (Manzana m : MIRADAS)
            forzar(level, m, false);
        int n = MIRADAS.size();
        MIRADAS.clear();
        return n;
    }

    // ------------------------------------------------------------------ los edificios

    private static int oficio(Local l) {
        return switch (l) {
            case FIDEOS -> CiudadanoEntity.FIDEOS;
            case ARMERIA -> CiudadanoEntity.ARMERIA;
            case ELECTRONICA -> CiudadanoEntity.ELECTRONICA;
            case BAR_NEON -> CiudadanoEntity.JEFE_NEON;
            case BAR_OXIDO -> CiudadanoEntity.JEFE_OXIDO;
            case TIENDA -> CiudadanoEntity.TIENDA;
            case CONCESIONARIO -> CiudadanoEntity.CONCESIONARIO;
            case EMPENOS -> CiudadanoEntity.EMPENOS;
            case CLINICA, RECREATIVOS -> -1;
        };
    }

    private static List<String> mirar(ServerLevel level) {
        List<String> fallos = new ArrayList<>();
        for (Manzana m : MIRADAS) {
            String donde = m.barrio() + " " + m.solar() + " (" + m.sx() + " " + m.sz() + ")";
            AABB todo = new AABB(m.x(), 1, m.z(), m.x() + Plano.MANZANA + Plano.CALLE, 255, m.z() + Plano.MANZANA + Plano.CALLE);
            if (level.getBlockState(new BlockPos(m.x() + 7, Plano.SUELO, m.z() + 7)).isAir())
                fallos.add(donde + ": no hay calle");
            if (m.conLocales())
                for (int n = 0; n < 4; n++) {
                    Local l = m.local(n);
                    BlockPos b = m.puerta(n);
                    if (!libre(level, b) || level.getBlockState(b.below()).isAir())
                        fallos.add(donde + ": la acera de " + l + " está tapada");
                    boolean rotulo = false;
                    for (BlockPos q : BlockPos.betweenClosed(b.offset(-3, 2, -2), b.offset(3, 7, 3)))
                        rotulo |= level.getBlockEntity(q) instanceof AnuncioBlockEntity a && a.cual() == 16 + l.ordinal();
                    if (!rotulo)
                        fallos.add(donde + ": falta el rótulo de " + l);
                    AABB dentro = new AABB(b).inflate(6, 1, 0).expandTowards(0, 3, n < 2 ? 13 : -13);
                    int que = oficio(l);
                    List<? extends Entity> dueno = l == Local.CLINICA ? level.getEntitiesOfClass(CirujanoEntity.class, dentro)
                            : level.getEntitiesOfClass(CiudadanoEntity.class, dentro, x -> que < 0 || x.oficio() == que);
                    if (dueno.isEmpty())
                        fallos.add(donde + ": " + l + " no tiene a nadie");
                    else if (!llega(level, m, b, dueno.getFirst().blockPosition(), 4))
                        fallos.add(donde + ": no se llega al mostrador de " + l);
                    if (l == Local.CONCESIONARIO && level.getEntitiesOfClass(AerococheEntity.class, dentro, x -> x.modo() == AerococheEntity.EXPUESTO).isEmpty())
                        fallos.add(donde + ": el concesionario no tiene coche");
                    if ((l == Local.BAR_NEON || l == Local.BAR_OXIDO) && level.getEntitiesOfClass(PandilleroEntity.class, dentro.inflate(12, 0, 12)).isEmpty())
                        fallos.add(donde + ": el bar está vacío");
                }
            if (m.solar() == Solar.SEDE) {
                BlockPos calle = new BlockPos(m.sx() + 17, Ciudad.CALLE, m.sz() - 3);
                if (!level.getBlockState(m.caja()).is(CiudadBlocks.CAJA.get()))
                    fallos.add(donde + ": no hay caja fuerte");
                else if (!llega(level, m, calle, m.caja(), 2))
                    fallos.add(donde + ": no se llega a la caja fuerte");
                if (level.getEntitiesOfClass(AgenteEntity.class, todo, a -> a.clase() == AgenteEntity.GUARDIA).size() < 4)
                    fallos.add(donde + ": faltan guardias");
            }
            if (m.solar() == Solar.APARCAMIENTO && level.getEntitiesOfClass(AerococheEntity.class, todo).isEmpty())
                fallos.add(donde + ": no hay ningún coche aparcado");
            if (m.solar() == Solar.MERCADO && level.getEntitiesOfClass(CiudadanoEntity.class, todo).isEmpty())
                fallos.add(donde + ": no hay nadie en el mercado");
            LogUtils.getLogger().info("PLANO {} alto {} estilo {}: gente {}, bandas {}, agentes {}, coches {}", donde, m.alto(), m.estilo(), level.getEntitiesOfClass(CiudadanoEntity.class, todo).size(),
                    level.getEntitiesOfClass(PandilleroEntity.class, todo).size(), level.getEntitiesOfClass(AgenteEntity.class, todo).size(), level.getEntitiesOfClass(AerococheEntity.class, todo).size());
        }
        if (!libre(level, Ciudad.PARADA) || level.getBlockState(Ciudad.PARADA.below()).isAir())
            fallos.add("la parada del taxi está tapada");
        for (int y = 2; y < 45; y++)
            if (!level.getBlockState(Ciudad.PARADA.above(y)).getCollisionShape(level, Ciudad.PARADA.above(y)).isEmpty()) {
                fallos.add("hay algo encima de la parada, a " + y);
                break;
            }
        return fallos;
    }

    private static boolean libre(ServerLevel level, BlockPos b) {
        return pasa(level, b) && pasa(level, b.above());
    }

    private static boolean pasa(ServerLevel level, BlockPos b) {
        BlockState st = level.getBlockState(b);
        return st.getBlock() instanceof DoorBlock || st.getCollisionShape(level, b).isEmpty();
    }

    /** Si andando desde ahí se llega a menos de esa distancia del otro sitio, sin salir de la manzana. */
    private static boolean llega(ServerLevel level, Manzana m, BlockPos de, BlockPos a, double cerca) {
        ArrayDeque<BlockPos> cola = new ArrayDeque<>();
        Set<BlockPos> vistos = new HashSet<>();
        cola.add(de);
        vistos.add(de);
        while (!cola.isEmpty() && vistos.size() < 9000) {
            BlockPos b = cola.poll();
            if (b.distSqr(a) <= cerca * cerca)
                return true;
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos q = b.relative(d);
                if (q.getX() < m.x() || q.getZ() < m.z() || q.getX() > m.x() + Plano.MANZANA + Plano.CALLE || q.getZ() > m.z() + Plano.MANZANA + Plano.CALLE)
                    continue;
                if (!libre(level, q)) {
                    q = q.above();
                    if (!libre(level, q) || !pasa(level, b.above(2)))
                        continue;
                }
                for (int k = 0; k < 3 && pasa(level, q.below()); k++)
                    q = q.below();
                if (!pasa(level, q.below()) && vistos.add(q))
                    cola.add(q);
            }
        }
        return false;
    }

    // ------------------------------------------------------------------ lo que se puede hacer

    private static Encargo encargo(Tipo t, int banda) {
        Encargo e = new Encargo();
        e.tipo = t;
        e.banda = banda;
        e.paga = 20;
        e.fama = 5;
        return e;
    }

    private static void tic(FakePlayer p) {
        p.tickCount = 5;
        Encargos.cadaTick(new PlayerTickEvent.Post(p));
        p.tickCount = 10;
        Busqueda.cadaTick(new PlayerTickEvent.Post(p));
    }

    private static List<String> probar(ServerLevel level) {
        List<String> fallos = new ArrayList<>();
        FakePlayer p = FakePlayerFactory.get(level, new GameProfile(UUID.fromString("5f0c7b6e-3a51-4a1e-9b0e-2f6d3c1a7e57"), "[Ciudad]"));
        InteractionHand mano = InteractionHand.MAIN_HAND;
        Vec3 aqui = Vec3.atBottomCenterOf(Ciudad.PARADA);
        BlockPos cerca = Ciudad.PARADA.offset(3, 0, 0);
        p.setPos(aqui);
        p.getInventory().clearContent();
        Ficha f = Ficha.de(p);
        f.encargo = null;
        f.casa = null;
        f.hechos = 0;
        f.buscado = 0;
        f.calma = 0;
        f.fama[0] = f.fama[1] = f.cobrado[0] = f.cobrado[1] = 0;

        // ---- el dinero: el cajero cambia, y se paga con créditos o con esmeraldas
        BlockPos sitio = Ciudad.PARADA.offset(0, 60, 0);
        level.setBlockAndUpdate(sitio, CiudadBlocks.CAJERO.getDefaultState());
        var golpe = new BlockHitResult(Vec3.atCenterOf(sitio), Direction.NORTH, sitio, false);
        p.setItemInHand(mano, new ItemStack(Items.EMERALD, 2));
        level.getBlockState(sitio).useItemOn(p.getMainHandItem(), level, p, mano, golpe);
        int hay = CiudadItems.cuenta(p);
        if (hay <= 0 || p.getMainHandItem().getCount() != 1)
            fallos.add("el cajero no da créditos por una esmeralda");
        if (CiudadItems.pagar(p, hay + 1) || CiudadItems.cuenta(p) != hay || !CiudadItems.pagar(p, hay) || CiudadItems.cuenta(p) != 0)
            fallos.add("se paga mal con créditos");
        p.getInventory().clearContent();
        CiudadItems.dar(p, CiudadItems.CREDITO.get(), 64);
        for (int i = 0; i < 9; i++)
            if (p.getInventory().getItem(i).is(CiudadItems.CREDITO.get()))
                p.getInventory().selected = i;
        level.getBlockState(sitio).useItemOn(p.getMainHandItem(), level, p, mano, golpe);
        if (p.getInventory().countItem(Items.EMERALD) != 1)
            fallos.add("el cajero no da esmeraldas por créditos");
        level.removeBlock(sitio, false);
        p.getInventory().clearContent();

        // ---- el taxi: el primero es gratis, y los de dentro de la ciudad se pagan
        if (Viaje.precio(f, Viaje.CIUDAD) != 0)
            fallos.add("el primer viaje no es gratis");
        f.casa = net.minecraft.core.GlobalPos.of(level.getServer().overworld().dimension(), BlockPos.ZERO);
        if (Viaje.precio(f, Viaje.CIUDAD) != Viaje.PRECIO_CIUDAD || Viaje.precio(f, Viaje.CASA) != 0)
            fallos.add("los precios del taxi están mal");
        AABB zona = p.getBoundingBox().inflate(70);
        Viaje.pedir(p, 4);
        if (!level.getEntitiesOfClass(AerococheEntity.class, zona, x -> x.modo() == AerococheEntity.TAXI).isEmpty())
            fallos.add("viene un taxi sin pagar");
        CiudadItems.dar(p, CiudadItems.CREDITO.get(), 10);
        Viaje.pedir(p, 4);
        List<AerococheEntity> taxis = level.getEntitiesOfClass(AerococheEntity.class, zona, x -> x.modo() == AerococheEntity.TAXI);
        if (taxis.size() != 1 || CiudadItems.cuenta(p) != 10 - Viaje.PRECIO)
            fallos.add("no viene el taxi (" + taxis.size() + ", quedan " + CiudadItems.cuenta(p) + ")");
        Viaje.pedir(p, 5);
        if (CiudadItems.cuenta(p) != 10 - Viaje.PRECIO)
            fallos.add("se puede pedir otro taxi con uno en camino");
        taxis.forEach(Entity::discard);
        p.getInventory().clearContent();

        // ---- las ofertas: cinco distintas, y las mismas al volver a mirar
        Encargo[] a = Encargos.ofertas(p), b = Encargos.ofertas(p);
        Set<Tipo> tipos = new HashSet<>();
        for (int i = 0; i < a.length; i++) {
            tipos.add(a[i].tipo);
            if (a[i].tipo != b[i].tipo || a[i].paga != b[i].paga || a[i].banda != b[i].banda)
                fallos.add("las ofertas cambian solas");
        }
        if (tipos.size() != 5)
            fallos.add("no hay cinco clases de encargo");
        Encargos.aceptar(p, 0);
        if (f.encargo == null || f.encargo.tipo != a[0].tipo)
            fallos.add("no se puede aceptar un encargo");
        Encargos.fallar(p, "prueba");
        Encargos.aceptar(p, 0);
        if (f.encargo != null)
            fallos.add("se puede repetir el mismo encargo en la misma tanda");
        f.fama[0] = f.fama[1] = 0;
        p.getInventory().clearContent();

        // ---- dónde mandan: en la acera, y pisando suelo
        for (Tipo t : Tipo.values())
            for (int i = 0; i < 6; i++) {
                f.encargo = null;
                if (!Encargos.empezar(p, encargo(t, i % 2))) {
                    fallos.add("no empieza " + t);
                    break;
                }
                BlockPos d = f.encargo.destino;
                if (i < 2 && t != Tipo.ROBO && (!libre(level, d) || level.getBlockState(d.below()).isAir()))
                    fallos.add(t + " manda a un sitio tapado: " + d.toShortString());
                if (i < 2 && (t == Tipo.ESCOLTA || t == Tipo.COCHE) && !libre(level, f.encargo.luego))
                    fallos.add(t + " termina en un sitio tapado: " + f.encargo.luego.toShortString());
                if (t == Tipo.ROBO && i < 2 && !level.getBlockState(d).is(CiudadBlocks.CAJA.get()))
                    fallos.add("el robo no manda a una caja fuerte");
            }
        p.getInventory().clearContent();

        // ---- la entrega
        f.encargo = null;
        Encargos.empezar(p, encargo(Tipo.ENTREGA, 0));
        f.encargo.destino = cerca;
        tic(p);
        if (!(hallar(level, f.encargo) instanceof CiudadanoEntity c))
            fallos.add("no hay quien espere el paquete");
        else {
            p.getInventory().clearContent();
            c.mobInteract(p, mano);
            if (f.encargo == null)
                fallos.add("se entrega sin paquete");
            CiudadItems.dar(p, CiudadItems.PAQUETE.asStack());
            c.mobInteract(p, mano);
            if (f.encargo != null || CiudadItems.cuenta(p) < 20 || f.fama[0] != 5 || f.fama[1] != -1 || f.hechos != 1 || p.getInventory().countItem(CiudadItems.PAQUETE.get()) != 0)
                fallos.add("la entrega no acaba bien: " + CiudadItems.cuenta(p) + " créditos, fama " + f.fama[0] + " y " + f.fama[1] + ", hechos " + f.hechos);
            c.discard();
        }
        p.getInventory().clearContent();

        // ---- el robo: la caja, despistar y entregar
        f.encargo = null;
        Encargos.empezar(p, encargo(Tipo.ROBO, 1));
        Busqueda.delito(p, 2, "prueba");
        Encargos.caja(p, f.encargo.destino);
        tic(p);
        if (f.encargo.fase != 1 || p.getInventory().countItem(CiudadItems.CHIP_DATOS.get()) != 1)
            fallos.add("la caja no da los datos");
        Busqueda.limpiar(p, "prueba");
        tic(p);
        if (f.encargo.fase != 2)
            fallos.add("al despistar a la policía no toca entregar");
        f.encargo.destino = cerca;
        tic(p);
        if (hallar(level, f.encargo) instanceof CiudadanoEntity c) {
            c.mobInteract(p, mano);
            c.discard();
        }
        if (f.encargo != null || f.fama[1] != 4)
            fallos.add("el robo no acaba: fama " + f.fama[1]);
        p.getInventory().clearContent();

        // ---- la escolta
        f.encargo = null;
        Encargos.empezar(p, encargo(Tipo.ESCOLTA, 0));
        f.encargo.destino = cerca;
        tic(p);
        if (!(hallar(level, f.encargo) instanceof CiudadanoEntity c))
            fallos.add("no hay a quien escoltar");
        else {
            c.mobInteract(p, mano);
            if (f.encargo == null || f.encargo.fase != 1)
                fallos.add("el cliente no te sigue");
            else {
                f.encargo.destino = cerca;
                tic(p);
                if (f.encargo != null)
                    fallos.add("la escolta no acaba al llegar");
            }
            c.discard();
        }
        // si se muere, se acabó
        p.getInventory().clearContent();

        // ---- el ajuste de cuentas
        f.encargo = null;
        Encargos.empezar(p, encargo(Tipo.AJUSTE, 0));
        f.encargo.destino = cerca;
        tic(p);
        List<PandilleroEntity> malos = level.getEntitiesOfClass(PandilleroEntity.class, p.getBoundingBox().inflate(20), x -> Encargos.esDe(x, p.getUUID()));
        if (f.encargo.fase != 1 || malos.size() < 3)
            fallos.add("no hay a quien echar: " + malos.size());
        malos.forEach(Entity::discard);

        // ---- el coche
        f.encargo = null;
        Encargos.empezar(p, encargo(Tipo.COCHE, 0));
        f.encargo.destino = cerca;
        tic(p);
        if (!(hallar(level, f.encargo) instanceof AerococheEntity c) || !c.ajeno())
            fallos.add("no está el coche del encargo");
        else
            c.discard();
        Encargos.fallar(p, "prueba");

        // ---- la policía: sube, no se paga sin dinero, y con cinco hay logro
        Busqueda.delito(p, 3, "prueba");
        Busqueda.multa(p);
        if (f.buscado != 3)
            fallos.add("la multa se paga sin dinero");
        CiudadItems.dar(p, CiudadItems.CREDITO.get(), 3 * Busqueda.MULTA);
        Busqueda.multa(p);
        if (f.buscado != 0 || CiudadItems.cuenta(p) != 0)
            fallos.add("la multa no se paga: " + f.buscado + " estrellas, " + CiudadItems.cuenta(p) + " créditos");
        Busqueda.delito(p, 9, "prueba");
        if (f.buscado != Ficha.MAXIMO)
            fallos.add("no llega a cinco estrellas");
        for (int i = 0; i < Busqueda.OLVIDO * Ficha.MAXIMO / 10 + 5; i++) {
            p.tickCount = 10;
            Busqueda.cadaTick(new PlayerTickEvent.Post(p));
        }
        if (f.buscado != 0)
            fallos.add("la policía no se olvida de él: " + f.buscado);

        // ---- los rangos: cada regalo, una sola vez
        p.getInventory().clearContent();
        f.fama[0] = 100;
        f.cobrado[0] = 0;
        Encargos.rangos(p, f, 0);
        int regalos = p.getInventory().items.stream().mapToInt(s -> s.isEmpty() ? 0 : 1).sum();
        Encargos.rangos(p, f, 0);
        if (f.rango(0) != 5 || regalos < 7 || p.getInventory().items.stream().mapToInt(s -> s.isEmpty() ? 0 : 1).sum() != regalos)
            fallos.add("los regalos de la banda están mal: " + regalos);
        p.getInventory().clearContent();
        level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, zona).forEach(Entity::discard);

        // ---- lo que vende cada uno
        for (int o = 0; o < CiudadanoEntity.CARAS; o++) {
            CiudadanoEntity c = CromoRegistro.CIUDADANO.get().create(level);
            c.setPos(aqui);
            c.de(o);
            int n = 0;
            if (o != CiudadanoEntity.PASEANTE && o != CiudadanoEntity.CLIENTE && o != CiudadanoEntity.RECEPCION) {
                for (var x : c.getOffers()) {
                    n++;
                    if (x.getResult().isEmpty() || x.getCostA().isEmpty())
                        fallos.add("el oficio " + o + " tiene un trato vacío");
                    if (!x.getResult().is(CiudadItems.CREDITO.get()) && !x.getCostA().is(CiudadItems.CREDITO.get()))
                        fallos.add("el oficio " + o + " no cobra en créditos");
                }
                if (n < 3 && o != CiudadanoEntity.RECREATIVOS && o != CiudadanoEntity.JEFE_NEON && o != CiudadanoEntity.JEFE_OXIDO)
                    fallos.add("el oficio " + o + " solo tiene " + n + " tratos");
            }
            c.discard();
        }

        coches(level, p, fallos);
        f.fama[0] = f.fama[1] = f.cobrado[0] = f.cobrado[1] = f.hechos = 0;
        f.encargo = null;
        f.casa = null;
        p.getInventory().clearContent();
        return fallos;
    }

    private static Entity hallar(ServerLevel level, Encargo e) {
        return e == null || e.quien == null ? null : level.getEntity(e.quien);
    }

    /** Pintar, golpear, arreglar, recoger y volver a poner. */
    private static void coches(ServerLevel level, FakePlayer p, List<String> fallos) {
        InteractionHand mano = InteractionHand.MAIN_HAND;
        Vec3 aqui = p.position().add(0, 0.1, 4);
        for (int modelo = 0; modelo < 3; modelo++) {
            AerococheEntity c = CromoRegistro.AEROCOCHE.get().create(level);
            c.setPos(aqui);
            c.de(modelo, DyeColor.WHITE);
            c.setEnergia(111_000);
            level.addFreshEntity(c);
            p.setItemInHand(mano, new ItemStack(Items.LIME_DYE));
            c.interact(p, mano);
            if (c.color() != DyeColor.LIME || !p.getMainHandItem().isEmpty())
                fallos.add("no se pinta el modelo " + modelo);
            int sano = c.salud();
            c.hurt(level.damageSources().generic(), 12);
            int roto = c.salud();
            p.setItemInHand(mano, new ItemStack(Items.IRON_INGOT));
            c.interact(p, mano);
            if (roto >= sano || c.salud() <= roto)
                fallos.add("no se estropea o no se arregla el modelo " + modelo);
            p.getInventory().clearContent();
            c.hurt(level.damageSources().playerAttack(p), 1);
            ItemStack s = p.getInventory().items.stream().filter(i -> i.is(CiudadItems.AEROCOCHE.get())).findFirst().orElse(ItemStack.EMPTY);
            if (s.isEmpty() || !c.isRemoved() || AerococheItem.modelo(s) != modelo || AerococheItem.color(s) != DyeColor.LIME || com.voltaje.item.ObjetoConEnergia.energia(s) != 111_000)
                fallos.add("no se recoge bien el modelo " + modelo);
            else {
                BlockPos suelo = p.blockPosition().offset(0, -1, 4);
                p.setItemInHand(mano, s);
                s.useOn(new net.minecraft.world.item.context.UseOnContext(level, p, mano, s, new BlockHitResult(Vec3.upFromBottomCenterOf(suelo, 1), Direction.UP, suelo, false)));
                List<AerococheEntity> l = level.getEntitiesOfClass(AerococheEntity.class, p.getBoundingBox().inflate(9), x -> x.modo() == AerococheEntity.LIBRE && x.color() == DyeColor.LIME);
                if (l.size() != 1 || l.getFirst().modelo() != modelo || l.getFirst().getEnergia() != 111_000)
                    fallos.add("no se pone bien el modelo " + modelo + ": " + l.size());
                l.forEach(Entity::discard);
            }
            p.getInventory().clearContent();
        }
        AerococheEntity ajeno = CromoRegistro.AEROCOCHE.get().create(level);
        ajeno.setPos(aqui);
        ajeno.aparcado(0, DyeColor.RED, true);
        level.addFreshEntity(ajeno);
        ajeno.hurt(level.damageSources().playerAttack(p), 1);
        if (ajeno.isRemoved())
            fallos.add("se puede recoger el coche de otro");
        ajeno.discard();
    }

    // ------------------------------------------------------------------ para las fotos

    private static int estado(ServerPlayer p) {
        Ficha f = Ficha.de(p);
        Encargo e = f.encargo;
        LogUtils.getLogger().info("ESTADO buscado {} calma {} hechos {} fama {} {} créditos {} mundo {} en {} encargo {}", f.buscado, f.calma, f.hechos, f.fama[0], f.fama[1], CiudadItems.cuenta(p), p.level().dimension().location(),
                p.blockPosition().toShortString(), e == null ? "ninguno" : e.tipo + " fase " + e.fase + " cuenta " + e.cuenta + " en " + e.destino.toShortString() + ": " + e.ahora);
        return e == null ? 0 : e.fase + 1;
    }

    private static int ir(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = jugador(c);
        ServerLevel level = mundo(c);
        Plano plano = Ciudad.plano(level);
        String s = StringArgumentType.getString(c, "sitio").toUpperCase(Locale.ROOT);
        double u = DoubleArgumentType.getDouble(c, "u"), y = DoubleArgumentType.getDouble(c, "y"), v = DoubleArgumentType.getDouble(c, "v");
        float yaw = (float) DoubleArgumentType.getDouble(c, "yaw"), pitch = (float) DoubleArgumentType.getDouble(c, "pitch");
        double x0 = Ciudad.PARADA.getX() + 0.5, z0 = Ciudad.PARADA.getZ() + 0.5;
        int signo = 1;
        if (!s.equals("PARADA")) {
            BlockPos b = null;
            for (Local l : Local.values())
                if (l.name().equals(s)) {
                    b = plano.local(x0, z0, 0, 2000, l);
                    if (b != null) {
                        Manzana m = plano.en(b.getX(), b.getZ() + 4);
                        signo = Math.floorMod(b.getZ(), Plano.MANZANA) < Plano.CALLE && Math.floorMod(b.getZ(), Plano.MANZANA) > 6 ? 1 : -1;
                        LogUtils.getLogger().info("SITIO {} en {} ({}, signo {})", s, b.toShortString(), m, signo);
                        x0 = b.getX() + 0.5;
                        z0 = b.getZ() + 0.5;
                    }
                }
            if (b == null) {
                Manzana m = plano.busca(x0, z0, 0, 2400, q -> q.solar().name().equals(s) || q.barrio().name().equals(s) && plano.barrio(q.i() + 1, q.j()) == q.barrio() && plano.barrio(q.i() - 1, q.j()) == q.barrio()
                        && plano.barrio(q.i(), q.j() + 1) == q.barrio() && plano.barrio(q.i(), q.j() - 1) == q.barrio());
                if (m == null)
                    return 0;
                LogUtils.getLogger().info("SITIO {}: {}", s, m);
                x0 = m.sx();
                z0 = m.sz();
            }
        }
        double x = x0 + u * signo, z = z0 + v * signo;
        ChunkPos ch = new ChunkPos(BlockPos.containing(x, 0, z));
        level.getChunk(ch.x, ch.z);
        p.stopRiding();
        p.teleportTo(level, x, Ciudad.CALLE + y, z, signo > 0 ? yaw : yaw + 180, pitch);
        return 1;
    }
}

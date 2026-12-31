package com.voltaje.cromo.ciber;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import com.voltaje.cromo.VoltajeCromo;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/** Las órdenes de prueba de la red: /voltaje_cromo ciber ... */
public final class PruebaCiber {

    private PruebaCiber() {
    }

    public static LiteralArgumentBuilder<CommandSourceStack> ordenes() {
        return Commands.literal("ciber")
                .then(Commands.literal("plano").executes(c -> decir(c, "Los servidores", plano(mundo(c)))))
                .then(Commands.literal("mundo").then(num("nivel", 0, 3).executes(c -> decir(c, "El mundo digital", mundo(mundo(c), n(c, "nivel"))))))
                .then(Commands.literal("premios").executes(c -> decir(c, "Los premios", premios(mundo(c)))))
                // lo que sigue, con un jugador de verdad
                .then(Commands.literal("completo").then(num("nivel", 0, 3).executes(c -> completo(mundo(c), n(c, "nivel")))))
                .then(Commands.literal("conectar").then(quien().then(num("nivel", 0, 3).executes(c -> {
                    Conexion.de(jugador(c)).desbloqueado = Math.max(Conexion.de(jugador(c)).desbloqueado, n(c, "nivel"));
                    return Sesiones.conectar(jugador(c), null, n(c, "nivel"), null) ? 1 : 0;
                }))))
                .then(Commands.literal("sillon").then(quien().then(Commands.argument("pos", BlockPosArgument.blockPos()).then(num("nivel", 0, 3).executes(c -> {
                    if (!(c.getSource().getLevel().getBlockEntity(BlockPosArgument.getBlockPos(c, "pos")) instanceof SillonRedBlockEntity s))
                        return -1;
                    s.conectar(jugador(c), n(c, "nivel"), null);
                    return s.ocupado() ? 1 : 0;
                })))))
                .then(Commands.literal("panel").then(quien().then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(c -> {
                    if (c.getSource().getLevel().getBlockEntity(BlockPosArgument.getBlockPos(c, "pos")) instanceof SillonRedBlockEntity s)
                        s.abrir(jugador(c));
                    return 1;
                }))))
                .then(Commands.literal("estado").then(quien().executes(c -> estado(jugador(c)))))
                .then(Commands.literal("datos").then(quien().executes(c -> Conexion.de(jugador(c)).datos).then(num("n", 0, 1_000_000).executes(c -> Conexion.de(jugador(c)).datos = n(c, "n")))))
                .then(Commands.literal("nivel").then(quien().then(num("n", 0, 3).executes(c -> Conexion.de(jugador(c)).desbloqueado = n(c, "n")))))
                .then(Commands.literal("rastro").then(quien().executes(c -> (int) sesion(c).rastro).then(num("n", 0, 100).executes(c -> (int) (sesion(c).rastro = n(c, "n"))))))
                .then(Commands.literal("robado").then(quien().executes(c -> sesion(c).datos)))
                .then(Commands.literal("vivos").then(quien().executes(c -> sesion(c).vivos.size())))
                .then(Commands.literal("sala").then(quien().then(Commands.argument("clase", StringArgumentType.word()).executes(c -> sala(c, 0, 0, 0, Float.NaN, 0))
                        .then(deci("u").then(deci("y").then(deci("v").then(deci("yaw").then(deci("pitch").executes(c -> sala(c, d(c, "u"), d(c, "y"), d(c, "v"), (float) d(c, "yaw"), (float) d(c, "pitch")))))))))))
                .then(Commands.literal("limpiar").then(quien().executes(c -> limpiar(jugador(c)))))
                .then(Commands.literal("nodos").then(quien().executes(c -> nodos(jugador(c), false))))
                .then(Commands.literal("abrir").then(quien().executes(c -> nodos(jugador(c), true))))
                .then(Commands.literal("jefe").then(quien().executes(c -> jefe(jugador(c)))))
                .then(Commands.literal("salida").then(quien().executes(c -> {
                    Sesion s = sesion(c);
                    Vec3 v = Vec3.atBottomCenterOf(s.ganada ? s.plano.salidaFinal() : s.plano.entrada().en(0, 1, -3));
                    jugador(c).teleportTo(s.level, v.x, v.y, v.z, 0, 0);
                    return 1;
                })))
                .then(Commands.literal("hecha").then(quien().executes(c -> sesion(c).estado[Conexion.de(jugador(c)).sala] == Sesion.LIMPIA ? 1 : 0)))
                // un cuerpo en el sillón, para las fotos
                .then(Commands.literal("maqueta").then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(c -> {
                    ServerLevel l = c.getSource().getLevel();
                    if (!(l.getBlockEntity(BlockPosArgument.getBlockPos(c, "pos")) instanceof SillonRedBlockEntity s))
                        return 0;
                    s.demo(true);
                    s.notifyUpdate();
                    for (CuerpoRedEntity e : l.getEntitiesOfClass(CuerpoRedEntity.class, new net.minecraft.world.phys.AABB(s.getBlockPos()).inflate(2)))
                        e.discard();
                    CuerpoRedEntity e = com.voltaje.cromo.CromoRegistro.CUERPO_RED.get().create(l);
                    float yaw = s.hacia().getOpposite().toYRot();
                    Vec3 v = s.sitio();
                    e.recostar();
                    e.moveTo(v.x, v.y, v.z, yaw, 0);
                    e.yBodyRot = e.yHeadRot = yaw;
                    l.addFreshEntity(e);
                    return 1;
                })))
                .then(Commands.literal("golpear").then(quien().executes(c -> {
                    ServerPlayer p = jugador(c);
                    Conexion x = Conexion.de(p);
                    for (ServerLevel l : p.server.getAllLevels())
                        if (x.cuerpo != null && l.getEntity(x.cuerpo) instanceof Entity e)
                            return e.hurt(l.damageSources().generic(), 3) ? 1 : 0;
                    return -1;
                })));
    }

    private static RequiredArgumentBuilder<CommandSourceStack, EntitySelector> quien() {
        return Commands.argument("quien", EntityArgument.player());
    }

    private static RequiredArgumentBuilder<CommandSourceStack, Integer> num(String n, int de, int a) {
        return Commands.argument(n, IntegerArgumentType.integer(de, a));
    }

    private static RequiredArgumentBuilder<CommandSourceStack, Double> deci(String n) {
        return Commands.argument(n, DoubleArgumentType.doubleArg());
    }

    private static int n(CommandContext<CommandSourceStack> c, String n) {
        return IntegerArgumentType.getInteger(c, n);
    }

    private static double d(CommandContext<CommandSourceStack> c, String n) {
        return DoubleArgumentType.getDouble(c, n);
    }

    private static ServerPlayer jugador(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        return EntityArgument.getPlayer(c, "quien");
    }

    private static final com.mojang.brigadier.exceptions.SimpleCommandExceptionType FUERA = new com.mojang.brigadier.exceptions.SimpleCommandExceptionType(Component.literal("No está conectado"));

    private static Sesion sesion(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        Sesion s = Conexion.de(jugador(c)).sesion;
        if (s == null)
            throw FUERA.create();
        return s;
    }

    private static ServerLevel mundo(CommandContext<CommandSourceStack> c) {
        return Ciber.mundo(c.getSource().getServer());
    }

    private static int decir(CommandContext<CommandSourceStack> c, String que, List<String> fallos) {
        if (!fallos.isEmpty())
            LogUtils.getLogger().warn("CIBER {}: {}", que, fallos.subList(0, Math.min(12, fallos.size())));
        c.getSource().sendSuccess(() -> Component.literal(que + ": " + (fallos.isEmpty() ? "todo bien" : fallos.size() + " fallos")), true);
        return fallos.size();
    }

    // ------------------------------------------------------------------ sin jugador

    /** Que los planos tengan sentido y que los códigos se puedan romper siempre. */
    private static List<String> plano(ServerLevel level) {
        List<String> f = new ArrayList<>();
        if (level == null || !(level.getChunkSource().getGenerator() instanceof CiberGenerador g))
            return List.of("no hay mundo digital");
        int tesoros = 0, nodos = 0, total = 0;
        for (int nivel = 0; nivel < Fortaleza.NIVELES; nivel++)
            for (int celda = 1; celda <= 250; celda++) {
                Fortaleza x = Fortaleza.de(g.semilla(), celda, nivel);
                String q = nivel + "/" + celda + ": ";
                total++;
                for (Fortaleza.Sala a : x.salas) {
                    nodos += x.nodos(a).size();
                    tesoros += a.clase() == Fortaleza.Clase.TESORO ? 1 : 0;
                    if (Math.floorDiv(a.x() - a.r() - 14, Fortaleza.CELDA) != celda || Math.floorDiv(a.x() + a.r() + 14, Fortaleza.CELDA) != celda || Math.floorDiv(a.z() - a.r() - 14, Fortaleza.CELDA) != nivel
                            || Math.floorDiv(a.z() + a.r() + 14, Fortaleza.CELDA) != nivel)
                        f.add(q + "la sala " + a.n() + " se sale de su celda");
                    for (Fortaleza.Sala b : x.salas)
                        if (b.n() > a.n() && Math.abs(a.x() - b.x()) < a.r() + b.r() + 4 && Math.abs(a.z() - b.z()) < a.r() + b.r() + 4)
                            f.add(q + "se tocan las salas " + a.n() + " y " + b.n());
                }
                if (x.salas.stream().filter(a -> a.clase() == Fortaleza.Clase.NUCLEO).count() != 1)
                    f.add(q + "no tiene un núcleo");
            }
        if (tesoros < total * 0.8)
            f.add("casi no hay bóvedas: " + tesoros + " en " + total);
        if (nodos < total * 2)
            f.add("casi no hay nodos: " + nodos + " en " + total);
        RandomSource r = RandomSource.create(5);
        for (int d = 0; d < 5; d++)
            for (int k = 0; k < 300; k++) {
                Brecha b = new Brecha(r.nextLong(), d);
                List<Integer> l = Arrays.stream(b.solucion).boxed().toList();
                if (b.comprobar(l) < 0 || !b.todas(b.comprobar(l)) || l.size() > b.hueco)
                    f.add("código " + d + "/" + k + " sin solución");
                if (b.comprobar(List.of(b.tabla.length - 1)) != -1)
                    f.add("código " + d + "/" + k + " deja hacer trampas");
            }
        return f;
    }

    /** Genera de verdad una celda y anda por ella: del círculo de la entrada al núcleo y a cada bóveda, saltando como mucho tres huecos. */
    private static List<String> mundo(ServerLevel level, int nivel) {
        List<String> f = new ArrayList<>();
        if (level == null || !(level.getChunkSource().getGenerator() instanceof CiberGenerador g))
            return List.of("no hay mundo digital");
        Fortaleza x = Fortaleza.de(g.semilla(), 27_000 + nivel, nivel);
        for (Fortaleza.Sala s : x.salas) {
            if (!level.getBlockState(BlockPos.containing(x.llegada(s.n())).below()).isSolid() || !level.getBlockState(BlockPos.containing(x.llegada(s.n()))).isAir())
                f.add("no se puede volver a la sala " + s.n());
            for (BlockPos b : x.nodos(s))
                if (!(level.getBlockState(b).getBlock() instanceof NodoBlock) || !level.getBlockState(b.above()).isAir())
                    f.add("falta el nodo de la sala " + s.n());
            if (x.cerrada(s.n()))
                for (BlockPos b : x.barrera(x.salida(s.n())))
                    if (!level.getBlockState(b).is(CiberBlocks.BARRERA.get()))
                        f.add("la barrera de la sala " + s.n() + " tiene un hueco en " + b.toShortString());
        }
        if (!level.getBlockState(x.entrada().en(0, 1, -3)).is(CiberBlocks.SALIDA.get()))
            f.add("falta el círculo de la entrada");
        for (BlockPos b : x.anclas())
            if (!level.getBlockState(b).isAir() || !level.getBlockState(b.above(2)).isAir() || !level.getBlockState(b.below()).isSolid())
                f.add("no cabe un ancla");
        if (!level.getBlockState(x.salidaFinal()).isAir() || !level.getBlockState(x.salidaFinal().below()).isSolid())
            f.add("no cabe la salida del núcleo");
        // andar
        Set<BlockPos> visto = new HashSet<>();
        ArrayDeque<BlockPos> cola = new ArrayDeque<>();
        BlockPos a = BlockPos.containing(x.llegada(0));
        visto.add(a);
        cola.add(a);
        while (!cola.isEmpty() && visto.size() < 60_000) {
            BlockPos p = cola.poll();
            for (int dx = -4; dx <= 4; dx++)
                for (int dz = -4; dz <= 4; dz++) {
                    if (dx * dx + dz * dz > 17 || dx == 0 && dz == 0)
                        continue;
                    for (int dy = 1; dy >= -2; dy--) {
                        BlockPos q = p.offset(dx, dy, dz);
                        if (!visto.contains(q) && pisa(level, q)) {
                            visto.add(q.immutable());
                            cola.add(q.immutable());
                            break;
                        }
                    }
                }
        }
        for (Fortaleza.Sala s : x.salas) {
            BlockPos q = BlockPos.containing(x.llegada(s.n()));
            if (!visto.contains(q))
                f.add("no se llega a la sala " + s.n() + " (" + s.clase() + ")");
            for (BlockPos b : x.nodos(s))
                if (Direction.Plane.HORIZONTAL.stream().noneMatch(d -> visto.contains(b.relative(d))))
                    f.add("no se llega al nodo de la sala " + s.n());
        }
        LogUtils.getLogger().info("CIBER nivel {}: {} salas {}, {} bloques pisados", nivel, x.salas.size(), x.salas.stream().map(s -> s.clase().name()).toList(), visto.size());
        return f;
    }

    /** Si ahí cabe alguien de pie. Las barreras cuentan como abiertas. */
    private static boolean pisa(ServerLevel level, BlockPos p) {
        BlockState s = level.getBlockState(p.below());
        return s.isSolid() && !s.is(CiberBlocks.BARRERA.get()) && libre(level, p) && libre(level, p.above());
    }

    private static boolean libre(ServerLevel level, BlockPos p) {
        BlockState s = level.getBlockState(p);
        return s.isAir() || s.is(CiberBlocks.BARRERA.get()) || s.is(CiberBlocks.SALIDA.get());
    }

    private static List<String> premios(ServerLevel level) {
        List<String> f = new ArrayList<>();
        int bichos = 0;
        for (String n : List.of("servidor_0", "servidor_1", "servidor_2", "servidor_3", "disco")) {
            LootTable t = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, VoltajeCromo.rl("ciber/" + n)));
            for (int i = 0; i < 40; i++) {
                List<ItemStack> l = t.getRandomItems(new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.ZERO).create(LootContextParamSets.CHEST));
                if (l.isEmpty() || l.stream().anyMatch(ItemStack::isEmpty))
                    f.add(n + " sale vacío");
                for (ItemStack s : l)
                    if (s.getItem() instanceof MascotaItem)
                        bichos++;
            }
        }
        if (bichos < 8 || bichos > 32)
            f.add("el virus domesticado sale " + bichos + " veces de 40");
        return f;
    }

    // ------------------------------------------------------------------ con un jugador

    /** Se salta celdas hasta que la próxima conexión de ese nivel tenga una sala de cada clase. */
    private static int completo(ServerLevel level, int nivel) {
        if (!(level.getChunkSource().getGenerator() instanceof CiberGenerador g))
            return 0;
        Ciber.Celdas c = Ciber.Celdas.de(level);
        for (int i = 0; i < 3000; i++) {
            EnumSet<Fortaleza.Clase> tiene = EnumSet.noneOf(Fortaleza.Clase.class);
            Fortaleza.de(g.semilla(), c.proxima(), nivel).salas.forEach(s -> tiene.add(s.clase()));
            if (tiene.size() == Fortaleza.Clase.values().length)
                return i + 1;
            c.nueva();
        }
        return 0;
    }

    private static int estado(ServerPlayer p) {
        Conexion c = Conexion.de(p);
        Sesion s = c.sesion;
        LogUtils.getLogger().info("CIBER {} en {} {} dentro={} entrando={} datos={} desbloqueado={} vida={} cosas={} {}", p.getGameProfile().getName(), p.level().dimension().location(), p.blockPosition().toShortString(), c.dentro, c.entrando,
                c.datos, c.desbloqueado, p.getHealth(), p.getInventory().items.stream().filter(x -> !x.isEmpty()).map(ItemStack::toString).toList(),
                s == null ? "" : "sala=" + c.sala + " " + s.plano.salas.get(c.sala).clase() + " rastro=" + s.rastro + " robado=" + s.datos + " vivos=" + s.vivos.size() + " objetivo=" + s.objetivo(c.sala) + " ganada=" + s.ganada);
        return c.dentro ? 1 : 0;
    }

    /** A la primera sala de esa clase; con números, a ese sitio visto desde el centro: a lo largo del camino y a un lado. */
    private static int sala(CommandContext<CommandSourceStack> c, double u, double y, double v, float yaw, float pitch) throws CommandSyntaxException {
        Sesion s = sesion(c);
        String n = StringArgumentType.getString(c, "clase").toUpperCase(Locale.ROOT);
        // los servidores pequeños no siempre tienen sala de datos, pero sí una bóveda, que también lleva nodos
        if (n.equals("DATOS") && s.plano.salas.stream().noneMatch(x -> x.clase() == Fortaleza.Clase.DATOS))
            n = "TESORO";
        for (Fortaleza.Sala x : s.plano.salas)
            if (x.clase().name().equals(n)) {
                Vec3 a = s.plano.llegada(x.n());
                float mira = x.desde().toYRot();
                if (!Float.isNaN(yaw)) {
                    Direction d = x.desde(), lado = d.getClockWise();
                    a = x.centro().add(d.getStepX() * v + lado.getStepX() * u, y, d.getStepZ() * v + lado.getStepZ() * u);
                    mira += yaw;
                }
                jugador(c).teleportTo(s.level, a.x, a.y, a.z, Mth.wrapDegrees(mira), pitch);
                return x.n() + 1;
            }
        return 0;
    }

    /** Elimina a todos los que haya ahora, como si los matara el jugador. */
    private static int limpiar(ServerPlayer p) {
        Sesion s = Conexion.de(p).sesion;
        int n = 0;
        if (s != null)
            for (ProgramaMalo m : List.copyOf(s.vivos)) {
                m.invulnerableTime = 0;
                n += m.hurt(p.damageSources().playerAttack(p), 9999) ? 1 : 0;
            }
        return n;
    }

    /** Abre los nodos que queden en su sala: con la solución, o solo la pantalla del primero. */
    private static int nodos(ServerPlayer p, boolean pantalla) {
        Conexion c = Conexion.de(p);
        Sesion s = c.sesion;
        if (s == null)
            return 0;
        int n = 0;
        for (BlockPos b : s.plano.nodos(s.plano.salas.get(c.sala))) {
            if (s.vacios.contains(b))
                continue;
            p.teleportTo(s.level, b.getX() + 0.5, b.getY(), b.getZ() + 2.1, 180, 20);
            s.abrir(p, b);
            if (pantalla)
                return 1;
            Sesion.Intento i = s.intentos.get(p.getUUID());
            s.resolver(p, Arrays.stream(new Brecha(i.codigo(), i.dificultad()).solucion).boxed().toList());
            n++;
        }
        return n;
    }

    /** Rompe las anclas; si ya no quedan, al Daemon. */
    private static int jefe(ServerPlayer p) {
        Sesion s = Conexion.de(p).sesion;
        if (s == null || s.jefe == null)
            return 0;
        int n = 0;
        for (AnclaEntity a : s.level.getEntitiesOfClass(AnclaEntity.class, s.jefe.getBoundingBox().inflate(40))) {
            a.invulnerableTime = 0;
            a.hurt(p.damageSources().playerAttack(p), 9999);
            n++;
        }
        if (n == 0) {
            s.jefe.invulnerableTime = 0;
            s.jefe.hurt(p.damageSources().playerAttack(p), 99999);
        }
        return n + 1;
    }
}

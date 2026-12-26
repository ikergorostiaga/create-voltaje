package com.voltaje.campana;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.voltaje.Voltaje;
import com.voltaje.VoltajeConfig;
import com.voltaje.VoltajeItems;

import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.network.PacketDistributor;

/** Mira lo que hace cada jugador y le va completando misiones. */
@EventBusSubscriber(modid = Voltaje.MOD_ID)
public final class CampanaEventos {

    private CampanaEventos() {
    }

    // ------------------------------------------------------------------ cargar y mandar

    @SubscribeEvent
    public static void alRecargar(AddReloadListenerEvent event) {
        event.addListener(new Campana());
    }

    @SubscribeEvent
    public static void alSincronizar(OnDatapackSyncEvent event) {
        event.getRelevantPlayers().forEach(p -> {
            PacketDistributor.sendToPlayer(p, new CampanaPayload.Capitulos(Campana.paquete()));
            mandar(p, List.of());
        });
    }

    private static void mandar(ServerPlayer p, List<String> nuevas) {
        CompoundTag t = p.getData(Campana.PROGRESO).escribir();
        if (!nuevas.isEmpty())
            t.put("Nuevas", Progreso.lista(nuevas));
        PacketDistributor.sendToPlayer(p, new CampanaPayload.Estado(t));
    }

    @SubscribeEvent
    public static void alEntrar(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !VoltajeConfig.get(VoltajeConfig.CAMPANA_LIBRO))
            return;
        Progreso g = p.getData(Campana.PROGRESO);
        if (g.libro)
            return;
        g.libro = true;
        ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(VoltajeItems.LIBRO_MISIONES.get()));
    }

    @SubscribeEvent
    public static void alVolver(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer p)
            mandar(p, List.of());
    }

    // ------------------------------------------------------------------ mirar lo que hace

    @SubscribeEvent
    public static void alTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer p && !(p instanceof FakePlayer) && (p.tickCount + p.getId()) % 20 == 0)
            repasar(p, false);
    }

    /** Mira todas las misiones que puede hacer. */
    private static void repasar(ServerPlayer p, boolean cambiado) {
        Progreso g = p.getData(Campana.PROGRESO);
        Set<String> existen = Campana.existen();
        List<String> nuevas = new ArrayList<>();
        for (Capitulo c : Campana.capitulos())
            for (Mision m : c.misiones()) {
                if (g.hecha(m) || !g.abierta(m, existen))
                    continue;
                for (int i = 0; i < m.tareas().size(); i++) {
                    Tarea t = m.tareas().get(i);
                    if (g.lleva(m, i) < t.cantidad())
                        cambiado |= g.apuntar(m, i, mirar(p, t));
                }
                if (g.completa(m)) {
                    g.hechas.add(m.id());
                    g.cuenta.remove(m.id());
                    if (g.fijada.equals(m.id()))
                        g.fijada = "";
                    nuevas.add(m.id());
                }
            }
        if (!nuevas.isEmpty())
            p.level().playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5f, 1.4f);
        if (cambiado || !nuevas.isEmpty())
            mandar(p, nuevas);
    }

    private static int mirar(ServerPlayer p, Tarea t) {
        return switch (t.tipo()) {
            case TENER -> {
                int encima = contar(p, t), hechos = 0;
                for (Item i : t.items())
                    hechos += p.getStats().getValue(Stats.ITEM_CRAFTED.get(i)) + p.getStats().getValue(Stats.ITEM_USED.get(i));
                yield Math.max(encima, hechos);
            }
            case PONER -> {
                int puestos = 0;
                for (Item i : t.items())
                    puestos += p.getStats().getValue(Stats.ITEM_USED.get(i));
                yield puestos;
            }
            case VIAJAR -> p.level().dimension().location().toString().equals(t.id()) ? t.cantidad() : 0;
            case LOGRO -> {
                var a = p.getServer().getAdvancements().get(ResourceLocation.parse(t.id()));
                yield a != null && p.getAdvancements().getOrStartProgress(a).isDone() ? t.cantidad() : 0;
            }
            default -> 0;
        };
    }

    private static int contar(ServerPlayer p, Tarea t) {
        int n = 0;
        Inventory inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++)
            if (t.vale(inv.getItem(i)))
                n += inv.getItem(i).getCount();
        return n;
    }

    /** Un bicho cuenta para todos los que estén cerca, lo mate quien lo mate: así valen las torretas y se puede jugar en grupo. */
    @SubscribeEvent
    public static void alMorir(LivingDeathEvent event) {
        if (!(event.getEntity().level() instanceof net.minecraft.server.level.ServerLevel level) || Campana.capitulos().isEmpty())
            return;
        String tipo = BuiltInRegistries.ENTITY_TYPE.getKey(event.getEntity().getType()).toString();
        for (ServerPlayer p : level.players())
            if (!(p instanceof FakePlayer) && p.distanceToSqr(event.getEntity()) < 64 * 64)
                sumar(p, Tarea.Tipo.MATAR, tipo);
    }

    /** Suma uno a todas las tareas de ese tipo, aunque la misión aún esté cerrada: así no se pierde lo que se hace antes de tiempo. */
    private static void sumar(ServerPlayer p, Tarea.Tipo tipo, String id) {
        Progreso g = p.getData(Campana.PROGRESO);
        boolean algo = false;
        for (Capitulo c : Campana.capitulos())
            for (Mision m : c.misiones()) {
                if (g.hecha(m))
                    continue;
                for (int i = 0; i < m.tareas().size(); i++) {
                    Tarea t = m.tareas().get(i);
                    if (t.tipo() == tipo && t.id().equals(id))
                        algo |= g.apuntar(m, i, g.lleva(m, i) + 1);
                }
            }
        if (algo)
            repasar(p, true);
    }

    // ------------------------------------------------------------------ lo que pulsa en el libro

    static void pulsar(ServerPlayer p, CampanaPayload.Que que, String id, int tarea) {
        Progreso g = p.getData(Campana.PROGRESO);
        if (que == CampanaPayload.Que.COBRAR_TODO) {
            for (Capitulo c : Campana.capitulos())
                for (Mision m : c.misiones())
                    cobrar(p, g, m);
            mandar(p, List.of());
            return;
        }
        Mision m = Campana.mision(id);
        if (m == null)
            return;
        switch (que) {
            case COBRAR -> {
                cobrar(p, g, m);
                mandar(p, List.of());
            }
            case FIJAR -> {
                g.fijada = g.fijada.equals(id) ? "" : id;
                mandar(p, List.of());
            }
            case ENTREGAR, LEER -> {
                if (tarea < 0 || tarea >= m.tareas().size() || g.hecha(m) || !g.abierta(m, Campana.existen()))
                    return;
                Tarea t = m.tareas().get(tarea);
                if (t.tipo() == Tarea.Tipo.LEER)
                    g.apuntar(m, tarea, t.cantidad());
                else if (t.tipo() == Tarea.Tipo.ENTREGAR)
                    g.apuntar(m, tarea, g.lleva(m, tarea) + quitar(p, t, t.cantidad() - g.lleva(m, tarea)));
                repasar(p, true);
            }
            default -> {
            }
        }
    }

    private static int quitar(ServerPlayer p, Tarea t, int cuantos) {
        int n = 0;
        Inventory inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize() && n < cuantos; i++)
            if (t.vale(inv.getItem(i)))
                n += inv.removeItem(i, cuantos - n).getCount();
        return n;
    }

    private static void cobrar(ServerPlayer p, Progreso g, Mision m) {
        if (!g.hecha(m) || !g.cobradas.add(m.id()))
            return;
        for (ItemStack s : m.premios()) {
            ItemStack resto = s.copy();
            // en montones de su tamaño
            while (!resto.isEmpty())
                ItemHandlerHelper.giveItemToPlayer(p, resto.split(resto.getMaxStackSize()));
        }
        if (m.xp() > 0)
            p.giveExperiencePoints(m.xp());
        if (m.id().equals("voltaje:leyenda"))
            com.voltaje.Logros.dar(p, "leyenda");
    }

    // ------------------------------------------------------------------ para operadores

    @SubscribeEvent
    public static void comandos(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("voltaje_campana").requires(s -> s.hasPermission(2))
                .then(Commands.literal("completar").then(Commands.argument("jugador", EntityArgument.player())
                        .then(Commands.argument("mision", StringArgumentType.greedyString())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(Campana.existen().stream(), b))
                                .executes(c -> completar(EntityArgument.getPlayer(c, "jugador"), StringArgumentType.getString(c, "mision"))))))
                .then(Commands.literal("reiniciar").then(Commands.argument("jugador", EntityArgument.player()).executes(c -> {
                    ServerPlayer p = EntityArgument.getPlayer(c, "jugador");
                    Progreso n = new Progreso();
                    n.libro = true;
                    p.setData(Campana.PROGRESO, n);
                    mandar(p, List.of());
                    c.getSource().sendSuccess(() -> Component.literal("Campaña de " + p.getScoreboardName() + " a cero"), true);
                    return 1;
                })))
                .then(Commands.literal("revisar").executes(c -> {
                    String mal = revisar(c.getSource().getServer());
                    if (!mal.isEmpty())
                        Campana.LOGGER.error("Campaña MAL: {}", mal);
                    c.getSource().sendSuccess(() -> Component.literal(mal.isEmpty() ? "Campaña bien: " + Campana.existen().size() + " misiones" : "Campaña MAL: " + mal), false);
                    return mal.isEmpty() ? Campana.existen().size() : 0;
                })));
    }

    /** Completa una misión y todas las de antes ("todo" las completa todas). */
    private static int completar(ServerPlayer p, String id) {
        Progreso g = p.getData(Campana.PROGRESO);
        List<String> nuevas = new ArrayList<>();
        if (id.equals("todo"))
            Campana.existen().forEach(x -> completar(g, x, nuevas));
        else
            completar(g, id, nuevas);
        mandar(p, nuevas.size() > 3 ? nuevas.subList(nuevas.size() - 1, nuevas.size()) : nuevas);
        return nuevas.size();
    }

    private static void completar(Progreso g, String id, List<String> nuevas) {
        Mision m = Campana.mision(id);
        if (m == null || !g.hechas.add(id))
            return;
        for (String r : m.requiere())
            completar(g, r, nuevas);
        nuevas.add(id);
    }

    /** Busca fallos en los archivos: logros o dimensiones que no existen, premios vacíos y misiones que piden otra que no está. */
    private static String revisar(net.minecraft.server.MinecraftServer server) {
        StringBuilder mal = new StringBuilder();
        for (Capitulo c : Campana.capitulos())
            for (Mision m : c.misiones()) {
                for (Tarea t : m.tareas()) {
                    boolean bien = switch (t.tipo()) {
                        case LOGRO -> server.getAdvancements().get(ResourceLocation.parse(t.id())) != null;
                        case VIAJAR -> server.levelKeys().stream().anyMatch(k -> k.location().toString().equals(t.id()));
                        case TENER, ENTREGAR, PONER -> t.item() != net.minecraft.world.item.Items.AIR;
                        default -> true;
                    };
                    if (!bien)
                        mal.append(m.id()).append(" (").append(t.id()).append(") ");
                }
                if (m.icono().isEmpty())
                    mal.append(m.id()).append(" (icono) ");
                for (String r : m.requiere())
                    if (r.startsWith(c.id().getNamespace() + ":") && !Campana.existen().contains(r))
                        mal.append(m.id()).append(" (pide ").append(r).append(") ");
            }
        return mal.toString();
    }
}

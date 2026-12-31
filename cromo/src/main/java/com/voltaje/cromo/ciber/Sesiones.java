package com.voltaje.cromo.ciber;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.LogrosCromo;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.red.EfectoPayload;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Quién entra en la red, qué deja fuera y cómo vuelve. Lo que llevaba encima se guarda con él antes de quitárselo y se le devuelve salga como
 * salga: por el círculo, muerto, desconectado o porque alguien ha tocado su cuerpo.
 */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID)
public final class Sesiones {

    /** Lo que tarda en dormirse, y lo que hay que esperar en el círculo para salir. */
    public static final int ENTRADA = 50, SALIDA = 80;
    /** La energía que se paga al conectar, por cada nivel del servidor. */
    public static final int FE_CONEXION = 40_000;

    private static final TicketType<BlockPos> BILLETE = TicketType.create("voltaje_cuerpo_conectado", (a, b) -> a.compareTo(b), 80);
    private static final Map<Integer, Sesion> ABIERTAS = new HashMap<>();

    private Sesiones() {
    }

    public static java.util.Collection<Sesion> abiertas() {
        return ABIERTAS.values();
    }

    // ------------------------------------------------------------------ entrar

    /** Lo que impide conectarse, o nada. */
    @Nullable
    public static String pega(ServerPlayer p, int nivel) {
        Conexion c = Conexion.de(p);
        if (c.dentro || c.entrando > 0 || Ciber.es(p.level()))
            return "Ya estás conectado";
        if (nivel < 0 || nivel > c.desbloqueado)
            return "Antes tienes que abrir el servidor anterior";
        if (p.isPassenger())
            return "Bájate antes";
        return Ciber.mundo(p.server) == null ? "La red no existe en este mundo" : null;
    }

    /** Se queda dormido: en un par de segundos estará dentro. */
    public static boolean conectar(ServerPlayer p, @Nullable SillonRedBlockEntity sillon, int nivel, @Nullable Sesion amigo) {
        String pega = pega(p, amigo == null ? nivel : 0);
        if (pega != null) {
            p.displayClientMessage(Component.literal(pega).withStyle(ChatFormatting.GOLD), true);
            return false;
        }
        Conexion c = Conexion.de(p);
        c.entrando = ENTRADA;
        c.pedido = nivel;
        c.conQuien = amigo == null ? null : amigo.dueno;
        c.sillon = sillon == null ? null : GlobalPos.of(sillon.getLevel().dimension(), sillon.getBlockPos());
        p.closeContainer();
        if (sillon != null) {
            Vec3 v = sillon.sitio();
            c.yaw = sillon.hacia().getOpposite().toYRot();
            c.x = v.x;
            c.y = v.y;
            c.z = v.z;
        } else {
            c.yaw = p.getYRot();
            c.x = p.getX();
            c.y = p.getY();
            c.z = p.getZ();
        }
        EfectoPayload.enviar(p, EfectoPayload.INMERSION, ENTRADA);
        p.serverLevel().playSound(null, p.blockPosition(), CromoRegistro.SON_INMERSION.get(), SoundSource.PLAYERS, 1, 1);
        return true;
    }

    private static void entrar(ServerPlayer p) {
        Conexion c = Conexion.de(p);
        ServerLevel red = Ciber.mundo(p.server);
        if (red == null || !(red.getChunkSource().getGenerator() instanceof CiberGenerador g))
            return;
        Sesion s = null;
        if (c.conQuien != null)
            for (Sesion x : ABIERTAS.values())
                if (x.dueno.equals(c.conQuien))
                    s = x;
        if (s == null) {
            int celda = Ciber.Celdas.de(red).nueva();
            s = new Sesion(red, Fortaleza.de(g.semilla(), celda, c.pedido), p.getUUID());
            ABIERTAS.put(celda, s);
        }
        // lo de fuera se guarda antes de tocar nada
        p.closeContainer();
        c.mundo = p.level().dimension();
        c.pitch = 0;
        double vx = p.getX(), vy = p.getY(), vz = p.getZ();
        float cuerpoYaw = c.yaw;
        CuerpoRedEntity cuerpo = CuerpoRedEntity.dejar(p, c.sillon == null ? new Vec3(vx, vy, vz) : new Vec3(c.x, c.y, c.z), cuerpoYaw, c.sillon != null);
        c.cuerpo = cuerpo == null ? null : cuerpo.getUUID();
        c.x = vx;
        c.y = vy;
        c.z = vz;
        c.yaw = p.getYRot();
        c.inventario = p.getInventory().save(new ListTag());
        c.casilla = p.getInventory().selected;
        c.vida = p.getHealth();
        c.comida = p.getFoodData().getFoodLevel();
        c.saturacion = p.getFoodData().getSaturationLevel();
        c.dentro = true;
        c.sesion = s;
        c.memoria = Conexion.MEMORIA;
        c.sala = 0;
        c.saliendo = c.quemado = 0;
        c.golpe = 0;
        c.fuera = 0;
        p.getInventory().clearContent();
        for (Programa x : Programa.values())
            p.getInventory().setItem(x.ordinal(), ProgramaItem.de(x, c.niveles[x.ordinal()]));
        p.getInventory().selected = 0;
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket(0));
        s.jugadores.add(p.getUUID());
        p.stopRiding();
        p.clearFire();
        p.setHealth(p.getMaxHealth());
        p.getFoodData().setFoodLevel(20);
        p.getFoodData().setSaturation(5);
        Vec3 v = s.plano.llegada(0);
        p.teleportTo(s.level, v.x, v.y, v.z + 2, 0, 0);
        p.setDeltaMovement(Vec3.ZERO);
        CiberPayload.enviar(p, s);
        LogrosCromo.dar(p, "conectado");
    }

    // ------------------------------------------------------------------ salir

    /** Está pisando el círculo. */
    public static void saliendo(ServerPlayer p) {
        Conexion c = Conexion.de(p);
        if (!c.dentro || c.sesion == null || !p.isAlive())
            return;
        c.saliendo += 2;
        if (c.saliendo >= SALIDA)
            c.sacar(true, null);
        else if (c.saliendo % 10 == 2)
            p.displayClientMessage(Component.literal("Desconectando...").withStyle(ChatFormatting.AQUA), true);
    }

    /** Vuelve a su cuerpo. Con todo, si ha salido por el círculo; con la tercera parte de los datos, si lo han echado. */
    public static void volver(ServerPlayer p, boolean bien, @Nullable String motivo) {
        Conexion c = Conexion.de(p);
        if (!c.dentro)
            return;
        ServerLevel casa = p.server.getLevel(c.mundo);
        if (casa == null)
            casa = p.server.overworld();
        // primero el viaje y luego las cosas: si al llegar salta algún aviso de otro mod, sigue contando como conectado
        if (Ciber.es(p.level()))
            p.teleportTo(casa, c.x, c.y, c.z, c.yaw, c.pitch);
        devolver(p, bien, motivo);
    }

    /** Le da lo suyo. Ya está fuera, lo haya traído la red o cualquier otra cosa. */
    private static void devolver(ServerPlayer p, boolean bien, @Nullable String motivo) {
        Conexion c = Conexion.de(p);
        if (!c.dentro)
            return;
        c.dentro = false;
        Sesion s = c.sesion;
        c.sesion = null;
        p.closeContainer();
        // lo que haya conseguido dentro y no sea un programa, también es suyo
        List<ItemStack> sobra = new ArrayList<>();
        Inventory i = p.getInventory();
        for (int k = 0; k < i.getContainerSize(); k++) {
            ItemStack x = i.getItem(k);
            if (!x.isEmpty() && !(x.getItem() instanceof ProgramaItem))
                sobra.add(x.copy());
        }
        i.clearContent();
        i.load(c.inventario);
        i.selected = Math.clamp(c.casilla, 0, 8);
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket(i.selected));
        c.inventario = new ListTag();
        for (ItemStack x : sobra)
            i.placeItemBackInInventory(x);
        p.setHealth(Math.max(1, bien ? c.vida : Math.min(c.vida, 8)));
        p.getFoodData().setFoodLevel(c.comida);
        p.getFoodData().setSaturation(c.saturacion);
        p.clearFire();
        p.fallDistance = 0;
        p.setDeltaMovement(Vec3.ZERO);
        quitarCuerpo(p, c);
        EfectoPayload.enviar(p, EfectoPayload.DESCONEXION, bien ? 1 : 0);
        p.serverLevel().playSound(null, p.blockPosition(), (bien ? CromoRegistro.SON_DESCONEXION : CromoRegistro.SON_EXPULSADO).get(), SoundSource.PLAYERS, 1, 1);
        CiberPayload.enviar(p, null);
        if (!bien)
            p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100));
        if (motivo != null)
            p.sendSystemMessage(Component.literal(motivo).withStyle(ChatFormatting.RED));
        if (s != null) {
            s.jugadores.remove(p.getUUID());
            s.intentos.remove(p.getUUID());
            int d = bien ? s.datos : s.datos / 3;
            c.datos += d;
            p.sendSystemMessage(Component.literal(s.datos == 0 ? "Sales sin ningún dato" : bien ? "Te llevas " + d + " datos" : "Has perdido casi todo lo robado: te llevas " + d + " datos").withStyle(bien ? ChatFormatting.AQUA : ChatFormatting.GOLD));
            if (bien && s.ganada)
                premio(p, c, s);
            if (c.datos >= 1000)
                LogrosCromo.dar(p, "mil_datos");
            if (s.jugadores.isEmpty())
                cerrar(s);
        }
        if (c.golpe > 0) {
            float g = c.golpe;
            c.golpe = 0;
            p.invulnerableTime = 0;
            p.hurt(p.damageSources().generic(), g);
        }
    }

    private static void premio(ServerPlayer p, Conexion c, Sesion s) {
        c.abiertos++;
        LogrosCromo.dar(p, "servidor_" + s.nivel);
        if (s.nivel == c.desbloqueado && s.nivel < Fortaleza.NIVELES - 1) {
            c.desbloqueado++;
            p.sendSystemMessage(Component.literal("Nuevo servidor al alcance: " + Ciber.SERVIDORES[c.desbloqueado]).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        LootTable t = p.server.reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, VoltajeCromo.rl("ciber/servidor_" + s.nivel)));
        LootParams q = new LootParams.Builder(p.serverLevel()).withParameter(LootContextParams.ORIGIN, p.position()).withParameter(LootContextParams.THIS_ENTITY, p).create(LootContextParamSets.CHEST);
        for (ItemStack x : t.getRandomItems(q))
            p.getInventory().placeItemBackInInventory(x);
    }

    private static void quitarCuerpo(ServerPlayer p, Conexion c) {
        if (c.cuerpo != null)
            for (ServerLevel l : p.server.getAllLevels()) {
                Entity e = l.getEntity(c.cuerpo);
                if (e != null)
                    e.discard();
            }
        c.cuerpo = null;
    }

    private static void cerrar(Sesion s) {
        s.cerrar();
        ABIERTAS.remove(s.plano.celda);
    }

    // ------------------------------------------------------------------ cada tick

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            Conexion c = Conexion.de(p);
            if (c.entrando > 0) {
                if (!p.isAlive() || p.isPassenger() || p.hurtTime > 0) {
                    c.entrando = 0;
                    EfectoPayload.enviar(p, EfectoPayload.DESCONEXION, 1);
                    p.displayClientMessage(Component.literal("Conexión cancelada").withStyle(ChatFormatting.GOLD), true);
                } else if (--c.entrando == 0)
                    entrar(p);
            } else if (c.dentro)
                vigilar(server, p, c);
        }
        for (Sesion s : List.copyOf(ABIERTAS.values())) {
            s.tick();
            if (s.jugadores.isEmpty() && s.reloj > 20)
                cerrar(s);
        }
    }

    private static void vigilar(MinecraftServer server, ServerPlayer p, Conexion c) {
        if (c.fuera != 0) {
            boolean bien = c.fuera > 0;
            c.fuera = 0;
            volver(p, bien, c.motivo);
            return;
        }
        // se quedó dentro al cerrarse el juego, o lo ha sacado una orden
        if (c.sesion == null) {
            volver(p, false, "Se ha cortado la conexión");
            return;
        }
        if (!Ciber.es(p.level())) {
            devolver(p, false, "Se ha cortado la conexión");
            return;
        }
        if (p.tickCount % 20 == 0) {
            ServerLevel casa = server.getLevel(c.mundo);
            BlockPos b = c.sillon != null ? c.sillon.pos() : BlockPos.containing(c.x, c.y, c.z);
            if (casa != null)
                casa.getChunkSource().addRegionTicket(BILLETE, new ChunkPos(b), 2, b);
            if (p.getFoodData().getFoodLevel() < 20)
                p.getFoodData().setFoodLevel(20);
        }
        if (c.sillon != null) {
            ServerLevel l = server.getLevel(c.sillon.dimension());
            if (l != null && l.isLoaded(c.sillon.pos())) {
                if (!(l.getBlockEntity(c.sillon.pos()) instanceof SillonRedBlockEntity x))
                    volver(p, false, "Alguien ha roto el sillón");
                else if (!x.gastar(p))
                    volver(p, false, "El sillón se ha quedado sin energía");
            }
        }
    }

    /** Le han dado a su cuerpo. */
    public static void tocado(MinecraftServer server, UUID quien, float dano) {
        ServerPlayer p = server.getPlayerList().getPlayer(quien);
        if (p == null)
            return;
        Conexion c = Conexion.de(p);
        c.golpe += dano;
        c.sacar(false, "¡Alguien le ha hecho daño a tu cuerpo!");
    }

    public static void abrirNodo(ServerPlayer p, BlockPos b) {
        Conexion c = Conexion.de(p);
        if (c.sesion != null)
            c.sesion.abrir(p, b);
    }

    public static void resolver(ServerPlayer p, List<Integer> casillas) {
        Conexion c = Conexion.de(p);
        if (c.sesion != null)
            c.sesion.resolver(p, casillas);
    }

    // ------------------------------------------------------------------ que no se pierda nada

    /** En la red no se muere: te echa. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void muerte(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && Conexion.de(p).dentro) {
            event.setCanceled(true);
            p.setHealth(1);
            Conexion.de(p).sacar(false, "Te han borrado de la red");
        }
    }

    @SubscribeEvent
    public static void tirar(ItemTossEvent event) {
        if (event.getEntity().getItem().getItem() instanceof ProgramaItem && !event.getPlayer().level().isClientSide) {
            event.setCanceled(true);
            event.getPlayer().getInventory().add(event.getEntity().getItem());
        }
    }

    @SubscribeEvent
    public static void cambia(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && !event.getTo().equals(Ciber.MUNDO) && Conexion.de(p).dentro && event.getFrom().equals(Ciber.MUNDO))
            p.server.tell(new net.minecraft.server.TickTask(p.server.getTickCount(), () -> devolver(p, false, null)));
    }

    /** Se va del juego: su cuerpo desaparece, y al volver se despierta donde estaba. */
    @SubscribeEvent
    public static void irse(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p))
            return;
        Conexion c = Conexion.de(p);
        c.entrando = 0;
        quitarCuerpo(p, c);
        if (c.sesion != null) {
            c.sesion.jugadores.remove(p.getUUID());
            c.sesion = null;
        }
    }

    @SubscribeEvent
    public static void parar(ServerStoppedEvent event) {
        ABIERTAS.clear();
    }
}

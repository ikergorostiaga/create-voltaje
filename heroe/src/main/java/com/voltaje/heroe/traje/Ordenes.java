package com.voltaje.heroe.traje;

import com.voltaje.heroe.HeroeItems;
import com.voltaje.heroe.HeroeRegistro;
import com.voltaje.heroe.Logros;
import com.voltaje.heroe.red.Red;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Lo que piden las teclas del traje. */
public final class Ordenes {

    public static final int LLAMAR = 0, RAPIDO = 1, DISPARO = 2, LLAMA = 3, UNIRRAYO = 4, MISILES = 5, CENTINELA = 6, VISOR = 7;

    private Ordenes() {
    }

    private static void avisar(ServerPlayer p, String que) {
        p.displayClientMessage(Component.literal(que).withStyle(ChatFormatting.AQUA), true);
    }

    public static void cumplir(ServerPlayer p, int que, int dato) {
        if (!p.isAlive() || p.isSpectator())
            return;
        if (que == LLAMAR) {
            llamar(p);
            return;
        }
        Puesto x = Puesto.listo(p);
        if (que == CENTINELA) {
            centinela(p, x);
            return;
        }
        if (x == null)
            return;
        switch (que) {
            case RAPIDO -> {
                boolean si = dato == 1 && x.energia() > 0 && p.getAbilities().mayfly && !p.isPassenger();
                if (si != x.rapido) {
                    x.rapido = si;
                    x.avisar();
                    if (si)
                        Armas.sonar(p, HeroeRegistro.SON_DESPEGUE.get(), 1.2f, 0.9f + p.getRandom().nextFloat() * 0.2f);
                }
            }
            case DISPARO -> Armas.disparar(p, x, Math.clamp(dato & 0xFF, 0, 100) / 100f, (dato & 256) != 0);
            case LLAMA -> Armas.llama(p, x);
            case UNIRRAYO -> {
                if (dato == 0) {
                    if (x.unirrayo > 0) {
                        x.unirrayo = 0;
                        x.avisar();
                    }
                } else if (!x.tiene(Modulo.UNIRRAYO))
                    avisar(p, "A este traje le falta el módulo de unirrayo");
                else if (x.chorro > 0)
                    avisar(p, "El unirrayo se está enfriando: " + (x.chorro + 19) / 20 + " s");
                else if (x.energia() < 20_000)
                    avisar(p, "No queda energía para el unirrayo");
                else if (x.unirrayo == 0) {
                    x.unirrayo = 1;
                    x.avisar();
                    Armas.sonar(p, HeroeRegistro.SON_UNIRRAYO_CARGA.get(), 1.2f, 1);
                }
            }
            case MISILES -> {
                if (!x.tiene(Modulo.MISILES))
                    avisar(p, "A este traje le falta el módulo de micromisiles");
                else if (x.misiles > 0)
                    avisar(p, "Recargando los misiles: " + (x.misiles + 19) / 20 + " s");
                else
                    Armas.salva(p, x);
            }
            case VISOR -> {
                x.abierto = !x.abierto;
                x.avisar();
                Armas.sonar(p, HeroeRegistro.SON_VISERA.get(), 0.7f, x.abierto ? 1.1f : 0.9f);
            }
            default -> {
            }
        }
    }

    /** Si lo lleva, se lo quita; si no, lo llama. */
    public static void llamar(ServerPlayer p) {
        Puesto x = Puesto.de(p);
        if (x.lleva()) {
            if (!x.listo())
                return;
            if (!p.onGround() && !p.isInWater() && p.level().getBlockState(p.blockPosition().below()).isAir() && p.level().getBlockState(p.blockPosition().below(2)).isAir()) {
                avisar(p, "Baja al suelo para quitarte el traje");
                return;
            }
            x.quitar(p);
            return;
        }
        if (p.isPassenger())
            return;
        boolean tiene = p.getInventory().contains(s -> s.is(HeroeItems.BRAZALETE.get()));
        // sin brazalete, el que lleve en la mochila se abre igual
        if (!tiene) {
            for (ItemStack s : p.getInventory().items)
                if (s.getItem() instanceof TrajeItem && TrajeItem.chapa(s) > 0) {
                    ItemStack este = s.copy();
                    s.setCount(0);
                    x.poner(p, este, Puesto.MALETA, null);
                    return;
                }
            avisar(p, "Para llamar al traje hace falta el Brazalete");
            return;
        }
        ServerLevel l = p.serverLevel();
        // el centinela propio que ande cerca vuelve el primero
        CentinelaEntity c = CentinelaEntity.de(p, 200);
        if (c != null) {
            Vec3 de = c.position();
            ItemStack s = c.recoger();
            volando(p, s, de, null);
            return;
        }
        BlockPos sitio = Garaje.de(l).buscar(l, p.blockPosition());
        if (sitio == null || !(l.getBlockEntity(sitio) instanceof GuardaTraje g)) {
            avisar(p, "No hay ningún traje en condiciones guardado en este mundo");
            return;
        }
        ItemStack s = g.sacarTraje();
        volando(p, s, sitio.getCenter().add(0, 1, 0), sitio);
    }

    /** Llega por piezas desde allí; si está muy lejos, se ve caer del cielo en esa dirección. */
    public static void volando(ServerPlayer p, ItemStack s, Vec3 de, BlockPos casa) {
        Vec3 d = de.subtract(p.position());
        boolean lejos = d.length() > 48;
        Vec3 desde = lejos ? p.position().add(new Vec3(d.x, 0, d.z).normalize().scale(36)).add(0, 26, 0) : de;
        Puesto x = Puesto.de(p);
        x.poner(p, s, lejos ? Puesto.CIELO : Puesto.VOLANDO, desde);
        x.casa = casa;
        x.avisar();
        Armas.sonar(p, HeroeRegistro.SON_LLAMADA.get(), 1, 1);
        Red.decir(p, lejos ? "El traje viene de camino" : "Recibido. Montando", 0x8AE8FF);
        Logros.dar(p, "llamada");
    }

    private static void centinela(ServerPlayer p, Puesto x) {
        if (x == null) {
            CentinelaEntity c = CentinelaEntity.de(p, 64);
            if (c != null)
                c.cambiar(p);
            return;
        }
        if (!x.tiene(Modulo.CENTINELA)) {
            avisar(p, "A este traje le falta el módulo centinela");
            return;
        }
        if (x.energia() <= 0)
            return;
        CentinelaEntity.salir(p, x);
    }
}

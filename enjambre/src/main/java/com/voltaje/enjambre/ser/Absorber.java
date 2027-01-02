package com.voltaje.enjambre.ser;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.Logros;
import com.voltaje.enjambre.base.MuroBlock;
import com.voltaje.enjambre.base.PuertaBlock;
import com.voltaje.enjambre.red.Red;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** Meterse cosas en el cuerpo: lo que lleva en la mano, lo que hay tirado, el bloque que mira o la energía de una máquina. */
public final class Absorber {

    /** La energía que hace falta para un punto de masa. */
    public static final int FE = 1_000;
    private static final Tiers[] GARRAS = { Tiers.WOOD, Tiers.STONE, Tiers.IRON, Tiers.DIAMOND, Tiers.NETHERITE };

    private Absorber() {
    }

    /** ¿La garra de ese nivel saca algo de ese bloque? */
    public static boolean puede(BlockState st, int garra) {
        return !st.is(GARRAS[garra].getIncorrectBlocksForDrops());
    }

    /** Los ticks que tarda en deshacerlo. */
    public static int tiempo(BlockGetter l, BlockPos q, BlockState st, Cuerpo c, int cuantos) {
        double t = 7 + 9 * Math.pow(Math.min(50, st.getDestroySpeed(l, q)), 0.7);
        if (!puede(st, c.nivel(Habilidad.GARRA)))
            t *= 2;
        t *= Math.min(4, 1 + 0.1 * (cuantos - 1));
        return Math.max(3, (int) Math.round(t / (1 + 0.45 * c.nivel(Habilidad.VORACIDAD))));
    }

    public static Devorar modo(Player p, Cuerpo c) {
        return p.isShiftKeyDown() ? Devorar.UNO : Devorar.de(c);
    }

    private static void parar(Cuerpo c) {
        if (c.blanco != null || c.comiendo || c.enchufado || c.copiado >= 0)
            c.avisar();
        c.copiado = -1;
        c.blanco = null;
        c.avance = 0;
        c.comiendo = c.enchufado = false;
    }

    static void tick(ServerPlayer p, Cuerpo c) {
        if (!c.absorbe || !p.isAlive() || p.isSpectator() || !c.formado() || c.golpe > 0 || c.liquido || c.nucleo > 0 || c.calambre > 0) {
            parar(c);
            return;
        }
        if (p.tickCount % 9 == 0 && (c.blanco != null || c.comiendo || c.enchufado || c.copiado >= 0))
            Ataques.sonar(p, EnjambreRegistro.SON_ABSORBER.get(), 0.5f, 0.9f + p.getRandom().nextFloat() * 0.25f + (c.blanco == null ? 0 : 0.35f * c.avance / c.total));
        if (!p.getMainHandItem().isEmpty()) {
            mano(p, c);
            return;
        }
        ServerLevel l = p.serverLevel();
        if (c.sabe(Habilidad.COPIA) && copiar(p, c))
            return;
        c.copiado = -1;
        HitResult h = p.pick(p.blockInteractionRange(), 1, false);
        ItemEntity suelto = suelto(p, h);
        if (suelto != null) {
            comiendo(p, c, suelto.getItem(), suelto.position().add(0, 0.2, 0));
            if (suelto.getItem().isEmpty())
                suelto.discard();
            return;
        }
        if (h.getType() != HitResult.Type.BLOCK || !(h instanceof BlockHitResult b)) {
            parar(c);
            return;
        }
        BlockPos q = b.getBlockPos();
        BlockState st = l.getBlockState(q);
        if (st.hasBlockEntity()) {
            enchufe(l, p, c, q, b.getDirection());
            return;
        }
        if (!Devorar.comestible(l, q, st) || !p.mayBuild() || !l.mayInteract(p, q)) {
            parar(c);
            return;
        }
        c.comiendo = c.enchufado = false;
        if (!q.equals(c.blanco)) {
            c.blanco = q;
            c.cara = b.getDirection().get3DDataValue();
            c.avance = 0;
            c.total = p.hasInfiniteMaterials() ? 4 : tiempo(l, q, st, c, modo(p, c).zona(l, q, b.getDirection()).size());
            c.avisar();
        }
        if (++c.avance >= c.total)
            tragar(l, p, c, q, b.getDirection());
    }

    /** Ya está deshecho: desaparece y se queda dentro. */
    private static void tragar(ServerLevel l, ServerPlayer p, Cuerpo c, BlockPos q, Direction cara) {
        List<BlockPos> si = new ArrayList<>();
        List<Integer> que = new ArrayList<>();
        Devorar modo = modo(p, c);
        int troncos = 0;
        CuerpoEventos.picando = true;
        try {
            for (BlockPos x : modo.zona(l, q, cara)) {
                BlockState st = l.getBlockState(x);
                if (!Devorar.comestible(l, x, st) || !l.mayInteract(p, x) || CommonHooks.fireBlockBreak(l, p.gameMode.getGameModeForPlayer(), p, x, st).isCanceled())
                    continue;
                Alimento.Da d = Alimento.de(st);
                if (st.is(BlockTags.LOGS))
                    troncos++;
                // si es un trozo vivo de su base, que el nido no lo eche de menos. Y los de otro no dan nada: vuelven a crecer
                boolean suyo = !(st.getBlock() instanceof MuroBlock || st.getBlock() instanceof PuertaBlock) || MuroBlock.quitar(l, x, p);
                l.removeBlock(x, false);
                if (!suyo)
                    continue;
                Evolucion.recibir(p, c, d, 1);
                si.add(x);
                que.add(Block.getId(st));
            }
        } finally {
            CuerpoEventos.picando = false;
        }
        c.blanco = null;
        c.avance = 0;
        c.avisar();
        if (si.isEmpty())
            return;
        Red.devorado(l, p, si, que);
        Ataques.sonar(p, EnjambreRegistro.SON_DEVORAR.get(), 0.7f, si.size() > 1 ? 0.8f : 1 + p.getRandom().nextFloat() * 0.2f);
        if (modo == Devorar.ARBOL && troncos >= 4)
            Logros.dar(p, "arbol");
        if (modo == Devorar.TUNEL && si.size() >= 30)
            Logros.dar(p, "tunel");
    }

    // ------------------------------------------------------------------ criaturas

    /** Con la mano vacía y una criatura delante, se queda con cómo es. A ella no le pasa nada. */
    private static boolean copiar(ServerPlayer p, Cuerpo c) {
        net.minecraft.world.phys.Vec3 ojo = p.getEyePosition();
        if (!(Ataques.primero(p, ojo, ojo.add(p.getLookAngle().scale(Math.max(4, p.entityInteractionRange() + 1))), e -> e instanceof net.minecraft.world.entity.Mob m && m.isAlive(), 0.3f) instanceof net.minecraft.world.phys.EntityHitResult e))
            return false;
        net.minecraft.world.entity.LivingEntity v = (net.minecraft.world.entity.LivingEntity) e.getEntity();
        Forma f = Forma.de(v.getType(), p.level());
        if (f == null || c.criaturas.contains(f.id)) {
            parar(c);
            aviso(p, c, f == null ? "Eso es demasiado para nosotros" : "Eso ya sabemos serlo");
            return true;
        }
        if (c.copiado != v.getId()) {
            parar(c);
            c.copiado = v.getId();
            c.total = c.nivel(Habilidad.COPIA) >= 2 ? 25 : 55;
            c.avisar();
        }
        if (++c.avance >= c.total) {
            Formas.aprender(p, c, v, true);
            Red.efecto(p.serverLevel(), Red.TRAGA, p, v.getBoundingBox().getCenter(), v.getBbWidth(), c.color);
            parar(c);
        }
        return true;
    }

    // ------------------------------------------------------------------ objetos

    /** Lo que no conviene tragarse sin querer: lo encantado, lo que guarda cosas o energía, y lo que tiene nombre. */
    public static boolean valioso(ItemStack s) {
        var dentro = s.get(DataComponents.CONTAINER);
        return s.isEnchanted() || s.has(DataComponents.CUSTOM_NAME) || dentro != null && dentro.nonEmptyItems().iterator().hasNext() || ObjetoConEnergia.energia(s) > 0;
    }

    private static void mano(ServerPlayer p, Cuerpo c) {
        ItemStack s = p.getMainHandItem();
        if (valioso(s) && !p.isShiftKeyDown()) {
            aviso(p, c, "Eso parece importante. Agáchate si de verdad quieres absorberlo");
            parar(c);
            return;
        }
        if (Alimento.de(s) == null) {
            aviso(p, c, "Eso no nos sirve para nada");
            parar(c);
            return;
        }
        comiendo(p, c, s, p.getEyePosition().add(p.getLookAngle().scale(0.7)).add(0, -0.3, 0));
    }

    private static void comiendo(ServerPlayer p, Cuerpo c, ItemStack s, Vec3 donde) {
        if (c.blanco != null || !c.comiendo) {
            c.blanco = null;
            c.enchufado = false;
            c.comiendo = true;
            c.avance = 0;
            c.avisar();
        }
        int cada = Math.max(1, 5 - c.nivel(Habilidad.VORACIDAD));
        if (++c.avance < cada + 3)
            return;
        c.avance = 3;
        Alimento.Da d = Alimento.de(s);
        if (d == null)
            return;
        ItemStack uno = s.copyWithCount(1);
        int n = s.getCount() > 16 ? 2 : 1;
        if (!p.hasInfiniteMaterials() || s != p.getMainHandItem())
            s.shrink(n);
        Evolucion.recibir(p, c, d, n);
        p.serverLevel().sendParticles(new ItemParticleOption(ParticleTypes.ITEM, uno), donde.x, donde.y, donde.z, 5, 0.1, 0.1, 0.1, 0.05);
        Ataques.sonar(p, EnjambreRegistro.SON_DEVORAR.get(), 0.35f, 1.4f + p.getRandom().nextFloat() * 0.3f);
        if (s.isEmpty())
            parar(c);
    }

    /** Un objeto tirado cerca de donde mira, si le sirve. */
    @Nullable
    private static ItemEntity suelto(ServerPlayer p, HitResult h) {
        Vec3 ojo = p.getEyePosition(), fin = h.getType() == HitResult.Type.MISS ? ojo.add(p.getLookAngle().scale(p.blockInteractionRange())) : h.getLocation();
        ItemEntity mejor = null;
        double cerca = 1e9;
        for (ItemEntity e : p.level().getEntitiesOfClass(ItemEntity.class, new AABB(ojo, fin).inflate(0.5))) {
            if (!e.isAlive() || Alimento.de(e.getItem()) == null || valioso(e.getItem()))
                continue;
            AABB caja = e.getBoundingBox().inflate(0.25);
            double d = caja.contains(ojo) ? 0 : caja.clip(ojo, fin).map(v -> v.distanceToSqr(ojo)).orElse(1e9);
            if (d < cerca) {
                cerca = d;
                mejor = e;
            }
        }
        return mejor;
    }

    // ------------------------------------------------------------------ energía

    private static void enchufe(ServerLevel l, ServerPlayer p, Cuerpo c, BlockPos q, Direction cara) {
        IEnergyStorage e = l.getCapability(Capabilities.EnergyStorage.BLOCK, q, cara);
        if (e == null)
            e = l.getCapability(Capabilities.EnergyStorage.BLOCK, q, null);
        int n = c.nivel(Habilidad.CONDUCTOR);
        if (e == null || !e.canExtract() || e.getEnergyStored() <= 0 || n == 0) {
            aviso(p, c, e != null && e.getEnergyStored() > 0 && n == 0 ? "Aquí dentro hay energía. Con cobre y redstone aprenderíamos a beberla" : "Eso es una máquina o guarda cosas. Rómpelo con la mano si lo quieres");
            parar(c);
            return;
        }
        if (c.masa >= c.max() - 0.01f) {
            parar(c);
            return;
        }
        if (!c.enchufado || !q.equals(c.blanco)) {
            c.comiendo = false;
            c.enchufado = true;
            c.blanco = q;
            c.cara = cara.get3DDataValue();
            c.avance = 0;
            c.total = 20;
            c.avisar();
        }
        c.avance = Math.min(c.total, c.avance + 1);
        int fe = e.extractEnergy(Math.min(n == 1 ? 250 : 800, Math.round((c.max() - c.masa) * FE) + 1), false);
        c.ganar((float) fe / FE);
        if (fe > 0)
            Logros.dar(p, "energia");
    }

    /** Un aviso que no se repite todo el rato. */
    private static void aviso(ServerPlayer p, Cuerpo c, String que) {
        if (p.tickCount - c.avisada < 0 || p.tickCount - c.avisada > 70) {
            c.avisada = p.tickCount;
            Cuerpo.decir(p, que);
        }
    }
}

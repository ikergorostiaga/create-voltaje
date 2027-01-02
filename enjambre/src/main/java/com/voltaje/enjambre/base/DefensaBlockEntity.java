package com.voltaje.enjambre.base;

import java.util.List;

import javax.annotation.Nullable;

import com.voltaje.enjambre.nido.NidoBlockEntity;
import com.voltaje.enjambre.ser.CriaEntity;
import com.voltaje.enjambre.ser.Cuerpo;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Lo común al tentáculo y al escupidor: buscan un monstruo a la vista, lo siguen y atacan, gastando masa y energía del nido. */
public abstract class DefensaBlockEntity extends EdificioBlockEntity {

    /** Cuántos ataques lleva (para que el dibujo sepa que empieza otro) y a quién. */
    public int serie = 0, blanco = -1;
    /** El tick del ataque en curso, o -1. */
    protected int ataque = -1, descanso = 0;
    public boolean sinMasa = false;
    /** Solo para el dibujo: por dónde va el ataque, hacia dónde mira y el último sitio del blanco. */
    public int dibujo = -1;
    public float gira = 0, giraAntes = 0, cabecea = 0, cabeceaAntes = 0;
    public Vec3 sitio = Vec3.ZERO;
    private int vista = 0;

    protected DefensaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public abstract int alcance();

    /** Lo que dura un ataque, el tick en el que pega y lo que espera hasta el siguiente. */
    public abstract int dura();

    protected abstract int daEn();

    protected abstract int espera();

    public abstract float masaPorGolpe();

    public abstract float dano();

    /** De dónde sale el golpe, para ver si hay algo en medio. */
    protected abstract Vec3 boca();

    protected abstract void golpear(ServerLevel l, LivingEntity v);

    protected boolean vale(LivingEntity v) {
        return v instanceof Enemy && v.isAlive() && !v.isInvulnerable() && !(v instanceof CriaEntity) && Cuerpo.alien(v) == null;
    }

    @Nullable
    private LivingEntity buscar(ServerLevel l) {
        LivingEntity mejor = null;
        double d = alcance() * alcance();
        for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition).inflate(alcance()), this::vale)) {
            double q = v.distanceToSqr(worldPosition.getCenter());
            if (q < d && ve(l, v)) {
                d = q;
                mejor = v;
            }
        }
        return mejor;
    }

    private boolean ve(ServerLevel l, LivingEntity v) {
        Vec3 a = boca(), b = v.getBoundingBox().getCenter();
        return l.clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, v)).getType() == HitResult.Type.MISS;
    }

    @Override
    protected boolean trabajar(ServerLevel l, NidoBlockEntity n) {
        if (ataque >= 0) {
            ataque++;
            if (ataque == daEn() && l.getEntity(blanco) instanceof LivingEntity v && v.isAlive() && v.distanceToSqr(worldPosition.getCenter()) < (alcance() + 3) * (alcance() + 3))
                golpear(l, v);
            if (ataque < dura())
                return true;
            ataque = -1;
            descanso = espera();
        }
        if (--descanso > 0 || ticks % 4 != 0)
            return trabaja;
        LivingEntity v = buscar(l);
        sinMasa = v != null && n.masa < masaPorGolpe() + 1;
        if (v == null || sinMasa || !gastar(n, 400)) {
            blanco = -1;
            return false;
        }
        n.masa -= masaPorGolpe();
        blanco = v.getId();
        serie++;
        ataque = 0;
        sendData();
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level.isClientSide)
            return;
        if (vista != serie) {
            dibujo = vista == 0 && serie > 1 ? -1 : 0;
            vista = serie;
        } else if (dibujo >= 0 && ++dibujo > dura())
            dibujo = -1;
        giraAntes = gira;
        cabeceaAntes = cabecea;
        float g, c;
        if (level.getEntity(blanco) instanceof LivingEntity v && v.isAlive()) {
            sitio = v.getBoundingBox().getCenter();
            Vec3 d = sitio.subtract(boca());
            g = (float) Math.atan2(d.x, d.z);
            c = (float) Math.atan2(d.y, d.horizontalDistance());
        } else {
            g = gira + 0.02f * (float) Math.sin(ticks * 0.013f);
            c = 0.1f + 0.1f * (float) Math.sin(ticks * 0.03f);
        }
        float dg = (float) Math.IEEEremainder(g - gira, Math.PI * 2);
        gira += dg * 0.25f;
        cabecea += (c - cabecea) * 0.25f;
    }

    /** En las ayudas con dibujos: mira hacia ahí de golpe. */
    public void apunta(Vec3 a) {
        sitio = a;
        Vec3 d = a.subtract(boca());
        gira = giraAntes = (float) Math.atan2(d.x, d.z);
        cabecea = cabeceaAntes = (float) Math.atan2(d.y, d.horizontalDistance());
    }

    /** Por dónde va el ataque, de 0 a 1. */
    public float golpe(float pt) {
        return dibujo < 0 ? 0 : Math.clamp((dibujo + pt) / dura(), 0, 1);
    }

    @Override
    public void pedir(ServerPlayer p, int que, int dato, ItemStack cosa) {
    }

    @Nullable
    @Override
    public Component pega() {
        Component p = super.pega();
        return p == null && sinMasa ? Component.translatable("defensa.voltaje_enjambre.sin_masa") : p;
    }

    @Override
    public Component informe() {
        return Component.translatable("defensa.voltaje_enjambre." + (blanco >= 0 ? "ataca" : "vigila"), alcance());
    }

    @Override
    protected void gafas(List<Component> t) {
        t.add(Component.literal("    ").append(informe().copy().withStyle(blanco >= 0 ? ChatFormatting.RED : ChatFormatting.GRAY)));
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.write(t, r, cliente);
        if (!cliente)
            return;
        t.putInt("Serie", serie);
        t.putInt("Blanco", blanco);
        t.putBoolean("SinMasa", sinMasa);
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.read(t, r, cliente);
        if (!cliente)
            return;
        serie = t.getInt("Serie");
        blanco = t.getInt("Blanco");
        sinMasa = t.getBoolean("SinMasa");
    }
}

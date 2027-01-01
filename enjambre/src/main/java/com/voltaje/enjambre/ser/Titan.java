package com.voltaje.enjambre.ser;

import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.Logros;
import com.voltaje.enjambre.red.Red;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** La forma titán: todo el enjambre de golpe, casi seis bloques de alto. Gasta masa sin parar y, cuando se acaba, vuelve a ser el de siempre. */
public final class Titan {

    public static final float TALLA = 3.2f;
    /** La masa que hace falta, la que cuesta ponerse y la mínima para aguantar. */
    public static final float HACE_FALTA = 160, COSTE = 40, MINIMA = 45;
    /** Lo que gasta en cada tick, según el nivel. */
    private static final float[] GASTA = { 0, 0.16f, 0.09f };
    /** Los dos golpes, con lo que gastan y lo que tardan: el puñetazo y, agachado, el pisotón. */
    private static final int PUNO = 30, PISOTON = 45;

    private Titan() {
    }

    public static boolean cambiar(ServerPlayer p, Cuerpo c) {
        if (c.titan) {
            volver(p, c);
            return true;
        }
        if (!c.sabe(Habilidad.TITAN) || !c.formado() || c.nucleo > 0 || p.isPassenger() || c.calambre > 0)
            return false;
        if (c.masa < HACE_FALTA && !p.hasInfiniteMaterials()) {
            Cuerpo.decir(p, "Para ser un titán hacen falta " + (int) HACE_FALTA + " de masa");
            Ataques.sonar(p, EnjambreRegistro.SON_VACIO.get(), 0.8f, 0.8f);
            return false;
        }
        var d = EntityDimensions.scalable(0.6f, 1.8f).scale(TALLA);
        if (!p.level().noCollision(p, d.makeBoundingBox(p.position()).deflate(0.25, 0, 0.25).setMinY(p.getY() + 1.6))) {
            Cuerpo.decir(p, "Aquí no cabe un titán");
            return false;
        }
        Ataques.soltar(p, c);
        c.liquido = false;
        c.criatura = "";
        c.titan = true;
        c.golpe = 0;
        if (!p.hasInfiniteMaterials())
            c.masa -= COSTE;
        c.medir(p);
        CuerpoEventos.fuerza(p, c);
        Red.efecto(p.serverLevel(), Red.ONDA, p, p.position(), 9, c.color);
        Ataques.sonar(p, EnjambreRegistro.SON_TITAN.get(), 2, 1);
        Logros.dar(p, "titan");
        c.avisar();
        return true;
    }

    public static void volver(ServerPlayer p, Cuerpo c) {
        if (!c.titan)
            return;
        c.titan = false;
        c.golpe = 0;
        CuerpoEventos.fuerza(p, c);
        Red.efecto(p.serverLevel(), Red.SALPICA, p, p.position(), 2.5f, c.color);
        Ataques.sonar(p, EnjambreRegistro.SON_LIQUIDO.get(), 1.5f, 0.5f);
        c.avisar();
    }

    static void tick(ServerPlayer p, Cuerpo c) {
        if (!c.titan)
            return;
        if (c.nucleo > 0 || c.liquido || !c.criatura.isEmpty() || !c.sabe(Habilidad.TITAN)) {
            volver(p, c);
            return;
        }
        p.fallDistance = Math.min(p.fallDistance, 3);
        if (!p.hasInfiniteMaterials())
            c.masa = Math.max(0, c.masa - GASTA[c.nivel(Habilidad.TITAN)]);
        if (c.masa < MINIMA) {
            Cuerpo.decir(p, "No queda masa para seguir siendo tan grande");
            volver(p, c);
            return;
        }
        if (p.getScale() < TALLA * 0.7f)
            return;
        ServerLevel l = p.serverLevel();
        // lo que pisa, lo aplasta
        if (p.tickCount % 6 == 0) {
            AABB pies = p.getBoundingBox().inflate(0.5, 0, 0.5).setMaxY(p.getY() + 1.6);
            int n = 0;
            for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, pies, v -> Ataques.vale(p, v) && v.getBbHeight() < 3 && v instanceof net.minecraft.world.entity.monster.Enemy))
                if (Ataques.herir(p, v, 9, Ataques.llano(p), 0.5, 0.15))
                    n++;
            if (n > 0) {
                Ataques.sonar(p, EnjambreRegistro.SON_MARTILLO.get(), 0.7f, 1.4f);
                Logros.dar(p, "aplastar");
            }
        }
        // atraviesa las copas de los árboles y lo que se rompe con soplar
        if (p.tickCount % 3 == 0 && l.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) && p.mayBuild())
            for (BlockPos q : BlockPos.betweenClosed(BlockPos.containing(p.getX() - 1.6, p.getY() + 0.2, p.getZ() - 1.6), BlockPos.containing(p.getX() + 1.6, p.getY() + 6, p.getZ() + 1.6))) {
                BlockState st = l.getBlockState(q);
                if (!st.isAir() && (st.is(BlockTags.LEAVES) || st.is(BlockTags.REPLACEABLE_BY_TREES) || st.is(net.minecraft.world.level.block.Blocks.COBWEB)) && st.getFluidState().isEmpty() && l.mayInteract(p, q))
                    l.destroyBlock(q, st.is(BlockTags.LEAVES), p);
            }
    }

    /** El botón derecho: un puñetazo que levanta el suelo o, agachado, un pisotón alrededor. */
    static boolean boton(ServerPlayer p, Cuerpo c) {
        if (!p.isAlive() || !p.getMainHandItem().isEmpty() || c.golpe > 0 || c.enfriaForma > 0 || p.getScale() < TALLA * 0.7f)
            return false;
        boolean pisa = p.isShiftKeyDown();
        float gasta = pisa ? 12 : 6;
        if (!p.hasInfiniteMaterials() && c.masa < gasta + MINIMA) {
            Cuerpo.decir(p, "No nos queda masa para eso. Absorbe algo");
            return false;
        }
        if (!p.hasInfiniteMaterials())
            c.masa -= gasta;
        c.enfriaForma = pisa ? PISOTON : PUNO;
        if (pisa)
            golpear(p, c, p.position(), 9, 22, true);
        else
            c.golpe = 1;
        c.avisar();
        return true;
    }

    static void golpear(ServerPlayer p, Cuerpo c, Vec3 q, double radio, float dano, boolean corona) {
        ServerLevel l = p.serverLevel();
        if (c.nivel(Habilidad.TITAN) >= 2)
            dano *= 1.4f;
        for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, new AABB(q, q).inflate(radio, 5, radio), v -> Ataques.vale(p, v))) {
            Vec3 d = v.position().subtract(q);
            double lejos = Math.max(0, d.horizontalDistance() - v.getBbWidth() / 2);
            if (lejos > radio)
                continue;
            float k = (float) Math.clamp(1 - lejos / radio * 0.6, 0.35, 1);
            Ataques.herir(p, v, dano * k, d.horizontalDistance() < 0.1 ? Ataques.llano(p) : new Vec3(d.x, 0, d.z).normalize(), 1.8 * k, 0.8 * k);
        }
        Red.efecto(l, Red.MARTILLO, p, q, (float) radio, c.color);
        Red.efecto(l, Red.ONDA, p, q, (float) radio, c.color);
        BlockState bajo = l.getBlockState(BlockPos.containing(q.x, p.getY() - 0.2, q.z));
        if (!bajo.isAir())
            l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, bajo), q.x, p.getY() + 0.2, q.z, 160, radio * 0.4, 0.2, radio * 0.4, 0.5);
        Ataques.sonar(p, EnjambreRegistro.SON_MARTILLO.get(), 2.5f, 0.55f);
        if (corona)
            for (int i = 0; i < 22; i++) {
                double a = Math.PI * 2 * i / 22, x = q.x + Math.cos(a) * 6.5, z = q.z + Math.sin(a) * 6.5;
                Double s = Ataques.suelo(l, x, p.getY(), z);
                if (s != null)
                    c.brotes.add(new Ataques.Brote(x, s, z, p.tickCount + 4, 1.9f, 12));
            }
    }
}

package com.voltaje.planeta.desastre;

import org.jetbrains.annotations.Nullable;

import com.voltaje.planeta.PlanetaRegistro;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Un tornado: cruza el campo en una línea que serpentea. Aquí se lleva la cuenta de dónde está; donde hay jugadores cerca, además se ve. */
public class Tornado extends Desastre {

    /** Lo que recorre antes de llegar a donde va, y otro tanto después. */
    public static final double CAMINO = 170;

    @Nullable
    private TornadoEntity entidad;
    private double tuerce = 0;
    /** Lo que lleva recorrido: se acaba al hacer el camino entero. */
    private double andado = 0;
    private boolean lluvia = false;
    /** Sin cambiar el tiempo del mundo: para las pruebas, que comparten el cielo con otras. */
    public boolean seco = false;

    public Tornado(int fuerza, int espera, Vec3 sitio, Vec3 meta, double rumbo) {
        super(Tipo.TORNADO, fuerza, espera, sitio, meta, rumbo);
    }

    /** Para los que nacen ya cerca de donde van: no hace falta que lleguen de tan lejos. */
    public void cerca() {
        andado = CAMINO - sitio.subtract(meta).horizontalDistance();
    }

    public double rapidez() {
        return 0.17 + fuerza * 0.025;
    }

    @Override
    public double alcance() {
        return TornadoEntity.alcance(fuerza);
    }

    @Override
    protected void antes(ServerLevel l) {
        // el cielo se pone negro poco antes
        if (espera == 1100)
            tormenta(l);
    }

    private void tormenta(ServerLevel l) {
        if (!seco && l.dimensionType().hasSkyLight() && l.dimension() == net.minecraft.world.level.Level.OVERWORLD) {
            l.setWeatherParameters(0, 6000, true, true);
            lluvia = true;
        }
    }

    @Override
    protected void empezar(ServerLevel l) {
        sitio = Desastres.suelo(l, sitio);
        tormenta(l);
    }

    @Override
    protected boolean seguir(ServerLevel l) {
        tuerce = Mth.clamp(tuerce + (l.random.nextDouble() - 0.5) * 0.0022, -0.006, 0.006);
        // serpentea, pero sin olvidarse de adónde iba hasta que lo ha pasado
        if (andado < CAMINO) {
            double quiere = Math.atan2(meta.z - sitio.z, meta.x - sitio.x);
            if (sitio.subtract(meta).horizontalDistance() > 60)
                tuerce += Mth.clamp(Mth.wrapDegrees((float) ((quiere - rumbo) * Mth.RAD_TO_DEG)) * Mth.DEG_TO_RAD, -0.4, 0.4) * 0.0012;
        }
        rumbo += tuerce;
        double v = rapidez();
        andado += v;
        Vec3 p = sitio.add(Math.cos(rumbo) * v, 0, Math.sin(rumbo) * v);
        BlockPos b = BlockPos.containing(p);
        if (l.isLoaded(b)) {
            double y = TornadoEntity.piso(l, b);
            p = new Vec3(p.x, Mth.lerp(0.12, sitio.y, y), p.z);
        }
        sitio = p;
        boolean acaba = andado > CAMINO * 1.7;
        if (entidad == null || entidad.isRemoved()) {
            entidad = null;
            if (!acaba && l.isPositionEntityTicking(b)) {
                entidad = PlanetaRegistro.TORNADO.get().create(l);
                entidad.preparar(fuerza, false);
                entidad.moveTo(sitio.x, sitio.y, sitio.z);
                l.addFreshEntity(entidad);
            }
        } else {
            entidad.setPos(sitio);
            entidad.rumbo = rumbo;
        }
        if (acaba) {
            quitar(l);
            return true;
        }
        return false;
    }

    @Override
    public void quitar(ServerLevel l) {
        if (entidad != null && !entidad.isRemoved())
            entidad.deshacer();
        entidad = null;
        if (lluvia)
            l.setWeatherParameters(6000, 0, false, false);
    }
}

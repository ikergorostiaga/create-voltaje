package com.voltaje.enjambre.ser;

import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.Logros;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

/** Aprender: las materias nuevas, los niveles del árbol y convertirse en una cosa o en la otra. */
public final class Evolucion {

    private Evolucion() {
    }

    /** Le entra algo al cuerpo, tantas veces. */
    public static void recibir(ServerPlayer p, Cuerpo c, Alimento.Da d, int veces) {
        float antes = c.masa;
        boolean carne = d.materia() == Materia.ORGANICO;
        c.ganar(d.masa() * veces * (carne ? 1 + 0.35f * c.nivel(Habilidad.METABOLISMO) : 1));
        com.voltaje.enjambre.caza.Caza.comer(p, c, d.masa() * veces);
        if (antes < 100 && c.masa >= 100)
            Logros.dar(p, "crecer");
        if (antes < 400 && c.masa >= 400)
            Logros.dar(p, "enorme");
        Materia m = d.materia();
        if (m == null)
            return;
        c.materias[m.ordinal()] = Math.min(99_999, c.tiene(m) + d.cuanta() * veces);
        c.avisar();
        Logros.dar(p, "absorber");
        if (c.conoce(m))
            return;
        boolean podia = c.vistas != 0;
        c.vistas |= m.bit();
        MutableComponent s = Component.empty();
        boolean primera = true;
        for (Habilidad h : Habilidad.TODAS) {
            boolean usa = false;
            for (int i = 0; i < h.niveles(); i++)
                for (Habilidad.Coste k : h.coste(i))
                    usa |= k.materia() == m;
            if (usa)
                s.append(primera ? "" : ", ").append(h.texto());
            primera &= !usa;
        }
        Cuerpo.decir(p, m.texto().append(". Ahora sabemos lo que es. Sirve para: ").append(s));
        if (!podia)
            c.decir(90, "Toca la tecla C para ver en qué podemos convertirnos");
        Ataques.sonar(p, EnjambreRegistro.SON_APRENDER.get(), 0.8f, 1);
        int n = Integer.bitCount(c.vistas);
        if (n >= 8)
            Logros.dar(p, "ocho");
        if (n >= Materia.TODAS.length)
            Logros.dar(p, "todas");
    }

    /** Sube un nivel, si puede pagarlo. */
    public static boolean aprender(ServerPlayer p, Cuerpo c, Habilidad h) {
        int n = c.nivel(h);
        // en creativo no hace falta haber vencido a una reina
        if (h == Habilidad.TITAN && p.hasInfiniteMaterials() && (h.padre() == null || c.nivel(h.padre()) >= h.nivelPadre))
            c.reina = true;
        if (n >= h.niveles() || !c.abierta(h) || !c.alcanza(h) && !p.hasInfiniteMaterials())
            return false;
        if (!p.hasInfiniteMaterials())
            for (Habilidad.Coste k : h.coste(n))
                c.materias[k.materia().ordinal()] -= k.cuanto();
        c.niveles[h.ordinal()] = n + 1;
        // el primer ataque y el primer modo se quedan puestos, para poder probarlos ya
        for (Ataque a : Ataque.TODOS)
            if (a.habilidad == h && n == 0)
                c.ataque = a.ordinal();
        for (Devorar d : Devorar.TODOS)
            if (d.habilidad == h)
                c.modo = d.ordinal();
        if (h == Habilidad.VISION)
            c.vista = true;
        c.avisar();
        CuerpoEventos.fuerza(p, c);
        Ataques.sonar(p, EnjambreRegistro.SON_EVOLUCION.get(), 1, 1);
        Cuerpo.decir(p, h.texto().append((h.niveles() > 1 ? " " + (n + 1) : "") + ". ").append(h.explica(n + 1)));
        Logros.dar(p, "evolucion");
        int completas = 0;
        for (Habilidad x : Habilidad.TODAS)
            if (c.nivel(x) >= x.niveles())
                completas++;
        if (completas >= Habilidad.TODAS.length)
            Logros.dar(p, "perfecto");
        return true;
    }

    /** Las piezas le cubren y pasa a ser un enjambre. */
    public static void convertir(ServerPlayer p, Cuerpo c) {
        c.ser = Cuerpo.ALIEN;
        c.forma = 0;
        c.masa = Math.max(c.masa, Cuerpo.AL_NACER);
        c.avisar();
        CuerpoEventos.fuerza(p, c);
        Ataques.sonar(p, EnjambreRegistro.SON_FORMAR.get(), 1.2f, 1);
        Logros.dar(p, "alien");
    }

    /** Vuelve a ser de carne y hueso. Lo aprendido no se olvida. */
    public static void humano(ServerPlayer p, Cuerpo c) {
        c.ser = Cuerpo.HUMANO;
        c.absorbe = false;
        c.blanco = null;
        c.golpe = 0;
        c.presa = -1;
        c.agarre = null;
        c.liquido = false;
        c.criatura = "";
        c.nucleo = 0;
        c.piel = -1;
        c.titan = false;
        c.calambre = 0;
        c.forma = Cuerpo.FORMAR;
        c.avisar();
        CuerpoEventos.fuerza(p, c);
        c.medir(p);
        p.refreshDimensions();
        p.setHealth(p.getMaxHealth());
        p.getFoodData().setFoodLevel(20);
        p.getFoodData().setSaturation(5);
    }
}

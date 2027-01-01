package com.voltaje.heroe.client;

import java.util.Map;

import com.voltaje.heroe.red.Red;
import com.voltaje.heroe.villano.CentralBlockEntity;
import com.voltaje.heroe.villano.Emergencia;
import com.voltaje.heroe.villano.Fama;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/** La pantalla de la central: encenderla, el ritmo, la emergencia de ahora, el reto al Doctor y los héroes más famosos. */
public class CentralScreen extends PantallaHeroe {

    private final BlockPos pos;

    CentralScreen(BlockPos pos) {
        super(Component.literal("Central de emergencias"));
        this.pos = pos;
    }

    private CentralBlockEntity maquina() {
        return minecraft.level != null && minecraft.level.getBlockEntity(pos) instanceof CentralBlockEntity p ? p : null;
    }

    @Override
    public void tick() {
        if (maquina() == null || minecraft.player.distanceToSqr(pos.getCenter()) > 80)
            onClose();
    }

    @Override
    protected int ancho() {
        return 250;
    }

    @Override
    protected int alto() {
        return 196;
    }

    @Override
    protected String estado() {
        CentralBlockEntity p = maquina();
        return p == null ? "" : p.activa != null ? "¡Emergencia!" : p.enMarcha() ? "Escuchando" : p.encendida ? "Sin energía" : "Apagada";
    }

    @Override
    protected int colorEstado() {
        CentralBlockEntity p = maquina();
        return p != null && p.activa != null ? ROJO : p != null && p.enMarcha() ? VERDE : NARANJA;
    }

    private void mandar(int campo, int valor) {
        pulsar();
        PacketDistributor.sendToServer(new Red.Ajuste(pos, campo, valor));
    }

    @Override
    protected void dibujar(GuiGraphics g, int x, int y) {
        CentralBlockEntity p = maquina();
        if (p == null)
            return;
        // el panel del aviso
        boolean hay = p.activa != null;
        g.fill(x + 8, y + 22, x + 242, y + 72, hay ? ROJO : SOMBRA);
        g.fill(x + 9, y + 23, x + 241, y + 71, hay ? 0xFF2A0E0C : OSCURO);
        if (hay) {
            Emergencia e = p.activa;
            Vec3 d = p.sitio.subtract(pos.getCenter());
            g.drawString(font, e.nombre, x + 14, y + 28, 0xFFFFFFFF, false);
            String t = p.queda / 1200 + ":" + (p.queda / 20 % 60 < 10 ? "0" : "") + p.queda / 20 % 60;
            g.drawString(font, t, x + 236 - font.width(t), y + 28, NARANJA, false);
            int yy = y + 40;
            for (var l : font.split(Component.literal(e.cuenta), 222)) {
                g.drawString(font, l, x + 14, yy, GRIS, false);
                yy += 10;
            }
            if (yy < y + 62)
                g.drawString(font, "A " + Math.round(d.length()) + " m, hacia el " + rumbo(d), x + 14, y + 60, LINEA, false);
        } else {
            g.drawString(font, p.encendida ? "Todo en calma" : "Apagada: no pasará nada", x + 14, y + 28, p.encendida ? VERDE : GRIS, false);
            int yy = y + 40;
            for (var l : font.split(Component.literal(p.encendida ? "Cuando haya una emergencia sonará la sirena. Siempre ocurre a más de 50 bloques de aquí y nunca rompe tus bloques."
                    : "Enciéndela y llegarán meteoritos, aviones en apuros y atracos."), 222)) {
                g.drawString(font, l, x + 14, yy, GRIS, false);
                yy += 10;
            }
        }
        if (boton(g, x + 8, y + 78, 72, p.encendida ? "Encendida" : "Apagada", p.encendida, VERDE))
            mandar(CentralBlockEntity.ENCENDER, 0);
        if (boton(g, x + 84, y + 78, 158, "Ritmo: " + CentralBlockEntity.RITMOS[p.ritmo], false, LINEA))
            mandar(CentralBlockEntity.RITMO, p.ritmo + 1);
        if (boton(g, x + 8, y + 98, 234, "Retar al Doctor Cortocircuito  (fama " + CentralBlockEntity.FAMA_RETO + ")", hay && p.activa == Emergencia.DOCTOR, ROJO) && !hay)
            mandar(CentralBlockEntity.RETAR, 0);
        g.drawString(font, "Héroes", x + 8, y + 120, 0xFFFFFFFF, false);
        String r = "Emergencias resueltas: " + p.resueltas;
        g.drawString(font, r, x + 242 - font.width(r), y + 120, GRIS, false);
        int yy = y + 132, n = 0;
        if (p.famosos.isEmpty())
            g.drawString(font, "Todavía nadie. Ponte un traje y acude a un aviso.", x + 8, yy, GRIS, false);
        for (Map.Entry<String, Integer> e : p.famosos.entrySet()) {
            if (++n > 3)
                break;
            Fama f = Fama.de(e.getValue());
            g.drawString(font, n + ". " + e.getKey(), x + 8, yy, n == 1 ? 0xFFFFD24A : 0xFFFFFFFF, false);
            String q = f.nombre + "  " + e.getValue();
            g.drawString(font, q, x + 242 - font.width(q), yy, GRIS, false);
            yy += 11;
        }
        barra(g, x + 8, y + 172, 234, "Energía", num(p.fe()) + " / " + num(p.capacidad()) + " FE", (float) p.fe() / p.capacidad(), ROJO);
    }

    private static String rumbo(Vec3 d) {
        String[] n = { "sur", "suroeste", "oeste", "noroeste", "norte", "nordeste", "este", "sureste" };
        return n[Math.floorMod((int) Math.round(Math.atan2(-d.x, d.z) / (Math.PI / 4)), 8)];
    }
}

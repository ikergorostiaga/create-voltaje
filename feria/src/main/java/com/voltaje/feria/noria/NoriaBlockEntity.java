package com.voltaje.feria.noria;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.feria.AparatoBlock;
import com.voltaje.feria.AparatoBlockEntity;
import com.voltaje.feria.FeriaRegistro;
import com.voltaje.feria.gente.Atraccion;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** La noria: la rueda sale por detrás del cuadro de mandos. Se elige lo grande que es, lo deprisa que gira y cómo se encienden las luces. */
public class NoriaBlockEntity extends AparatoBlockEntity implements Atraccion {

    public static final int CAPACIDAD = 200_000, ENTRA = 4_000, GASTO = 40;
    public static final int[] RADIOS = { 7, 10, 14 }, CABINAS = { 8, 12, 16 };
    /** Las vueltas por tick de cada velocidad, en radianes. */
    private static final double[] GIRO = { 0.0028, 0.0050, 0.0090 };
    public static final String[] LUCES = { "Arcoíris", "Espiral", "Latido", "Chispas", "Fijas" };
    /** De la cabina, lo que cuelga por debajo del aro. */
    public static final double CUELGA = 2.0;

    public int talla = 1, velocidad = 1, luces = 0, color = 3;
    private boolean quiero = true, cabe = true;
    /** Lo que ha girado la rueda, en radianes, y a cuánto va. */
    public double angulo = 0, anguloAntes = 0, giro = 0;
    private int mira = 0, musica = 0;
    private CabinaEntity[] cabinas = new CabinaEntity[0];

    public NoriaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, CAPACIDAD, ENTRA);
    }

    public int radio() {
        return RADIOS[talla];
    }

    public int cuantas() {
        return CABINAS[talla];
    }

    public Direction frente() {
        return getBlockState().getValue(AparatoBlock.FRENTE);
    }

    /** El eje de la rueda. */
    public Vec3 centro() {
        Direction d = frente().getOpposite();
        return new Vec3(worldPosition.getX() + 0.5 + d.getStepX() * 3, worldPosition.getY() + radio() + CUELGA + 0.15, worldPosition.getZ() + 0.5 + d.getStepZ() * 3);
    }

    /** Dónde va el suelo de esa cabina. */
    public Vec3 cabina(int i, double a) {
        double g = a + Math.PI * 2 * i / cuantas();
        Direction l = frente().getClockWise();
        return centro().add(l.getStepX() * radio() * Math.sin(g), -radio() * Math.cos(g) - CUELGA, l.getStepZ() * radio() * Math.sin(g));
    }

    /** Si esa cabina pasa ahora por abajo, donde se sube y se baja. */
    public boolean abajo(int i) {
        return Math.cos(angulo + Math.PI * 2 * i / cuantas()) > 0.86;
    }

    // ------------------------------------------------------------------ los ajustes

    public static final int MARCHA = 0, TALLA = 1, VELOCIDAD = 2, LUZ = 3, COLOR = 4;

    @Override
    public void ajustar(Player p, int campo, int valor) {
        switch (campo) {
            case MARCHA -> quiero = valor != 0;
            case TALLA -> {
                talla = Mth.clamp(valor, 0, RADIOS.length - 1);
                mira = 0;
                for (CabinaEntity c : cabinas)
                    if (c != null) {
                        c.ejectPassengers();
                        c.discard();
                    }
                cabinas = new CabinaEntity[0];
            }
            case VELOCIDAD -> velocidad = Mth.clamp(valor, 0, GIRO.length - 1);
            case LUZ -> luces = Mth.clamp(valor, 0, LUCES.length - 1);
            case COLOR -> color = Mth.clamp(valor, 0, 15);
            default -> {
            }
        }
        setChanged();
        sendData();
    }

    public boolean quiero() {
        return quiero;
    }

    public boolean cabe() {
        return cabe;
    }

    // ------------------------------------------------------------------ dar vueltas

    /** Un tick de la rueda, igual en el servidor y en el juego de cada uno: arranca y frena poco a poco. */
    private void girar(boolean va) {
        anguloAntes = angulo;
        double quiere = va ? GIRO[velocidad] * 10 / radio() : 0;
        giro += Mth.clamp(quiere - giro, -0.00006, 0.00006);
        angulo += giro;
    }

    @Override
    protected boolean trabajar(ServerLevel l) {
        if (mira-- <= 0) {
            mira = 100;
            cabe = libre();
        }
        if (cabe) {
            if (cabinas.length != cuantas())
                cabinas = new CabinaEntity[cuantas()];
            for (int i = 0; i < cabinas.length; i++)
                if (cabinas[i] == null || cabinas[i].isRemoved()) {
                    Vec3 p = cabina(i, angulo);
                    if (!l.isLoaded(BlockPos.containing(p)))
                        continue;
                    CabinaEntity c = FeriaRegistro.CABINA.get().create(l);
                    c.poner(worldPosition, i);
                    c.setPos(p);
                    l.addFreshEntity(c);
                    cabinas[i] = c;
                }
        }
        boolean va = quiero && cabe && gastar(GASTO);
        girar(va);
        if (!va)
            musica = 0;
        else if (--musica <= 0) {      // el vals dura 17,3 segundos: vuelve a empezar cuando acaba
            musica = 346;
            l.playSound(null, worldPosition, FeriaRegistro.SON_ORGANILLO.get(), SoundSource.RECORDS, 1.4f, 1);
        }
        return va;
    }

    /** Que no haya paredes ni terreno por donde pasa la rueda. */
    private boolean libre() {
        Vec3 c = centro();
        Direction lado = frente().getClockWise(), eje = frente();
        for (int k = 0; k < 40; k++) {
            double g = Math.PI * 2 * k / 40;
            for (int e = -1; e <= 1; e++)
                for (double r : new double[] { radio(), radio() - 2 }) {
                    BlockPos p = BlockPos.containing(c.add(lado.getStepX() * r * Math.sin(g) + eje.getStepX() * e, -r * Math.cos(g) - 1, lado.getStepZ() * r * Math.sin(g) + eje.getStepZ() * e));
                    if (level.isLoaded(p) && !level.getBlockState(p).getCollisionShape(level, p).isEmpty())
                        return false;
                }
        }
        return true;
    }

    public void alRomper() {
        for (CabinaEntity c : cabinas)
            if (c != null)
                c.discard();
    }

    @Override
    public void tick() {
        super.tick();
        if (level != null && level.isClientSide) {
            girar(marcha);
            if (marcha && !isVirtual())
                com.voltaje.feria.client.NoriaCliente.brillar(this);
        }
    }

    // ------------------------------------------------------------------ para los visitantes

    @Override
    public Clase clase() {
        return Clase.NORIA;
    }

    @Override
    public boolean funciona() {
        return marcha;
    }

    @Override
    public float gusta() {
        return 3.5f + talla * 1.2f + (luces < 4 ? 0.6f : 0);
    }

    @Override
    public Vec3 cola() {
        Direction d = frente().getOpposite();
        return new Vec3(worldPosition.getX() + 0.5 + d.getStepX() * 1.2, worldPosition.getY(), worldPosition.getZ() + 0.5 + d.getStepZ() * 1.2);
    }

    @Override
    public boolean subir(Entity e) {
        for (int i = 0; i < cabinas.length; i++)
            if (cabinas[i] != null && abajo(i) && cabinas[i].getPassengers().size() < 3 && e.distanceToSqr(cabinas[i]) < 36)
                return e.startRiding(cabinas[i]);
        return false;
    }

    public List<Entity> gente() {
        List<Entity> r = new ArrayList<>();
        for (CabinaEntity c : cabinas)
            if (c != null)
                r.addAll(c.getPassengers());
        return r;
    }

    // ------------------------------------------------------------------ guardar

    @Override
    public String nombre() {
        return "Noria";
    }

    @Override
    protected String estado() {
        return !cabe ? "No cabe" : !quiero ? "Parada" : marcha ? "Dando vueltas" : "Sin energía";
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal("    Mide " + (radio() * 2 + 4) + " bloques de alto").withStyle(ChatFormatting.GRAY));
        if (!cabe)
            t.add(Component.literal("    Hay bloques en medio de la rueda").withStyle(ChatFormatting.RED));
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).inflate(19, 0, 19).expandTowards(0, 34, 0);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider r, boolean clientPacket) {
        super.write(tag, r, clientPacket);
        tag.putByteArray("Ajustes", new byte[] { (byte) talla, (byte) velocidad, (byte) luces, (byte) color, (byte) (quiero ? 1 : 0), (byte) (cabe ? 1 : 0) });
        tag.putDouble("Angulo", angulo % (Math.PI * 2));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider r, boolean clientPacket) {
        super.read(tag, r, clientPacket);
        byte[] a = tag.getByteArray("Ajustes");
        if (a.length >= 6) {
            talla = Mth.clamp(a[0], 0, 2);
            velocidad = Mth.clamp(a[1], 0, 2);
            luces = Mth.clamp(a[2], 0, LUCES.length - 1);
            color = Mth.clamp(a[3], 0, 15);
            quiero = a[4] != 0;
            cabe = a[5] != 0;
        }
        double s = tag.getDouble("Angulo");
        // la diferencia, por el lado corto: si es poca, no se toca
        double d = Mth.wrapDegrees(Math.toDegrees(s - angulo));
        if (!clientPacket || Math.abs(d) > 4) {
            angulo = anguloAntes = s;
        } else if (Math.abs(d) > 0.6)
            angulo += Math.toRadians(d) * 0.1;
    }
}

package com.voltaje.planeta.estacion;

import java.util.List;

import com.voltaje.planeta.AparatoBlock;
import com.voltaje.planeta.AparatoBlockEntity;
import com.voltaje.planeta.PlanetaRegistro;
import com.voltaje.planeta.desastre.Desastre;
import com.voltaje.planeta.desastre.Desastres;
import com.voltaje.planeta.desastre.Tipo;
import com.voltaje.planeta.desastre.Tornado;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** El Generador de desastres: se elige cuál, con qué fuerza y a qué distancia por delante, y cuando tiene energía bastante se lanza. */
public class GeneradorDesastresBlockEntity extends AparatoBlockEntity {

    public static final int CAPACIDAD = 6_000_000;
    /** Lo que tarda en llegar desde que se lanza. */
    private static final int ESPERA = 300;
    public static final int[] LEJOS = { 0, 40, 80, 120 };

    private Tipo tipo = Tipo.TORNADO;
    private int fuerzaPuesta = 2, lejos = 2;
    /** Ticks que lleva el rayo que sale al lanzarlo, o -1. */
    public int disparo = -1;
    private boolean senal = false;
    private String dice = "";
    private int diceT = 0;

    public GeneradorDesastresBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, CAPACIDAD, 50_000);
    }

    @Override
    public String nombre() {
        return "Generador de desastres";
    }

    public Tipo tipo() {
        return tipo;
    }

    public int fuerzaPuesta() {
        return fuerzaPuesta;
    }

    public int lejos() {
        return lejos;
    }

    public String dice() {
        return dice;
    }

    public static int cuesta(int fuerza) {
        return 400_000 * fuerza + 200_000 * fuerza * (fuerza - 1) / 2;
    }

    public void demo(Tipo t, int f, boolean dispara) {
        tipo = t;
        fuerzaPuesta = f;
        disparo = dispara ? 0 : -1;
        marcha = true;
    }

    /** Está listo si tiene energía para lo que hay puesto. */
    @Override
    protected boolean trabajar(ServerLevel l) {
        boolean s = l.hasNeighborSignal(worldPosition);
        if (s && !senal)
            lanzar(l);
        senal = s;
        if (diceT > 0 && --diceT == 0) {
            dice = "";
            sendData();
        }
        return fe() >= cuesta(fuerzaPuesta);
    }

    @Override
    public void tick() {
        super.tick();
        if (disparo >= 0 && ++disparo > 70)
            disparo = -1;
        if (level != null && level.isClientSide && disparo >= 0 && disparo < 45)
            for (int i = 0; i < 3; i++)
                level.addParticle(ParticleTypes.ELECTRIC_SPARK, worldPosition.getX() + 0.5 + level.random.nextGaussian() * 0.25, worldPosition.getY() + 1.4 + level.random.nextDouble() * 3,
                        worldPosition.getZ() + 0.5 + level.random.nextGaussian() * 0.25, 0, 0.9, 0);
    }

    private void decir(String t) {
        dice = t;
        diceT = 100;
        sendData();
    }

    /** Lo lanza si puede, y dice si lo ha hecho. */
    public boolean lanzar(ServerLevel l) {
        Desastres todos = Desastres.de(l);
        if (todos.todos.size() >= 4) {
            decir("Ya hay demasiados desastres a la vez");
            return false;
        }
        if (fe() < cuesta(fuerzaPuesta)) {
            decir("Le falta energía");
            return false;
        }
        Direction d = getBlockState().getValue(AparatoBlock.FRENTE);
        Vec3 meta = worldPosition.getCenter().add(d.getStepX() * LEJOS[lejos], 0, d.getStepZ() * LEJOS[lejos]);
        Desastre x = tipo == Tipo.TORNADO ? tornado(l, meta, d) : Desastres.crear(l, tipo, fuerzaPuesta, meta, 0, ESPERA);
        if (x == null) {
            decir("No hay mar abierto cerca de ahí");
            return false;
        }
        energia.consume(cuesta(fuerzaPuesta));
        todos.poner(x);
        disparo = 0;
        l.playSound(null, worldPosition, PlanetaRegistro.SON_GENERADOR.get(), SoundSource.BLOCKS, 4, 1);
        decir("¡Lanzado! Llega en " + ESPERA / 20 + " segundos");
        setChanged();
        sendData();
        return true;
    }

    /** El tornado nace cerca de donde se ha pedido y cruza de lado a lado, para no hacer esperar. */
    private Tornado tornado(ServerLevel l, Vec3 meta, Direction d) {
        double r = Math.atan2(d.getStepZ(), d.getStepX()) + Math.PI / 2 * (l.random.nextBoolean() ? 1 : -1);
        Tornado t = new Tornado(fuerzaPuesta, ESPERA, Desastres.suelo(l, meta.subtract(Math.cos(r) * 60, 0, Math.sin(r) * 60)), meta, r);
        t.cerca();
        return t;
    }

    /** 0: cuál. 1: la fuerza. 2: a qué distancia. 3: lanzarlo. */
    @Override
    public void ajustar(Player p, int campo, int valor) {
        switch (campo) {
            case 0 -> tipo = Tipo.de(valor);
            case 1 -> fuerzaPuesta = Math.clamp(valor, 1, 5);
            case 2 -> lejos = Math.clamp(valor, 0, LEJOS.length - 1);
            case 3 -> {
                if (level instanceof ServerLevel l)
                    lanzar(l);
            }
            default -> {
            }
        }
        setChanged();
        sendData();
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).inflate(3, 0, 3).expandTowards(0, 120, 0);
    }

    @Override
    protected String estado() {
        return marcha ? "Listo" : "Cargando";
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal("    " + tipo.nombre + " " + tipo.fuerza(fuerzaPuesta) + ", a " + LEJOS[lejos] + " bloques").withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Tipo", tipo.ordinal());
        tag.putInt("Fuerza", fuerzaPuesta);
        tag.putInt("Lejos", lejos);
        tag.putBoolean("Senal", senal);
        if (clientPacket) {
            tag.putString("Dice", dice);
            tag.putBoolean("Dispara", disparo >= 0 && disparo < 5);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        tipo = Tipo.de(tag.getInt("Tipo"));
        fuerzaPuesta = tag.contains("Fuerza") ? Math.clamp(tag.getInt("Fuerza"), 1, 5) : 2;
        lejos = tag.contains("Lejos") ? Math.clamp(tag.getInt("Lejos"), 0, LEJOS.length - 1) : 2;
        senal = tag.getBoolean("Senal");
        if (clientPacket) {
            dice = tag.getString("Dice");
            if (tag.getBoolean("Dispara") && disparo < 0)
                disparo = 0;
        }
    }
}

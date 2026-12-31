package com.voltaje.infeccion.cura;

import java.util.List;

import com.voltaje.infeccion.InfeccionItems;
import com.voltaje.infeccion.InfeccionRegistro;
import com.voltaje.infeccion.LogrosInfeccion;
import com.voltaje.infeccion.bicho.Mutado;
import com.voltaje.infeccion.foco.Difusores;
import com.voltaje.infeccion.foco.Foco;
import com.voltaje.infeccion.foco.Focos;
import com.voltaje.infeccion.mal.Contagio;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * El difusor: una torre que echa niebla de cura. En su zona la infección no crece, el terreno se va curando, los enfermos mejoran y los
 * infectados vuelven a ser quienes eran.
 */
public class DifusorBlockEntity extends ConCesta {

    public static final int RADIO = 0, MENOR = 8, MAYOR = 40;
    /** Lo que dura cada dosis: cinco minutos. */
    public static final int DOSIS = 6000;

    private int radio = 20, carga = 0, limpiados = 0;
    public float giro = 0, giroAntes = 0;

    public DifusorBlockEntity(BlockEntityType<?> t, BlockPos p, BlockState st) {
        super(t, p, st, 200_000, 4000, 1, 0, 16);
    }

    @Override
    protected boolean vale(int hueco, ItemStack s) {
        return s.is(InfeccionItems.CURA.get());
    }

    public int radio() {
        return radio;
    }

    /** Lo que gasta en cada tick: cuanto más lejos llega, más. */
    public int gasto() {
        return 40 + radio * radio / 5;
    }

    /** Los segundos de cura que le quedan. */
    public int segundos() {
        return (carga + cesta.ver(0).getCount() * DOSIS) / 20;
    }

    @Override
    protected boolean trabajar(ServerLevel l) {
        if (carga <= 0) {
            if (cesta.ver(0).isEmpty())
                return false;
            cesta.gastar(0, 1);
            carga = DOSIS;
        }
        if (!gastar(gasto()))
            return false;
        carga--;
        if (ticks % 20 == 0)
            Difusores.avisar(l, worldPosition, radio);
        if (ticks % 60 == 0)
            l.playSound(null, worldPosition, InfeccionRegistro.SON_DIFUSOR.get(), SoundSource.BLOCKS, 0.7f, 1);
        // el terreno: unos cuantos bloques al azar en cada tick, de cerca a lejos
        Focos fs = Focos.de(l);
        if (ticks % 2 == 0)
            for (Foco f : fs.todos()) {
                if (f.muere() || Math.sqrt(f.centro.distSqr(worldPosition)) > radio + 46)
                    continue;
                for (int i = 0; i < 36; i++) {
                    double a = l.random.nextDouble() * Math.PI * 2, r = radio * Math.sqrt(l.random.nextDouble());
                    BlockPos p = worldPosition.offset(Mth.floor(Math.cos(a) * r + 0.5), 0, Mth.floor(Math.sin(a) * r + 0.5));
                    int alto = Math.min(14, radio);
                    for (int y = alto; y >= -alto; y--) {
                        BlockPos q = p.above(y);
                        if (q.distSqr(worldPosition) <= radio * radio && f.tiene(q) && f.curar(l, q)) {
                            limpiados++;
                            fs.setDirty();
                            if (l.random.nextInt(3) == 0)
                                l.sendParticles(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER, q.getX() + 0.5, q.getY() + 1.1, q.getZ() + 0.5, 1, 0.3, 0.1, 0.3, 0);
                            break;
                        }
                    }
                }
            }
        if (ticks % 20 == 0) {
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition).inflate(radio, 16, radio), e -> e.isAlive() && e.blockPosition().distSqr(worldPosition) <= radio * radio)) {
                if (e instanceof Mutado m)
                    m.recibirCura(l, 9);
                else
                    Contagio.bajar(e, 2.5f, 0);
            }
            if (limpiados > 300)
                for (ServerPlayer p : l.getPlayers(p -> p.blockPosition().distSqr(worldPosition) < 2500))
                    LogrosInfeccion.dar(p, "difusor");
        }
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        giroAntes = giro;
        giro += fuerza * 5;
        if (level.isClientSide && marcha)
            com.voltaje.infeccion.client.DifusorRenderer.niebla(this);
    }

    @Override
    public void ajustar(Player p, int campo, int valor) {
        super.ajustar(p, campo, valor);
        if (campo == RADIO) {
            radio = Mth.clamp(valor, MENOR, MAYOR);
            setChanged();
            sendData();
        }
    }

    @Override
    public String nombre() {
        return "Difusor de cura";
    }

    @Override
    protected String estado() {
        return marcha ? "Echando cura" : segundos() <= 0 ? "Sin cura" : "Sin energía";
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal("    Radio: " + radio + " bloques, " + gasto() + " FE/t").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("    Cura para " + segundos() / 60 + " min " + segundos() % 60 + " s").withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).expandTowards(0, 2, 0).inflate(1);
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider r, boolean red) {
        super.write(t, r, red);
        t.putInt("Radio", radio);
        t.putInt("Carga", carga);
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider r, boolean red) {
        super.read(t, r, red);
        radio = t.contains("Radio") ? t.getInt("Radio") : 20;
        carga = t.getInt("Carga");
    }
}

package com.voltaje.enjambre.colmena;

import java.util.List;
import java.util.UUID;

import javax.annotation.Nullable;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.red.Red;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** El corazón rival: suelta enjambres mientras hay alguien cerca y, si se acercan del todo, despierta a la reina. */
public class CorazonBlockEntity extends SmartBlockEntity implements BloqueConBE.Usable {

    private static final int RIVALES = 6;
    /** Los ticks que tarda en salir la reina. */
    public static final int SALE = 60;

    public int despierta = 0, ticks = 0;
    @Nullable
    private UUID reina;
    private int perdida = 0;
    /** La ola con la que pasa a ser nuestra (0, si no toca), de qué color y de quién. */
    public static final int OLA = 70;
    public int ola = 0, color = Cuerpo.COLORES[0];
    private String nombre = "";

    public CorazonBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> l) {
    }

    public boolean late() {
        return getBlockState().getValue(CorazonBlock.LATE);
    }

    /** Ya ha salido su reina. */
    public boolean vacio() {
        return reina != null;
    }

    public boolean nuestro() {
        return getBlockState().getValue(CorazonBlock.NUESTRO);
    }

    @Override
    public void usar(Player p, boolean agachado) {
        if (nuestro())
            p.displayClientMessage(net.minecraft.network.chat.Component.translatable("colmena.voltaje_enjambre.de", nombre), true);
        else if (late())
            despertar(p);
        else if (p instanceof net.minecraft.server.level.ServerPlayer s)
            tomar(s);
    }

    /** Su reina ya no está: el corazón vuelve a latir, pero con nosotros. */
    public boolean tomar(net.minecraft.server.level.ServerPlayer p) {
        Cuerpo c = Cuerpo.alien(p);
        if (c == null || nuestro() || late() || !Colmena.conquistar(p, worldPosition))
            return false;
        color = c.color;
        nombre = p.getGameProfile().getName();
        ola = 1;
        level.setBlockAndUpdate(worldPosition, getBlockState().setValue(CorazonBlock.LATE, true).setValue(CorazonBlock.NUESTRO, true));
        level.playSound(null, worldPosition, EnjambreRegistro.SON_TITAN.get(), SoundSource.BLOCKS, 2, 1);
        Cuerpo.decir(p, "Ahora también es nuestra. Mandará mineral, masa y energía al nido cada minuto");
        sendData();
        return true;
    }

    /** La ola cambia lo que va pillando, de dentro afuera y de abajo arriba. */
    private void cambiar(ServerLevel l) {
        int r = Colmena.RADIO + 3;
        double a = (double) (ola - 1) / OLA * 32, b = (double) ola / OLA * 32;
        for (BlockPos q : BlockPos.betweenClosed(worldPosition.offset(-r, -7, -r), worldPosition.offset(r, 20, r))) {
            double d = Math.sqrt(q.distSqr(worldPosition));
            if (d < a || d >= b)
                continue;
            BlockState st = Colmena.nuestro(l.getBlockState(q));
            if (st != null)
                l.setBlock(q, st, 2);
        }
        if (ola % 10 == 1)
            Red.efecto(l, Red.ONDA, null, worldPosition.getBottomCenter().add(0, -1.6, 0), 4 + ola * 0.2f, color);
        ola = ola >= OLA ? 0 : ola + 1;
        setChanged();
    }

    public void despertar(@Nullable Player p) {
        if (despierta > 0 || reina != null || !(level instanceof ServerLevel l) || l.getDifficulty() == Difficulty.PEACEFUL)
            return;
        despierta = 1;
        l.playSound(null, worldPosition, EnjambreRegistro.SON_REINA.get(), SoundSource.HOSTILE, 2, 0.8f);
        if (p != null && Cuerpo.alien(p) != null)
            Cuerpo.decir(p, "Se ha despertado. ¡Prepárate!");
        sendData();
    }

    @Override
    public void tick() {
        super.tick();
        ticks++;
        if (level.isClientSide) {
            if (despierta > 0)
                despierta++;
            return;
        }
        if (!late() || !(level instanceof ServerLevel l))
            return;
        if (nuestro()) {
            if (ola > 0)
                cambiar(l);
            return;
        }
        if (despierta > 0) {
            if (++despierta > SALE)
                salir(l);
            return;
        }
        if (ticks % 20 != 0 || l.getDifficulty() == Difficulty.PEACEFUL)
            return;
        if (reina != null) {
            // si la reina se ha perdido (porque todos se han ido), vuelve a dormirse
            perdida = l.getEntity(reina) instanceof ReinaEntity r && r.isAlive() ? 0 : perdida + 1;
            if (perdida > 15) {
                reina = null;
                perdida = 0;
                sendData();
            }
            return;
        }
        Player p = Colmena.cerca(l, worldPosition, 30);
        if (p == null)
            return;
        if (p.distanceToSqr(worldPosition.getCenter()) < 6.5 * 6.5) {
            despertar(p);
            return;
        }
        if (ticks % 100 == 0 && l.getEntitiesOfClass(RivalEntity.class, new AABB(worldPosition).inflate(34)).size() < RIVALES)
            RivalEntity.soltar(l, worldPosition.getBottomCenter().add(0, 1.2, 0), worldPosition, p);
    }

    private void salir(ServerLevel l) {
        despierta = 0;
        ReinaEntity r = new ReinaEntity(EnjambreRegistro.REINA.get(), l);
        r.moveTo(worldPosition.getX() + 0.5, worldPosition.getY() + 1.1, worldPosition.getZ() + 0.5, l.random.nextFloat() * 360, 0);
        r.casa(worldPosition);
        r.fuerza(Colmena.nivel(l, worldPosition));
        r.setTarget(Colmena.cerca(l, worldPosition, 40));
        // baja del trono de un salto
        r.atacar(ReinaEntity.SALTO);
        l.addFreshEntity(r);
        reina = r.getUUID();
        l.playSound(null, worldPosition, EnjambreRegistro.SON_REINA.get(), SoundSource.HOSTILE, 3, 1);
        Red.efecto(l, Red.ONDA, r, worldPosition.getBottomCenter(), 9, RivalEntity.ROJO);
        sendData();
    }

    public void apagar() {
        level.setBlockAndUpdate(worldPosition, getBlockState().setValue(CorazonBlock.LATE, false));
        level.playSound(null, worldPosition, EnjambreRegistro.SON_VACIO.get(), SoundSource.BLOCKS, 2, 0.5f);
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).inflate(4, 5, 4);
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.write(t, r, cliente);
        t.putInt("Despierta", despierta);
        t.putInt("Ola", ola);
        t.putInt("Color", color);
        t.putString("Nombre", nombre);
        if (reina != null)
            t.putUUID("Reina", reina);
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.read(t, r, cliente);
        despierta = t.getInt("Despierta");
        ola = t.getInt("Ola");
        color = t.contains("Color") ? t.getInt("Color") : Cuerpo.COLORES[0];
        nombre = t.getString("Nombre");
        reina = t.hasUUID("Reina") ? t.getUUID("Reina") : null;
    }
}

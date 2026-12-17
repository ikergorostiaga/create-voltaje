package com.voltaje.tubo;

import com.voltaje.VoltajeConfig;

/** Los tipos de tubo: cuántos objetos mueven y cada cuánto. */
public enum NivelTubo {
    COBRE, ORO, SUPER, FILTRO;

    public int objetos() {
        return switch (this) {
            case COBRE -> VoltajeConfig.get(VoltajeConfig.TUBO_COBRE_OBJETOS);
            case ORO, FILTRO -> VoltajeConfig.get(VoltajeConfig.TUBO_ORO_OBJETOS);
            case SUPER -> VoltajeConfig.get(VoltajeConfig.TUBO_SUPER_OBJETOS);
        };
    }

    public int ticks() {
        return switch (this) {
            case COBRE -> VoltajeConfig.get(VoltajeConfig.TUBO_COBRE_TICKS);
            case ORO, FILTRO -> VoltajeConfig.get(VoltajeConfig.TUBO_ORO_TICKS);
            case SUPER -> VoltajeConfig.get(VoltajeConfig.TUBO_SUPER_TICKS);
        };
    }
}

package com.voltaje.defensa.mar;

import com.voltaje.defensa.ItemConTexto;

/** La bandera de los piratas: puesta en el núcleo de la base, los llama para la próxima oleada (NucleoBlock). */
public class BanderaPirataItem extends ItemConTexto {

    public BanderaPirataItem(Properties p) {
        super(p, "Clic derecho en el núcleo de la base: la próxima oleada", "será una noche pirata, con su galeón", "Hace falta mar o un lago grande cerca");
    }
}

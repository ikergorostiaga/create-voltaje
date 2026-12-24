package com.voltaje.defensa.client;

/** Los cascos de los platillos y de la nave nodriza. Los números los lee también herramientas/texturas/naves.py */
final class Naves {

    /** El caza: pequeño y afilado. */
    static final Torno CAZA = new Torno("caza", 16, 2,
            0.0f, 0.90f, 0.60f, 0.90f, 0.72f, 0.96f, 0.80f, 0.88f, 1.14f, 0.72f, 1.18f, 0.66f, 1.44f, 0.54f, 1.44f, 0.38f,
            1.18f, 0.28f, 0.86f, 0.18f, 0.80f, 0.10f, 0.42f, 0.04f, 0.38f, 0.12f, 0.0f, 0.14f);
    /** El aro de fuera, que gira por su cuenta. */
    static final Torno CAZA_ARO = new Torno("caza_aro", 16, 4,
            1.36f, 0.57f, 1.56f, 0.53f, 1.62f, 0.46f, 1.56f, 0.39f, 1.36f, 0.35f);
    static final Torno CAZA_CUPULA = new Torno("caza_cupula", 16, 4,
            0.0f, 1.44f, 0.22f, 1.41f, 0.42f, 1.32f, 0.57f, 1.17f, 0.64f, 0.92f);

    /** El abductor: más gordo, con una lente debajo. */
    static final Torno ABDUCTOR = new Torno("abductor", 24, 2,
            0.0f, 1.42f, 0.70f, 1.42f, 0.84f, 1.48f, 0.94f, 1.40f, 1.02f, 1.18f, 1.36f, 1.06f, 1.84f, 0.84f, 2.02f, 0.70f, 2.02f, 0.48f,
            1.84f, 0.36f, 1.30f, 0.16f, 1.22f, 0.02f, 0.98f, -0.06f, 0.86f, 0.10f, 0.0f, 0.16f);
    static final Torno ABDUCTOR_ARO = new Torno("abductor_aro", 24, 4,
            1.90f, 0.73f, 2.10f, 0.68f, 2.18f, 0.59f, 2.10f, 0.50f, 1.90f, 0.45f);
    static final Torno ABDUCTOR_CUPULA = new Torno("abductor_cupula", 16, 4,
            0.0f, 2.04f, 0.26f, 2.01f, 0.50f, 1.91f, 0.68f, 1.73f, 0.76f, 1.44f);

    /** El tuyo: abierto por arriba, con sitio para sentarse. */
    static final Torno PLATILLO = new Torno("platillo", 24, 2,
            0.0f, 0.44f, 0.76f, 0.44f, 0.76f, 0.88f, 0.88f, 0.92f, 0.98f, 0.84f, 1.30f, 0.72f, 1.34f, 0.66f, 1.58f, 0.56f, 1.58f, 0.40f,
            1.32f, 0.28f, 0.98f, 0.20f, 0.92f, 0.12f, 0.52f, 0.08f, 0.46f, 0.16f, 0.0f, 0.18f);
    static final Torno PLATILLO_ARO = new Torno("platillo_aro", 24, 4,
            1.48f, 0.60f, 1.68f, 0.56f, 1.76f, 0.48f, 1.68f, 0.40f, 1.48f, 0.36f);
    static final Torno PLATILLO_CUPULA = new Torno("platillo_cupula", 16, 4,
            0.0f, 2.08f, 0.28f, 2.04f, 0.54f, 1.90f, 0.72f, 1.64f, 0.80f, 1.28f, 0.80f, 0.90f);

    /** Lo mismo visto desde el asiento: solo el marco, que los reflejos no dejan ver. */
    static final Torno PLATILLO_CUPULA_DENTRO = new Torno("platillo_cupula_dentro", 16, 4,
            0.0f, 2.08f, 0.28f, 2.04f, 0.54f, 1.90f, 0.72f, 1.64f, 0.80f, 1.28f, 0.80f, 0.90f);

    /** La nave nodriza, sin la compuerta (va de 2,4 bloques del centro hacia fuera). */
    static final Torno NODRIZA = new Torno("nodriza", 32, 2,
            0.0f, 6.10f, 0.7f, 6.05f, 0.8f, 5.75f, 1.7f, 5.60f, 2.7f, 5.10f, 3.4f, 4.35f, 3.7f, 3.70f, 4.3f, 3.60f, 4.4f, 3.05f, 5.1f, 2.95f,
            5.3f, 2.55f, 7.9f, 1.95f, 8.1f, 2.10f, 8.7f, 1.95f, 8.8f, 1.65f, 10.6f, 1.20f, 11.0f, 0.95f, 11.0f, 0.45f, 10.6f, 0.25f, 8.8f, 0.00f,
            8.6f, -0.25f, 5.6f, -0.45f, 5.4f, -0.70f, 3.0f, -0.80f, 2.4f, -0.60f);
    /** El hueco que se ve al abrirse. */
    static final Torno NODRIZA_DENTRO = new Torno("nodriza_dentro", 32, 4,
            2.4f, -0.60f, 2.4f, 1.60f, 0.0f, 1.60f);
    /** El cañón, que baja por el hueco. La punta está en el origen. */
    static final Torno NODRIZA_CANON = new Torno("nodriza_canon", 16, 4,
            0.0f, 3.20f, 1.5f, 3.20f, 1.5f, 2.70f, 1.1f, 2.50f, 1.1f, 1.70f, 1.3f, 1.60f, 1.3f, 1.25f, 0.9f, 1.10f, 0.75f, 0.35f, 0.9f, 0.25f, 0.8f, 0.00f,
            0.55f, 0.00f, 0.45f, 0.35f, 0.0f, 0.40f);
    /** Uno de los cuatro generadores del escudo, colgado de la panza (el origen, abajo del todo). */
    static final Torno GENERADOR = new Torno("generador", 16, 2,
            0.0f, 1.90f, 1.35f, 1.90f, 1.45f, 1.40f, 1.20f, 1.25f, 0.95f, 1.20f, 0.95f, 0.65f, 1.15f, 0.60f, 1.10f, 0.35f, 0.60f, 0.05f, 0.0f, 0.00f);
    /** Las torretas del borde. */
    static final Torno NODRIZA_TORRETA = new Torno("nodriza_torreta", 12, 2,
            0.0f, 0.62f, 0.24f, 0.58f, 0.44f, 0.42f, 0.52f, 0.18f, 0.60f, 0.12f, 0.60f, -0.15f, 0.0f, -0.15f);

    private Naves() {
    }
}

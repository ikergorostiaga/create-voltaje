package com.voltaje.heroe.villano;

/** Lo que puede pasar cerca de una Central de emergencias. */
public enum Emergencia {
    METEORITO("Meteorito", "Cae una roca enorme: deshazla a rayos antes de que llegue al suelo", 10, 75), AVION("Avión en apuros", "Un motor arde: alcánzalo volando, sujétalo y pósalo", 14, 110),
    ATRACO("Atraco", "Una banda con trajes de chatarra robados: párales los pies", 12, 180), DOCTOR("Doctor Cortocircuito", "El villano en persona, con su Coloso. Ve preparado", 40, 480);

    public static final Emergencia[] TODAS = values();
    public final String nombre, cuenta;
    /** La fama que da y los segundos que hay para resolverla. */
    public final int fama, segundos;

    Emergencia(String nombre, String cuenta, int fama, int segundos) {
        this.nombre = nombre;
        this.cuenta = cuenta;
        this.fama = fama;
        this.segundos = segundos;
    }
}

# Generador de texturas

Scripts de Python (Pillow + numpy) que dibujan todas las texturas de bloques y objetos
y escriben los modelos 3D de las máquinas.

```
cd herramientas/texturas
python3 arte_kin.py    # dínamo, motor, marco común
python3 arte_maq.py    # batería, medidor, horno, trituradora, generador, calentador, cargador, lámpara, electroimán
python3 arte_esp.py    # bobina Tesla, panel solar, antenas, cables
python3 arte_items.py  # objetos
python3 overview.py /tmp/vista.png   # vista previa 3D de todos los bloques
```

Las rutas de salida están en `px.py` (variable `OUT`).

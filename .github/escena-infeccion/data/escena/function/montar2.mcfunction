fill -24 219 -20 70 219 24 voltaje_infeccion:suelo_laboratorio
fill -24 220 -20 16 225 -20 voltaje_infeccion:pared_laboratorio
fill 17 220 -20 57 225 -20 voltaje_infeccion:pared_laboratorio
fill 30 220 -20 70 225 -20 voltaje_infeccion:pared_laboratorio
fill 28 220 -20 28 225 24 voltaje_infeccion:pared_laboratorio
setblock 40 220 0 voltaje_infeccion:microscopio[facing=south]{Energia:200000,Cepas:5,Cesta:{Size:2,Items:[]}}
setblock 43 220 0 voltaje_infeccion:centrifugadora[facing=south]{Energia:200000,Cesta:{Size:2,Items:[{Slot:0,id:"voltaje_infeccion:muestra_virus",count:12},{Slot:1,id:"voltaje_infeccion:anticuerpos",count:6}]}}
setblock 46 220 0 voltaje_infeccion:biorreactor[facing=south]{Energia:200000,Mezcla:1,Cesta:{Size:6,Items:[{Slot:0,id:"voltaje_infeccion:anticuerpos",count:9},{Slot:1,id:"minecraft:glass_bottle",count:9},{Slot:2,id:"minecraft:golden_apple",count:3},{Slot:4,id:"voltaje_infeccion:formula_cura",count:1},{Slot:5,id:"voltaje_infeccion:cura",count:3}]}}
setblock 49 220 0 voltaje_infeccion:difusor_cura[facing=south]{Energia:200000,Radio:8,Carga:6000,Cesta:{Size:1,Items:[{Slot:0,id:"voltaje_infeccion:cura",count:4}]}}
setblock 53 220 0 voltaje_infeccion:arco_descontaminacion[facing=south]{Energia:200000}
summon minecraft:villager 53.5 220 0.5 {NoAI:1b,PersistenceRequired:1b,Rotation:[0f,0f]}
setblock 56 220 0 voltaje_infeccion:consola_contencion[facing=south]
setblock 58 220 -19 voltaje_infeccion:cartel_biologico[facing=south]
setblock 58 221 -19 voltaje_infeccion:pantalla_laboratorio[facing=south]
setblock 58 220 0 voltaje_infeccion:corazon_mutante
setblock 60 220 0 voltaje_infeccion:biomasa
setblock 60 221 0 voltaje_infeccion:pustula[llena=true]
setblock 61 220 0 voltaje_infeccion:biomasa
setblock 61 221 0 voltaje_infeccion:tentaculo
setblock 62 220 0 voltaje_infeccion:biomasa
setblock 62 221 0 voltaje_infeccion:saco
setblock 63 220 0 voltaje_infeccion:biomasa
setblock 63 221 0 voltaje_infeccion:venas
setblock 64 220 0 voltaje_infeccion:madera_infectada
setblock 65 220 0 voltaje_infeccion:membrana

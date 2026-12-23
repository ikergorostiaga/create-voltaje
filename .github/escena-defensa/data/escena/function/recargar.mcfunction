data merge block 0 -60 0 {Energy:40000,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:balas",count:64}]}}
data merge block 3 -60 0 {Energy:40000,Combustible:{Fluid:{id:"voltaje:gasolina",amount:6000}}}
data merge block 6 -60 0 {Energy:80000,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:proyectil_mortero",count:64}]}}
data merge block 9 -60 0 {Energy:60000}
data merge block 12 -60 0 {Energy:100000,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:misil",count:64}]}}
data merge block 15 -60 0 {Energy:60000,Vida:150}
data merge block 18 -60 0 {Energy:20000}
data merge block 21 -60 0 {Energy:20000}
data merge block 24 -60 0 {Energy:100000,Items:{Size:6,Items:[{Slot:0,id:"minecraft:iron_ingot",count:64},{Slot:1,id:"minecraft:gunpowder",count:64}]}}
data merge block 13 -60 20 {Energy:4000}
data merge block 14 -60 20 {Energy:4000}
data merge block 15 -60 20 {Energy:4000}
data merge block 16 -60 20 {Energy:4000}
data merge block 17 -60 20 {Energy:4000}
data merge block 21 -60 20 {Energy:10000}
data merge block 60 -60 0 {Energy:40000,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:balas",count:64}]}}
data merge block 64 -60 0 {Energy:40000,Combustible:{Fluid:{id:"voltaje:gasolina",amount:6000}}}
data merge block 68 -60 0 {Energy:60000}
data merge block 72 -60 0 {Energy:100000,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:misil",count:64}]}}
data merge block 76 -60 0 {Energy:80000,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:proyectil_mortero",count:64}]}}
data merge block 3 -60 60 {Energy:60000}
data merge block 6 -60 60 {Energy:60000}
data merge block 12 -60 60 {Energy:100000}
data merge block 15 -60 60 {Energy:50000}
data merge block 17 -61 60 {Energy:6000}
data merge block 18 -61 60 {Energy:6000}
data merge block 19 -61 60 {Energy:6000}
data merge block 21 -60 60 {Energy:40000}
data merge block 26 -58 60 {Energy:40000}
data merge block 57 -60 50 {Energy:40000,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:balas",count:64}]}}
data merge entity @e[tag=escudero,limit=1] {Escudo:80f}
data merge block -40 -60 60 {Energy:100000,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:bala_perforante",count:64}]}}
data merge block -34 -60 60 {Energy:60000}
data merge block -28 -60 60 {Energy:60000}
data merge block -18 -59 60 {Energy:400000,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:obus",count:64}]}}
fill -29 -60 54 -27 -59 54 voltaje_defensa:muro_blindado[grietas=3]
schedule function escena:recargar 10s

# --- Voltaje: Espacio 0.7: el terraformador, en una explanada en alto
execute in voltaje_espacio:marte run fill -63 284 -63 -21 287 -21 voltaje_espacio:roca_marciana
execute in voltaje_espacio:marte run fill -63 288 -63 -21 288 -21 voltaje_espacio:arena_marciana
execute in voltaje_espacio:marte run setblock -42 289 -42 voltaje_espacio:terraformador[facing=south]
execute in voltaje_espacio:marte if block -41 295 -41 voltaje_espacio:pieza_gigante run say OK el terraformador se monta entero
execute in voltaje_espacio:marte unless block -41 295 -41 voltaje_espacio:pieza_gigante run say FALLO el terraformador se monta entero
execute in voltaje_espacio:marte run data merge block -42 289 -42 {Energia:2000000,Bio:1500,Agua:{Fluid:{id:"minecraft:water",amount:30000}},Entrada:{Size:3,Items:[{Slot:0,id:"minecraft:oak_leaves",count:8},{Slot:1,id:"minecraft:packed_ice",count:2}]}}
execute in voltaje_espacio:marte run summon villager -40 289 -39 {NoAI:1b,Tags:["luna","tverde"]}
schedule function prueba:terraformador_mirar 40s

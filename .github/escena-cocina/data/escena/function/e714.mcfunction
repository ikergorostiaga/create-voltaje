ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
gamemode spectator @a
time set 12700
data modify block 3 -60 10 Quiero set value 0b
kill @e[type=voltaje_cocina:cliente]
kill @e[type=voltaje_cocina:robot_camarero]
kill @e[type=item]
data modify block -4 -60 -1 Plato0 set value {}
data modify block -4 -60 -1 Plato1 set value {}
data modify block -4 -60 -1 Plato2 set value {}
data modify block -4 -60 -1 Plato3 set value {}
data modify block -4 -60 -1 Plato4 set value {}
data modify block -4 -60 -1 Plato5 set value {}
data modify block -2 -60 -1 Plato0 set value {}
data modify block -2 -60 -1 Plato1 set value {}
data modify block -2 -60 -1 Plato2 set value {}
data modify block -2 -60 -1 Plato3 set value {}
data modify block -2 -60 -1 Plato4 set value {}
data modify block -2 -60 -1 Plato5 set value {}
data modify block 0 -60 -1 Plato0 set value {}
data modify block 0 -60 -1 Plato1 set value {}
data modify block 0 -60 -1 Plato2 set value {}
data modify block 0 -60 -1 Plato3 set value {}
data modify block 0 -60 -1 Plato4 set value {}
data modify block 0 -60 -1 Plato5 set value {}
data modify block 2 -60 -1 Plato0 set value {}
data modify block 2 -60 -1 Plato1 set value {}
data modify block 2 -60 -1 Plato2 set value {}
data modify block 2 -60 -1 Plato3 set value {}
data modify block 2 -60 -1 Plato4 set value {}
data modify block 2 -60 -1 Plato5 set value {}
data modify block 4 -60 -1 Plato0 set value {}
data modify block 4 -60 -1 Plato1 set value {}
data modify block 4 -60 -1 Plato2 set value {}
data modify block 4 -60 -1 Plato3 set value {}
data modify block 4 -60 -1 Plato4 set value {}
data modify block 4 -60 -1 Plato5 set value {}
data modify block -4 -60 -1 Plato0 set value {id:"voltaje_cocina:ensalada",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block -4 -60 -1 Plato1 set value {id:"voltaje_cocina:hamburguesa",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block -4 -60 -1 Plato2 set value {id:"voltaje_cocina:tacos",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block -4 -60 -1 Plato3 set value {id:"voltaje_cocina:sushi",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block -4 -60 -1 Plato4 set value {id:"voltaje_cocina:helado",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block -4 -60 -1 Plato5 set value {id:"voltaje_cocina:tortilla",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block -2 -60 -1 Plato0 set value {id:"voltaje_cocina:paella",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block -2 -60 -1 Plato1 set value {id:"voltaje_cocina:pulpo",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block -2 -60 -1 Plato2 set value {id:"voltaje_cocina:crema_setas",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block -2 -60 -1 Plato3 set value {id:"voltaje_cocina:curry",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block -2 -60 -1 Plato4 set value {id:"voltaje_cocina:cocido",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block -2 -60 -1 Plato5 set value {id:"voltaje_cocina:patatas_fritas",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block 0 -60 -1 Plato0 set value {id:"voltaje_cocina:churros",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block 0 -60 -1 Plato1 set value {id:"voltaje_cocina:alitas",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block 0 -60 -1 Plato2 set value {id:"voltaje_cocina:pizza",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block 0 -60 -1 Plato3 set value {id:"voltaje_cocina:tarta_tesla",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block 0 -60 -1 Plato4 set value {id:"voltaje_cocina:macarons",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block 0 -60 -1 Plato5 set value {id:"voltaje_cocina:ensalada",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block 2 -60 -1 Plato0 set value {id:"voltaje_cocina:hamburguesa",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block 2 -60 -1 Plato1 set value {id:"voltaje_cocina:tacos",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block 2 -60 -1 Plato2 set value {id:"voltaje_cocina:sushi",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block 2 -60 -1 Plato3 set value {id:"voltaje_cocina:helado",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block 2 -60 -1 Plato4 set value {id:"voltaje_cocina:tortilla",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block 2 -60 -1 Plato5 set value {id:"voltaje_cocina:paella",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block 4 -60 -1 Plato0 set value {id:"voltaje_cocina:pulpo",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block 4 -60 -1 Plato1 set value {id:"voltaje_cocina:crema_setas",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block 4 -60 -1 Plato2 set value {id:"voltaje_cocina:curry",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block 4 -60 -1 Plato3 set value {id:"voltaje_cocina:cocido",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block 4 -60 -1 Plato4 set value {id:"voltaje_cocina:patatas_fritas",count:1,components:{"voltaje_cocina:estrellas":3}}
data modify block 4 -60 -1 Plato5 set value {id:"voltaje_cocina:churros",count:1,components:{"voltaje_cocina:estrellas":3}}
summon voltaje_cocina:robot_camarero -2.5 -60 1.5 {Energia:60000,Color:9}
summon voltaje_cocina:robot_camarero 2.5 -60 1.5 {Energia:60000,Color:3}
data modify block 3 -60 10 Quiero set value 1b
tp @a -1.5 -58 6 facing 0.5 -59 14
schedule function escena:e714_s 4s
schedule function escena:e714a 5s

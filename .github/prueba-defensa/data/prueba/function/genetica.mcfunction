# --- Voltaje 0.23: el laboratorio genético y sus quimeras
fill 700 -61 700 735 -61 735 stone
fill 700 -60 700 735 -52 735 air
setblock 706 -60 706 voltaje:laboratorio_genetico[facing=south]
execute if block 705 -57 705 voltaje:pieza_gigante run say OK el laboratorio se monta entero
execute unless block 705 -57 705 voltaje:pieza_gigante run say FALLO el laboratorio se monta entero
data merge block 706 -60 706 {Energy:400000,Cuerpo:"minecraft:horse",Gen:"minecraft:phantom",Montura:1b,Progreso:760}
# una que echa fuego, metida en un charco de lava; otra que pelea; otra que da comida
fill 720 -61 704 724 -61 708 lava
summon voltaje:quimera 722 -60 706 {Cuerpo:"minecraft:pig",Gen:"minecraft:blaze",Tags:["luna","gfuego"]}
summon voltaje:quimera 714 -60 724 {Cuerpo:"minecraft:wolf",Gen:"minecraft:creeper",Tags:["luna","gpelea"]}
summon husk 717 -60 724 {NoAI:1b,Tags:["luna","gmalo"],PersistenceRequired:1b}
summon voltaje:quimera 730 -60 730 {Cuerpo:"minecraft:chicken",Gen:"minecraft:cow",Cosecha:30,Tags:["luna","ggranja"]}
summon voltaje:quimera 704 -60 730 {Cuerpo:"minecraft:cow",Gen:"minecraft:donkey",Montura:1b,Tags:["luna","gbodega"],Bodega:[{Slot:0b,id:"minecraft:diamond",count:5}]}
schedule function prueba:genetica_pega 1s
schedule function prueba:genetica_mirar 8s

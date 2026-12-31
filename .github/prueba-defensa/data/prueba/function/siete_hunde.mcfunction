execute unless entity @e[tag=siete_balandra] run say OK la balandra se va al fondo
execute if entity @e[tag=siete_balandra] run say FALLO la balandra se va al fondo
execute unless entity @e[tag=siete_galeon] run say OK el galeón se va al fondo
execute if entity @e[tag=siete_galeon] run say FALLO el galeón se va al fondo
execute if entity @e[type=item,nbt={Item:{id:"voltaje_defensa:cofre_pirata"}}] run say OK los barcos hundidos sueltan su cofre
execute unless entity @e[type=item,nbt={Item:{id:"voltaje_defensa:cofre_pirata"}}] run say FALLO los barcos hundidos sueltan su cofre
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
# una salva de los cañones de proa contra una balandra
summon voltaje_defensa:barco_guerra 0 -57 40 {Energia:1500000,Obuses:20,Salva:1b,Tags:["siete_barco"]}
summon voltaje_defensa:balandra_pirata 0 -57 66 {PersistenceRequired:1b,NoAI:1b,Tags:["siete_balandra"]}
# la noche pirata, con mar cerca y sin él
setblock 0 -60 0 voltaje_defensa:nucleo_base
data merge block 0 -60 0 {Oleada:8,Noche:5,Vida:3000,Energy:0,Dificultad:1}
setblock 0 -60 -100 voltaje_defensa:nucleo_base
data merge block 0 -60 -100 {Oleada:1,Noche:5,Vida:200,Energy:0,Dificultad:1}
schedule function prueba:siete_salva 3s
schedule function prueba:siete_noche 26s

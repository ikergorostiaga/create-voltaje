summon marker ~ ~ ~ {Tags:["pu"]}
fill ~-6 ~ ~-6 ~6 ~9 ~6 air
fill ~-6 ~-1 ~-6 ~6 ~-1 ~6 voltaje_espacio:ladrillos_marcianos
fill ~-1 ~ ~-1 ~1 ~ ~1 voltaje:suelo_plataforma
setblock ~ ~ ~ voltaje:plataforma_lanzamiento
data merge block ~ ~ ~ {Gasolina:{Fluid:{id:"voltaje:gasolina",amount:9000}}}
place template escena:torre_north ~ ~ ~2
data merge block ~ ~ ~2 {Torre:"Colonia Ares",Salida:0,Energia:90000}

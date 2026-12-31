execute if entity @e[tag=seis_cerdo] run say OK al caer la nave vuelve el cerdo
execute unless entity @e[tag=seis_cerdo] run say FALLO al caer la nave vuelve el cerdo
execute unless entity @e[tag=seis_caza] run say OK el caza se estrella y desaparece
execute if entity @e[tag=seis_caza] run say FALLO el caza se estrella y desaparece
execute if entity @e[type=item,nbt={Item:{id:"voltaje_defensa:aleacion_alienigena"}}] run say OK los ovnis dejan aleación alienígena
execute unless entity @e[type=item,nbt={Item:{id:"voltaje_defensa:aleacion_alienigena"}}] run say FALLO los ovnis dejan aleación alienígena
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
setblock 90 -60 60 air
setblock -100 -60 101 air
setblock -100 -60 100 air
# la nave nodriza, con un robot debajo
summon voltaje_defensa:nave_nodriza 0 -43 0 {Estado:1,PersistenceRequired:1b,Tags:["seis_nodriza"]}
summon voltaje_defensa:soldado_robot 3 -60 3 {NoAI:1b,Tags:["seis_debajo"]}
schedule function prueba:seis_golpes 18s

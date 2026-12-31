execute positioned 24.5 -60 0.5 unless entity @e[tag=d4a,distance=..5,nbt={DeathTime:0s}] run say OK y lo lanza lejos
execute positioned 24.5 -60 0.5 if entity @e[tag=d4a,distance=..5,nbt={DeathTime:0s}] run say FALLO y lo lanza lejos
execute unless entity @e[tag=d4a,nbt={Health:20.0f}] run say OK y se hace daño al caer
execute if entity @e[tag=d4a,nbt={Health:20.0f}] run say FALLO y se hace daño al caer
execute positioned -4.5 -60 0.5 if entity @e[tag=d2a,distance=..8] run say OK el látigo se trae al enganchado
execute positioned -4.5 -60 0.5 unless entity @e[tag=d2a,distance=..8] run say FALLO el látigo se trae al enganchado
execute unless entity @e[tag=d6a,nbt={Health:20.0f}] run say OK los misiles alcanzan al primero
execute if entity @e[tag=d6a,nbt={Health:20.0f}] run say FALLO los misiles alcanzan al primero
execute unless entity @e[tag=d6b,nbt={Health:20.0f}] run say OK los misiles alcanzan al segundo
execute if entity @e[tag=d6b,nbt={Health:20.0f}] run say FALLO los misiles alcanzan al segundo
execute unless entity @e[tag=d6c,nbt={Health:20.0f}] run say OK los misiles alcanzan al tercero
execute if entity @e[tag=d6c,nbt={Health:20.0f}] run say FALLO los misiles alcanzan al tercero
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
fill -20 -60 -8 80 -56 40 air
schedule function prueba:cromo_cerebro 1s

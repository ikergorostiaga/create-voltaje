execute if entity @e[tag=suelo,x=-52,y=-64,z=92,dx=4,dy=1,dz=4] run say OK el suelo falso tira al zombi al foso
execute unless entity @e[tag=suelo,x=-52,y=-64,z=92,dx=4,dy=1,dz=4] run say FALLO el suelo falso tira al zombi al foso
execute if entity @e[tag=suelo_vaca,x=-52,y=-60,z=100,dx=4,dy=1,dz=4] run say OK el suelo falso aguanta a la vaca
execute unless entity @e[tag=suelo_vaca,x=-52,y=-60,z=100,dx=4,dy=1,dz=4] run say FALLO el suelo falso aguanta a la vaca
execute unless entity @e[tag=prensa] run say OK la prensa aplasta al zombi
execute if entity @e[tag=prensa] run say FALLO la prensa aplasta al zombi
execute if entity @e[tag=prensa_vaca] run say OK la prensa no toca a la vaca
execute unless entity @e[tag=prensa_vaca] run say FALLO la prensa no toca a la vaca
execute if block -29 -58 95 voltaje_defensa:hoja_puente run say OK el puente se levanta con redstone
execute unless block -29 -58 95 voltaje_defensa:hoja_puente run say FALLO el puente se levanta con redstone
data get block -30 -60 95
execute if block -29 -60 98 voltaje_defensa:puente_levadizo[alzado=true] run say OK el tablero del puente deja el hueco libre
execute unless block -29 -60 98 voltaje_defensa:puente_levadizo[alzado=true] run say FALLO el tablero del puente deja el hueco libre
execute unless entity @e[tag=puente,x=-30,y=-60,z=95,dx=2,dy=4,dz=3] run say OK el puente lanza al zombi
execute if entity @e[tag=puente,x=-30,y=-60,z=95,dx=2,dy=4,dz=3] run say FALLO el puente lanza al zombi
execute if block 0 -60 100 voltaje_defensa:boton_panico[activa=true] run say OK el botón del pánico salta con redstone
execute unless block 0 -60 100 voltaje_defensa:boton_panico[activa=true] run say FALLO el botón del pánico salta con redstone
execute if block 0 -60 95 oak_door[open=false] if block 0 -59 95 oak_door[open=false] if block 3 -60 95 oak_trapdoor[open=false] if block 6 -60 95 oak_fence_gate[open=false] run say OK el botón cierra puertas, trampillas y verjas
execute unless block 0 -60 95 oak_door[open=false] run say FALLO el botón cierra la puerta
execute unless block 3 -60 95 oak_trapdoor[open=false] run say FALLO el botón cierra la trampilla
execute unless block 6 -60 95 oak_fence_gate[open=false] run say FALLO el botón cierra la verja
execute if block 9 -60 95 voltaje:sirena[activa=true] if block 12 -60 95 voltaje:foco[activa=true] run say OK el botón enciende la sirena y el foco
execute unless block 9 -60 95 voltaje:sirena[activa=true] run say FALLO el botón enciende la sirena
execute unless block 12 -60 95 voltaje:foco[activa=true] run say FALLO el botón enciende el foco
execute if block 30 -60 97 voltaje_defensa:consola_bunker if block 30 -60 92 voltaje_defensa:puerta_bunker if block 27 -58 92 voltaje_defensa:casco_bunker[parte=esquina] if block 32 -60 97 gray_bed run say OK la cápsula monta el búnker
execute unless block 30 -60 97 voltaje_defensa:consola_bunker run say FALLO la cápsula monta el búnker (consola)
execute unless block 30 -60 92 voltaje_defensa:puerta_bunker run say FALLO la cápsula monta el búnker (puerta)
execute unless block 27 -58 92 voltaje_defensa:casco_bunker[parte=esquina] run say FALLO la cápsula monta el búnker (paredes)
execute unless block 32 -60 97 gray_bed run say FALLO la cápsula monta el búnker (cama)
execute if entity @e[tag=heli,x=52,y=-61,z=92,dx=6,dy=3,dz=6] run say OK el helicóptero espera en el suelo
execute unless entity @e[tag=heli,x=52,y=-61,z=92,dx=6,dy=3,dz=6] run say FALLO el helicóptero espera en el suelo
execute if entity @e[tag=sub] run say OK el submarino flota
execute unless entity @e[tag=sub] run say FALLO el submarino flota
data get entity @e[tag=sub,limit=1] Pos
# y ahora, al revés: baja el puente y se pliega el búnker
setblock -31 -60 95 air
setblock 28 -59 94 stone
data merge block 30 -60 97 {Paso:0}
schedule function prueba:cuatro_fin 4s

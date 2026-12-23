kill @e[type=voltaje_defensa:gusano_acero]
kill @e[tag=cebo]
setblock 0 -60 -80 voltaje_defensa:cuartel_robots
data merge block 0 -60 -80 {Energy:200000,Items:{Size:2,Items:[{Slot:0,id:"voltaje:lingote_acero",count:16},{Slot:1,id:"voltaje:circuito",count:4}]}}
kill @e[type=item]
clear @a
tp @a 0.5 -60 -77.4 180 32
say ESCENA 47
schedule function escena:e48 9s

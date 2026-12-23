# los soldados del cuartel atraerían al Gusano hacia allí: solo queda el cebo
kill @e[type=voltaje_defensa:soldado_robot]
setblock 0 -60 -80 air
kill @e[type=item]
summon voltaje_defensa:soldado_robot 14 -60 -106 {NoAI:1b,Invulnerable:1b,Tags:["cebo"],Rotation:[0f,0f]}
summon voltaje_defensa:gusano_acero -4 -64 -106
setblock 11 -57 -88 barrier
tp @a 11.5 -56 -87.5 180 6
say ESCENA 46
schedule function escena:e47 16s

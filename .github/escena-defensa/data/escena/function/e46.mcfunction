summon voltaje_defensa:soldado_robot 20 -60 -105 {NoAI:1b,Invulnerable:1b,Tags:["cebo"],Rotation:[0f,0f]}
summon voltaje_defensa:gusano_acero 0 -64 -105
setblock 14 -58 -88 barrier
tp @a 14.5 -57 -87.5 180 5
say ESCENA 46
schedule function escena:e47 16s

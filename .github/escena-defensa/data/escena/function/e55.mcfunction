setblock 60 -56 -108 barrier
tp @a 60.5 -55 -107.5 180 8
summon voltaje_defensa:explosion_misil 60 -60 -135 {Tipo:1,Rompe:1b}
say ESCENA 55
schedule function escena:e56 10s

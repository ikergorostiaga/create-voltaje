execute if entity @e[tag=para,nbt={Paracaidas:0b,OnGround:1b}] run say OK el paracaidista llega al suelo y suelta el paracaídas
execute unless entity @e[tag=para,nbt={Paracaidas:0b,OnGround:1b}] run say FALLO el paracaidista llega al suelo y suelta el paracaídas
data get entity @e[tag=para,limit=1] Pos
execute if entity @e[tag=titan] run say FALLO el Titán desaparece al morir
execute unless entity @e[tag=titan] run say OK el Titán desaparece al morir
fill -60 -60 88 70 -52 108 air
fill -60 -61 88 70 -61 108 grass_block
fill 58 -61 -102 88 -40 -74 air
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
# oleada 30: el jefe es el Titán
setblock 0 -60 0 voltaje_defensa:nucleo_base
data merge block 0 -60 0 {Oleada:30,Vida:200,Energy:0,Dificultad:1}
setblock 0 -60 1 redstone_block
schedule function prueba:cinco_oleada 8s

# el juego la pone a su altura: con el patio en la superficie y la sala 19 bloques por debajo
execute positioned 1000 100 1000 run place structure voltaje:central_nuclear 1000 100 1000
execute if entity @e[type=voltaje:argos,x=900,y=-64,z=900,dx=200,dy=380,dz=200] run say OK el juego sabe poner la central en el mundo
execute unless entity @e[type=voltaje:argos,x=900,y=-64,z=900,dx=200,dy=380,dz=200] run say FALLO el juego sabe poner la central en el mundo
kill @e[type=voltaje:argos,x=900,y=-64,z=900,dx=200,dy=380,dz=200]
kill @e[type=voltaje:rodador,x=900,y=-64,z=900,dx=200,dy=380,dz=200]
kill @e[type=voltaje:zombi_irradiado,x=900,y=-64,z=900,dx=200,dy=380,dz=200]
forceload remove 928 928 1071 1071

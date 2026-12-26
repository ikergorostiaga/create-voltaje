execute unless entity @e[tag=cargos] run say OK Argos revienta al morir
execute if entity @e[tag=cargos] run say FALLO Argos revienta al morir
execute if entity @e[type=item,nbt={Item:{id:"voltaje:nucleo_argos"}}] run say OK y deja su núcleo
execute unless entity @e[type=item,nbt={Item:{id:"voltaje:nucleo_argos"}}] run say FALLO y deja su núcleo
kill @e[type=voltaje:rodador]
kill @e[type=voltaje:zombi_irradiado]
kill @e[type=item,x=760,y=-60,z=760,dx=48,dy=40,dz=50]
forceload remove 752 752 815 815

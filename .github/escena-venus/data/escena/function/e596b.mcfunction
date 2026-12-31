execute in voltaje_espacio:venus if entity @a[x=-9000,z=-9000,dx=18000,dz=18000,y=241,dy=100,nbt={RootVehicle:{Entity:{id:"voltaje_espacio:globo_venusiano"}}}] run say OK el globo sube con la tecla de saltar
execute in voltaje_espacio:venus unless entity @a[x=-9000,z=-9000,dx=18000,dz=18000,y=241,dy=100,nbt={RootVehicle:{Entity:{id:"voltaje_espacio:globo_venusiano"}}}] run say FALLO el globo sube con la tecla de saltar
execute if entity @a[advancements={voltaje_espacio:globo=true}] run say OK y da su logro
execute unless entity @a[advancements={voltaje_espacio:globo=true}] run say FALLO y da su logro

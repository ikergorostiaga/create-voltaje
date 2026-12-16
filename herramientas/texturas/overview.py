import render
B='voltaje:block/'; I='voltaje:item/'
cab=lambda n:[B+n+'_core',(B+n+'_arm',0,90),(B+n+'_arm',0,270)]
items=[('dinamo',[I+'dinamo']),('motor',[I+'motor_electrico']),('bateria',[B+'bateria_3']),('creativa',[B+'bateria_creativa']),
 ('medidor',[B+'medidor_2']),('horno',[B+'horno_electrico']),('horno on',[B+'horno_electrico_on']),('trituradora',[B+'trituradora']),
 ('trit on',[B+'trituradora_on']),('generador',[B+'generador_combustion']),('gen on',[B+'generador_combustion_on']),('calentador',[B+'calentador']),
 ('calent on',[B+'calentador_on']),('calent super',[B+'calentador_super']),('cargador',[B+'cargador']),('lampara',[B+'lampara_electrica_off']),
 ('lampara on',[B+'lampara_electrica_on']),('iman',[B+'electroiman']),('tesla',[B+'bobina_tesla']),('solar',[B+'panel_solar']),
 ('emisora',[B+'antena_emisora']),('receptora',[B+'antena_receptora']),('cable',cab('cable')),('cable oro',cab('cable_oro')),('super',cab('cable_superconductor'))]
import sys
render.sheet(items,path=sys.argv[1] if len(sys.argv)>1 else '/tmp/overview.png',cols=7,size=170,views=((225,30),))

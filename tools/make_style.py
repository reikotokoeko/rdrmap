# Генерирует app/src/main/assets/rdr2-layers.json (стиль в духе мини-карты RDR 2)
import json
INK="#2f2a26"; ROAD="#4a4642"; BG="#d6ae74"; BLD="#cfa66a"; LOT="#dbb67f"; WATER="#9b957f"
def w(*stops): return {"base":1.4,"stops":[[z,v] for z,v in stops]}
nt=["!in","brunnel","tunnel"]
def road(id,classes,color,widths,minzoom,filt=None,extra=None):
    f=["all",["in","class"]+classes]
    if filt: f.append(filt)
    l={"id":id,"type":"line","source":"__SRC__","source-layer":"transportation","minzoom":minzoom,"filter":f,
       "layout":{"line-cap":"butt","line-join":"round"},"paint":{"line-color":color,"line-width":w(*widths)}}
    if extra: l["paint"].update(extra)
    return l
L=[]
A=L.append
A({"id":"bg","type":"background","paint":{"background-color":BG}})
A({"id":"landcover","type":"fill","source":"__SRC__","source-layer":"landcover","paint":{"fill-color":"#cfa56a","fill-opacity":.55}})
A({"id":"landuse","type":"fill","source":"__SRC__","source-layer":"landuse","filter":["in","class","residential","suburb","neighbourhood","industrial","commercial","retail","cemetery","school","hospital"],"paint":{"fill-color":LOT,"fill-opacity":.5}})
A({"id":"park","type":"fill","source":"__SRC__","source-layer":"park","paint":{"fill-color":LOT}})
A({"id":"park-edge","type":"line","source":"__SRC__","source-layer":"park","minzoom":13,"paint":{"line-color":ROAD,"line-width":w([13,.8],[18,1.6]),"line-dasharray":[3,2.5]}})
A({"id":"water","type":"fill","source":"__SRC__","source-layer":"water","paint":{"fill-color":WATER}})
A({"id":"water-edge","type":"line","source":"__SRC__","source-layer":"water","paint":{"line-color":"#6f6957","line-width":.9}})
A({"id":"waterway","type":"line","source":"__SRC__","source-layer":"waterway","paint":{"line-color":WATER,"line-width":w([8,.8],[16,5])}})
A({"id":"building","type":"fill","source":"__SRC__","source-layer":"building","minzoom":13.5,"paint":{"fill-color":BLD}})
A({"id":"building-edge","type":"line","source":"__SRC__","source-layer":"building","minzoom":14.5,"paint":{"line-color":ROAD,"line-width":w([14.5,.5],[19,1.3])}})
A(road("rail",["rail","transit"],ROAD,[[9,.7],[16,1.8]],8,nt,{"line-dasharray":[3,3]}))
A(road("road-minor",["minor","service","track","path"],ROAD,[[13,.7],[16,2.4],[19,11]],13,nt))
A(road("road-tertiary",["tertiary"],ROAD,[[10,.8],[14,2.6],[19,16]],10,nt))
A(road("road-secondary",["secondary"],ROAD,[[8,.9],[14,3.4],[19,20]],8,nt))
A(road("road-primary",["primary"],ROAD,[[6,1],[14,4.2],[19,24]],6,nt))
A(road("road-trunk",["trunk","motorway"],ROAD,[[5,1.1],[14,5],[19,26]],5,nt))
A(road("road-tunnel",["minor","service","tertiary","secondary","primary","trunk","motorway"],ROAD,[[13,.7],[17,3]],13,["==","brunnel","tunnel"],{"line-dasharray":[2,2],"line-opacity":.6}))
A({"id":"boundary","type":"line","source":"__SRC__","source-layer":"boundary","filter":["<=","admin_level",4],"paint":{"line-color":ROAD,"line-width":1,"line-dasharray":[4,2,1,2]}})
NAME=["coalesce",["get","name:ru"],["get","name"]]
halo={"text-color":INK,"text-halo-color":BG,"text-halo-width":1.8}
A({"id":"water-name","type":"symbol","source":"__SRC__","source-layer":"water_name","layout":{"text-field":NAME,"text-font":["RdrSerifItalic"],"text-size":13,"text-letter-spacing":.15},"paint":{"text-color":"#4a4533","text-halo-color":WATER,"text-halo-width":1}})
A({"id":"road-name","type":"symbol","source":"__SRC__","source-layer":"transportation_name","minzoom":14,"layout":{"symbol-placement":"line","text-field":NAME,"text-font":["RdrSans"],"text-size":w([14,10],[18,13]),"text-letter-spacing":.05},"paint":halo})
# значки мест (картинки рисуются в приложении)
CATS=[("bar",["bar","pub","biergarten","alcohol_shop"]),("lodging",["lodging","hotel","hostel","motel","guest_house"]),
 ("food",["restaurant","fast_food","cafe","food_court","ice_cream"]),("shop",["shop","grocery","convenience","supermarket","clothing_store","department_store","mall"]),
 ("health",["hospital","pharmacy","doctors","dentist","clinic","veterinary"]),("bank",["bank","atm"]),("police",["police","fire_station","town_hall","courthouse"]),
 ("fuel",["fuel","charging_station"]),("misc",["museum","attraction","monument","viewpoint","place_of_worship","theatre","cinema","library","castle"])]
for name,cl in CATS:
    A({"id":"ic-"+name,"type":"symbol","source":"__SRC__","source-layer":"poi","minzoom":15.3,"filter":["in","class"]+cl,
       "layout":{"icon-image":"ic-"+name,"icon-size":w([15.3,.26],[19,.46]),"icon-allow-overlap":False,"icon-padding":4},
       "paint":{}})
    A({"id":"ic-"+name+"-name","type":"symbol","source":"__SRC__","source-layer":"poi","minzoom":17.8,"filter":["in","class"]+cl,
       "layout":{"text-field":NAME,"text-font":["RdrSans"],"text-size":10,"text-offset":[0,1.9],"text-anchor":"top","text-optional":True,"text-max-width":7,"text-transform":"uppercase","text-letter-spacing":.04},
       "paint":halo})
def place(id,cls,size,minz,font="RdrSans",up=True,ls=.04,mw=8):
    lay={"text-field":NAME,"text-font":[font],"text-size":size,"text-letter-spacing":ls,"text-max-width":mw}
    if up: lay["text-transform"]="uppercase"
    return {"id":id,"type":"symbol","source":"__SRC__","source-layer":"place","minzoom":minz,"filter":["in","class"]+cls,"layout":lay,"paint":halo}
A(place("place-country",["country"],w([2,12],[6,20]),1,"RdrSerif",True,.45,6))
A(place("place-state",["state","province"],w([4,12],[8,18]),4,"RdrSerif",True,.4,6))
A(place("place-city",["city"],w([5,12],[12,20]),4,"RdrSans",True,.05))
A(place("place-town",["town"],w([8,10],[14,15]),8,"RdrSans",True,.05))
A(place("place-village",["village"],w([10,9],[15,12]),10,"RdrSans",True,.05))
A(place("place-region",["suburb","quarter","neighbourhood","hamlet"],w([12,10],[16,15]),12,"RdrSerif",True,.35,6))
json.dump(L,open("app/src/main/assets/rdr2-layers.json","w"),ensure_ascii=False)
print(len(L))

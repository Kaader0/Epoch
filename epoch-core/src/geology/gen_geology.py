"""
Epoch geology generator: writes every model, blockstate, texture, recipe, vein and tag for the TFC ores in
com.epoch.epochcore.geology into src/geology/geology_resources.zip, which build.gradle unpacks into the jar.
It also adds the ore names to assets/epochcore/lang/en_us.json and the ore blocks to the pickaxe tag.

Edit the table M below (host rocks, colour, NTM output, vein settings), keep Mineral.java in step, then run
    python epoch-core/src/geology/gen_geology.py
from the Epoch1 folder. Needs Pillow (pip install pillow). Textures are recoloured from TFC's sphalerite and
TFC Ore Washing's galena art in ../mods.
"""
import io, json, os, zipfile
from PIL import Image
HERE=os.path.dirname(os.path.abspath(__file__))
CORE=os.path.dirname(os.path.dirname(HERE))
REPO=os.path.dirname(CORE)
TFC=os.path.join(REPO,'mods/TerraFirmaCraft/src/main/resources/assets/tfc')
OW=os.path.join(REPO,'mods/TFC-Ore-Washing/src/main/resources/assets/tfcorewashing/textures/item')
RES=os.path.join(CORE,'src/main/resources')
ZIP=zipfile.ZipFile(os.path.join(HERE,'geology_resources.zip'),'w',zipfile.ZIP_DEFLATED)
files=[]
def w(path,obj):
    ZIP.writestr(path,json.dumps(obj,indent=2,ensure_ascii=False)+'\n'); files.append(path)
# id, name, washed_by_orewashing, hosts, colour, output, vein(rarity,size,density,min,max,weights poor/normal/rich)
M=[
 ('uraninite','Uraninite',True,['granite','diorite','gneiss'],(70,80,40),'hbm:powder_uranium',(120,25,0.4,-64,0,(40,40,20))),
 ('ilmenite','Ilmenite',False,['gabbro','basalt','diorite'],(50,50,60),'hbm:powder_titanium',(60,35,0.5,-64,30,(30,45,25))),
 ('rutile','Rutile',False,['gneiss','quartzite','slate'],(150,60,30),'hbm:powder_titanium',(70,30,0.45,-48,40,(35,45,20))),
 ('monazite','Monazite',False,['granite','diorite','gneiss'],(180,120,60),'hbm:chunk_ore_rare',(140,20,0.35,-64,10,(45,40,15))),
 ('wolframite','Wolframite',False,['granite','diorite','quartzite'],(60,45,35),'hbm:powder_tungsten',(90,30,0.45,-64,20,(35,45,20))),
 ('scheelite','Scheelite',False,['marble','limestone','dolomite'],(230,220,170),'hbm:powder_tungsten',(90,30,0.45,-40,40,(35,45,20))),
 ('bauxite','Bauxite',True,['basalt','granite','rhyolite','claystone'],(190,90,50),'hbm:powder_aluminium',(35,30,0.5,50,130,(60,30,10))),
 ('fluorite','Fluorite',False,['limestone','dolomite','granite'],(150,80,200),'hbm:fluorite',(55,35,0.5,-32,60,(30,45,25))),
 ('galena','Galena',True,['limestone','dolomite','shale','chert'],(120,125,135),'hbm:powder_lead',(45,40,0.55,-48,40,(30,45,25))),
 ('beryl','Beryl',False,['granite','gneiss','quartzite'],(90,190,160),'hbm:powder_beryllium',(130,18,0.35,-48,30,(45,40,15))),
 ('bertrandite','Bertrandite',False,['granite','rhyolite','gneiss'],(220,210,160),'hbm:powder_beryllium',(150,18,0.3,-40,40,(45,40,15))),
 ('chrysotile','Chrysotile',False,['gabbro','basalt'],(160,180,130),'hbm:powder_asbestos',(250,15,0.3,-64,0,(50,40,10))),
 ('bastnasite','Bastnäsite',False,['granite','rhyolite','gneiss'],(190,150,70),'hbm:chunk_ore_rare',(140,20,0.35,-48,30,(45,40,15))),
]
GR=['poor','normal','rich']; GA=['small']+GR
CHUNKS={'small':2,'poor':3,'normal':5,'rich':7}
lang={}
def tint(src,dst,col):
    im=Image.open(src).convert('RGBA'); px=im.load()
    for y in range(im.height):
        for x in range(im.width):
            r,g,b,a=px[x,y]
            if a==0: continue
            l=(0.299*r+0.587*g+0.114*b)/110.0
            px[x,y]=tuple(min(255,int(c*l)) for c in col)+(a,)
    b=io.BytesIO(); im.save(b,'PNG'); ZIP.writestr(dst,b.getvalue()); files.append(dst)
pebble=json.load(open(f'{TFC}/models/block/groundcover/sphalerite.json')); pebble.pop('credit',None)
def sluice(out,pile):
    return {'type':'minecraft:fishing','pools':[
        {'rolls':1,'entries':[{'type':'minecraft:item','name':out}]},
        {'rolls':1,'entries':[{'type':'minecraft:item','name':'tfcorewashing:pile_black_sand'}]},
        {'rolls':1,'entries':[{'type':'minecraft:item','name':pile,'conditions':[{'condition':'minecraft:random_chance','chance':0.25}]}]}]}
ores_tag=[]; small_tags=[]; piece_tags={}; vein_ids=[]; small_items=[]; pieces=[]
for mid,name,ow,hosts,col,out,vein in M:
    A='assets/epochcore'
    for g in GR: tint(f'{TFC}/textures/block/ore/{g}_sphalerite.png',f'{A}/textures/block/ore/{g}_{mid}.png',col)
    for g in GA: tint(f'{TFC}/textures/item/ore/{g}_sphalerite.png',f'{A}/textures/item/ore/{g}_{mid}.png',col)
    for g in GA:
        w(f'{A}/models/item/ore/{g}_{mid}.json',{'parent':'item/generated','textures':{'layer0':f'epochcore:item/ore/{g}_{mid}'}})
        lang[f'item.epochcore.ore.{g}_{mid}']=f'{g.capitalize()} {name}'
        piece_tags.setdefault(f'c:ores/piece/{mid}/{g}',[]).append(f'epochcore:ore/{g}_{mid}')
        pieces.append(f'epochcore:ore/{g}_{mid}')
    small_items.append(f'epochcore:ore/small_{mid}')
    for g in GR:
        for r in hosts:
            bid=f'ore/{g}_{mid}/{r}'
            w(f'{A}/models/block/{bid}.json',{'parent':'tfc:block/ore','render_type':'minecraft:cutout','textures':{'all':f'tfc:block/rock/raw/{r}','overlay':f'epochcore:block/ore/{g}_{mid}'}})
            w(f'{A}/blockstates/{bid}.json',{'variants':{'':{'model':f'epochcore:block/{bid}'}}})
            w(f'{A}/models/item/{bid}.json',{'parent':f'epochcore:block/{bid}'})
            lang[f'block.epochcore.ore.{g}_{mid}.{r}']=f'{g.capitalize()} {r.capitalize()} {name}'
            ores_tag.append(f'epochcore:{bid}')
    pm=json.loads(json.dumps(pebble)); pm['render_type']='minecraft:cutout'; pm['textures']={'0':f'epochcore:item/ore/normal_{mid}','particle':f'epochcore:item/ore/normal_{mid}'}
    w(f'{A}/models/block/groundcover/{mid}.json',pm)
    w(f'{A}/blockstates/ore/small_{mid}.json',{'variants':{'':[{'model':f'epochcore:block/groundcover/{mid}','y':y} if y else {'model':f'epochcore:block/groundcover/{mid}'} for y in (90,0,180,270)]}})
    lang[f'block.epochcore.ore.small_{mid}']=f'Small {name}'
    small_tags.append(f'epochcore:ore/small_{mid}')
    # washing
    ns='tfcorewashing' if ow else 'epochcore'
    rocky,chunks,dust=f'{ns}:rocky_chunks_{mid}',f'{ns}:chunks_{mid}',f'{ns}:dirty_dust_{mid}'
    D='data/epochcore/recipe/geology'
    for g in GA:
        w(f'{D}/hammer/{g}_{mid}.json',{'type':'tfc:advanced_shapeless_crafting','primary_ingredient':{'tag':'c:tools/hammer'},
           'remainder':{'modifiers':[{'type':'tfc:damage_crafting_remainder'}]},
           'ingredients':[{'item':f'epochcore:ore/{g}_{mid}'},{'tag':'c:tools/hammer'}],'result':{'id':rocky,'count':CHUNKS[g]}})
    final={'type':'create:splashing','ingredients':[{'item':dust}],'results':[{'id':out},{'id':'tfcorewashing:pile_black_sand','chance':0.5}],'processing_time':300}
    if ow:
        # replaces Ore Washing's own recipe, whose output (tfc_ie_addon:powder/...) does not exist without TFC IE Addon
        w(f'packs/epoch_geology/data/tfcorewashing/recipe/dirt_dusts/splashing/{mid}_dirt_dust_splashing.json',
          dict(final,results=final['results']+[{'id':f'tfcorewashing:dirty_pile_{mid}','chance':0.15}]))
        # Ore Washing's sluice table for this dust also points at the missing TFC IE Addon powder
        w(f'packs/epoch_geology/data/tfcorewashing/loot_table/deposit/dirty_dust/{mid}.json',sluice(out,f'tfcorewashing:dirty_pile_{mid}'))
    else:
        for stage,t in (('rocky_chunks','Rocky Chunks {}'),('chunks','Chunks {}'),('dirty_dust','Dirty Dust {}'),('dirty_pile','Dirty Pile {}')):
            tint(f'{OW}/{stage}_galena.png',f'{A}/textures/item/{stage}_{mid}.png',col)
            w(f'{A}/models/item/{stage}_{mid}.json',{'parent':'item/generated','textures':{'layer0':f'epochcore:item/{stage}_{mid}'}})
            lang[f'item.epochcore.{stage}_{mid}']=t.format(name)
        pile=f'epochcore:dirty_pile_{mid}'
        w(f'{D}/splashing/rocky_chunks_{mid}.json',{'type':'create:splashing','ingredients':[{'item':rocky}],
           'results':[{'id':chunks},{'id':f'tfc:rock/loose/{hosts[0]}','chance':0.6},{'id':pile,'chance':0.15}],'processing_time':300})
        w(f'{D}/milling/chunks_{mid}.json',{'type':'create:milling','ingredients':[{'item':chunks}],'results':[{'id':dust},{'id':pile,'chance':0.15}],'processing_time':300})
        w(f'{D}/crafting/dirty_dust_{mid}.json',{'type':'minecraft:crafting_shapeless','ingredients':[{'item':pile}]*4,'result':{'id':dust,'count':1}})
        # TFC sluice, like Ore Washing: rocky chunks -> chunks + loose rock (+ pile); dirty dust -> NTM item (+ black sand, pile)
        w(f'data/epochcore/tfc/deposit/rocky_chunk/{mid}.json',{'ingredient':{'item':rocky},'loot_table':f'epochcore:deposit/rocky_chunk/{mid}'})
        w(f'data/epochcore/loot_table/deposit/rocky_chunk/{mid}.json',{'type':'minecraft:empty','pools':[
            {'rolls':1,'entries':[{'type':'minecraft:item','name':chunks}]},
            {'rolls':1,'entries':[{'type':'minecraft:item','name':f'tfc:rock/loose/{hosts[0]}'}]},
            {'rolls':1,'entries':[{'type':'minecraft:item','name':pile,'conditions':[{'condition':'minecraft:random_chance','chance':0.25}]}]}]})
        w(f'data/epochcore/tfc/deposit/dirty_dust/{mid}.json',{'ingredient':{'item':dust},'loot_table':f'epochcore:deposit/dirty_dust/{mid}'})
        w(f'data/epochcore/loot_table/deposit/dirty_dust/{mid}.json',sluice(out,pile))
        final['results'].append({'id':pile,'chance':0.15})
        w(f'{D}/quern/chunks_{mid}.json',{'type':'tfc:quern','ingredient':{'item':chunks},'result':{'id':dust,'count':1}})
        w(f'{D}/splashing/dirty_dust_{mid}.json',final)
    # vein
    rar,size,dens,lo,hi,wt=vein
    shallow=hi>=30
    blocks=[{'replace':[f'tfc:rock/raw/{r}'],'with':[{'weight':wt[i],'block':f'epochcore:ore/{g}_{mid}/{r}'} for i,g in enumerate(GR)]} for r in hosts]
    cnt=2 if rar>=120 else 4
    w(f'data/epochcore/worldgen/configured_feature/vein/{mid}.json',{'type':'tfc:cluster_vein','config':{
        'rarity':rar,'density':dens,'min_y':lo,'max_y':hi,'size':size,'random_name':f'epoch_{mid}','blocks':blocks,
        # rarity 12: each ore column of the vein has a 1 in 12 chance to drop a small ore on the ground within 15 blocks.
        # depth 256: the ground may be any height above the vein (TFC's own deep veins use 35, so they show none)
        'indicator':{'rarity':12,'depth':256,'underground_rarity':1,'underground_count':0 if mid=='bauxite' else cnt,
                     'blocks':[{'block':f'epochcore:ore/small_{mid}'}]}}})
    w(f'data/epochcore/worldgen/placed_feature/vein/{mid}.json',{'feature':f'epochcore:vein/{mid}','placement':[]})
    vein_ids.append(f'epochcore:vein/{mid}')
# ---- TFC melting: ore pieces and Ore Washing's NTM powders melt into Epoch's molten NTM metals (EpochFluids)
# metal: (melt °C, specific heat, NTM ingot, NTM powder). Tungsten really melts at 3422 °C, past anything TFC can heat
# (a forge with bellows tops out near 1950 °C), so it melts at 1900: the hottest forge, on coal, with bellows.
METALS={
 'uranium':(1130,0.0086,'hbm:ingot_uranium','hbm:powder_uranium'),
 'titanium':(1668,0.0057,'hbm:ingot_titanium','hbm:powder_titanium'),
 'tungsten':(1900,0.0057,'hbm:ingot_tungsten','hbm:powder_tungsten'),
 'aluminium':(660,0.0111,'hbm:ingot_aluminium','hbm:powder_aluminium'),
 'lead':(327,0.0143,'hbm:ingot_lead','hbm:powder_lead'),
 'beryllium':(1287,0.0086,'hbm:ingot_beryllium','hbm:powder_beryllium'),
}
MELTS={'uraninite':'uranium','ilmenite':'titanium','rutile':'titanium','wolframite':'tungsten','scheelite':'tungsten',
       'bauxite':'aluminium','galena':'lead','beryl':'beryllium','bertrandite':'beryllium'}
MB={'small':5}
POWDER_MB=5  # an NTM powder from Ore Washing melts into 5 mB, like TFC Ore Washing's own powders
H='data/epochcore'
for metal,(temp,shc,ingot,powder) in METALS.items():
    fl=f'epochcore:molten_{metal}'
    w(f'{H}/tfc/fluid_heat/molten_{metal}.json',{'fluid':fl,'melt_temperature':float(temp),'specific_heat_capacity':shc})
    w(f'{H}/recipe/geology/casting/{metal}_ingot.json',{'type':'tfc:casting','break_chance':0.1,'fluid':{'amount':100,'fluid':fl},
        'mold':{'item':'tfc:ceramic/ingot_mold'},'result':{'count':1,'id':ingot}})
    w(f'{H}/tfc/item_heat/geology/{metal}_powder.json',{'ingredient':{'item':powder},'heat_capacity':1.9047621})
    w(f'{H}/recipe/geology/heating/{metal}_powder.json',{'type':'tfc:heating','ingredient':{'item':powder},
        'result_fluid':{'amount':POWDER_MB,'id':fl},'temperature':float(temp)})
    lang[f'fluid.epochcore.molten_{metal}']='Molten '+metal.capitalize()
for mid,metal in MELTS.items():
    temp=METALS[metal][0]; fl=f'epochcore:molten_{metal}'
    # Only small ores melt directly: poor, normal and rich pieces have to go through washing first.
    w(f'{H}/tfc/item_heat/geology/{mid}.json',{'ingredient':[{'item':f'epochcore:ore/small_{mid}'}],'heat_capacity':1.9047621})
    for g in ['small']:
        w(f'{H}/recipe/geology/heating/{g}_{mid}.json',{'type':'tfc:heating','ingredient':{'item':f'epochcore:ore/{g}_{mid}'},
            'result_fluid':{'amount':MB[g],'id':fl},'temperature':float(temp)})
# ---- Pellets and briquets (TFC Ore Washing's way to pack powders): 4 powders -> 1 pellet (20 mB), 4 pellets -> 1 briquet (80 mB).
# Ore Washing's own for galena/bauxite/uraninite only work with TFC IE Addon; the epoch_geology pack points them at
# NTM's powders and Epoch's molten metals. Titanium, tungsten and beryllium get Epoch's own (EpochOres).
OW_PELLETS={'lead':'galena','aluminium':'bauxite','uranium':'uraninite'}
DUST_TAG={'lead':'lead','aluminium':'aluminum','uranium':'uranium','titanium':'titanium','tungsten':'tungsten','beryllium':'beryllium'}
PCOL={'titanium':(194,196,207),'tungsten':(85,85,94),'beryllium':(179,204,170)}
for metal,(temp,shc,ingot,powder) in METALS.items():
    fl=f'epochcore:molten_{metal}'; tag=f'c:ores/clean_dusts/{DUST_TAG[metal]}'
    w(f'data/c/tags/item/ores/clean_dusts/{DUST_TAG[metal]}.json',{'replace':False,'values':[powder]})
    if metal in OW_PELLETS:
        m=OW_PELLETS[metal]; pellet,briquet=f'tfcorewashing:pellet_{m}',f'tfcorewashing:briquet_{m}'
        P=f'packs/epoch_geology/data/tfcorewashing/recipe'
        w(f'{P}/tfc/heating/pellet/{m}.json',{'type':'tfc:heating','ingredient':{'item':pellet},'result_fluid':{'id':fl,'amount':4*POWDER_MB},'temperature':float(temp)})
        w(f'{P}/tfc/heating/briquet/{m}.json',{'type':'tfc:heating','ingredient':{'item':briquet},'result_fluid':{'id':fl,'amount':16*POWDER_MB},'temperature':float(temp)})
        w(f'{P}/crafting/uncompress_pellet/{m}.json',{'type':'minecraft:crafting_shapeless','ingredients':[{'item':pellet}],'result':{'count':4,'id':powder}})
    else:
        pellet,briquet=f'epochcore:pellet_{metal}',f'epochcore:briquet_{metal}'
        for kind in ('pellet','briquet'):
            tint(f'{OW}/{kind}_galena.png',f'assets/epochcore/textures/item/{kind}_{metal}.png',PCOL[metal])
            w(f'assets/epochcore/models/item/{kind}_{metal}.json',{'parent':'item/generated','textures':{'layer0':f'epochcore:item/{kind}_{metal}'}})
            lang[f'item.epochcore.{kind}_{metal}']=f'{kind.capitalize()} {metal.capitalize()}'
        R=f'{H}/recipe/geology/pellet'
        w(f'{R}/pellet_{metal}.json',{'type':'minecraft:crafting_shapeless','ingredients':[{'tag':tag}]*4,'result':{'count':1,'id':pellet}})
        w(f'{R}/briquet_{metal}.json',{'type':'minecraft:crafting_shapeless','ingredients':[{'item':pellet}]*4,'result':{'count':1,'id':briquet}})
        w(f'{R}/uncompress_briquet_{metal}.json',{'type':'minecraft:crafting_shapeless','ingredients':[{'item':briquet}],'result':{'count':4,'id':pellet}})
        w(f'{R}/uncompress_pellet_{metal}.json',{'type':'minecraft:crafting_shapeless','ingredients':[{'item':pellet}],'result':{'count':4,'id':powder}})
        w(f'{H}/tfc/item_heat/geology/pellet_briquet_{metal}.json',{'ingredient':[{'item':pellet},{'item':briquet}],'heat_capacity':2.857})
        w(f'{H}/recipe/geology/heating/pellet_{metal}.json',{'type':'tfc:heating','ingredient':{'item':pellet},'result_fluid':{'id':fl,'amount':4*POWDER_MB},'temperature':float(temp)})
        w(f'{H}/recipe/geology/heating/briquet_{metal}.json',{'type':'tfc:heating','ingredient':{'item':briquet},'result_fluid':{'id':fl,'amount':16*POWDER_MB},'temperature':float(temp)})

# castable in TFC's ingot mold (its tag includes #tfc:molten_metals)
w('data/tfc/tags/fluid/molten_metals.json',{'replace':False,'values':[f'epochcore:molten_{m}' for m in METALS]})

# ---- NTM radiation: uraninite gives 0.15 RAD/s per item (NTM's hazard data map, as a patch from Epoch)
URA=[f'epochcore:ore/{g}_uraninite' for g in GA]
URA+=[b for b in ores_tag if '_uraninite/' in b]
URA+=[f'tfcorewashing:{s}_uraninite' for s in ('rocky_chunks','chunks','dirty_dust','dirty_pile')]
w('data/epochcore/value_maps/patches/hbm/item/hazards.json',{'replace':False,'values':{i:{'entries':[{'type':'hbm:radiation','level':0.15}]} for i in URA}})

T='data'
w(f'{T}/tfc/tags/worldgen/placed_feature/in_biome/veins.json',{'replace':False,'values':vein_ids})
w(f'{T}/c/tags/block/ores.json',{'replace':False,'values':ores_tag})
w(f'{T}/tfc/tags/block/can_be_snow_piled.json',{'replace':False,'values':small_tags})
w(f'{T}/tfc/tags/item/ore_pieces.json',{'replace':False,'values':pieces})
w(f'{T}/tfc/tags/item/small_ore_pieces.json',{'replace':False,'values':small_items})
for t,v in piece_tags.items():
    ns,path=t.split(':'); w(f'{T}/{ns}/tags/item/{path}.json',{'replace':False,'values':v})
# NTM's own copies of these minerals: placed with count 0 so they never generate (the features and blocks stay)
NTM=['ore_uranium','ore_titanium','ore_aluminium','ore_fluorite','ore_tungsten','ore_lead','ore_beryllium','ore_rare','ore_asbestos']
off=[]
for n in NTM: off+=[(n,n),(n+'_deepslate',n)]
off+=[(n,n) for n in ['ore_gneiss_uranium','ore_gneiss_asbestos','ore_gneiss_rare','cluster_titanium','cluster_aluminium','cluster_depth_titanium','cluster_depth_tungsten']]
for placed,conf in off:
    w(f'packs/epoch_geology/data/hbm/worldgen/placed_feature/{placed}.json',{'feature':f'hbm:{conf}','placement':[{'type':'minecraft:count','count':0}]})
w('packs/epoch_geology/pack.mcmeta',{'pack':{'pack_format':48,'description':'Epoch: TFC geology (NTM ore generation off, Ore Washing outputs to NTM)'}})
ZIP.close()

def merge(path,update):
    p=os.path.join(RES,path); d=json.load(open(p,encoding='utf-8')) if os.path.exists(p) else {}
    update(d)
    with open(p,'w',encoding='utf-8',newline='\n') as f: f.write(json.dumps(d,indent=2,ensure_ascii=False)+'\n')
merge('assets/epochcore/lang/en_us.json',lambda d:d.update(lang))
def pick(d):
    v=d.setdefault('values',[]); v+= [x for x in ores_tag if x not in v]
merge('data/minecraft/tags/block/mineable/pickaxe.json',pick)
print(len(files),'files in geology_resources.zip')

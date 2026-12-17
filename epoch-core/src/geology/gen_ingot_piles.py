"""
Ingot pile textures for every ingot in Epoch that TFC has none for.

TFC lets any item in a c:ingots/<metal> tag be stacked into an ingot pile, and draws it with
tfc:block/metal/smooth/<metal> (and tfc:block/metal/block/<metal>). Only TFC's own metals have those textures, so
every other ingot (NTM, Create, Superb Warfare, vanilla iron...) showed the purple-black missing texture.
This made one for each: TFC's silver texture recoloured to the ingot's own average colour.
Run from the Epoch1 folder after building the mods:  python epoch-core/src/geology/gen_ingot_piles.py
It reads every jar in build/mods and addons and writes src/geology/ingot_piles.zip. Needs Pillow.
"""
import zipfile,json,glob,re,sys,os
HERE=os.path.dirname(os.path.abspath(__file__))
REPO=os.path.dirname(os.path.dirname(os.path.dirname(HERE)))
jars=glob.glob(os.path.join(REPO,'build/mods/*.jar'))+glob.glob(os.path.join(REPO,'addons/*.jar'))
tags={}  # (kind,name)->set of entries
textures={}
models={}
for j in jars:
    z=zipfile.ZipFile(j)
    for n in z.namelist():
        m=re.match(r'data/c/tags/items?/(ingots|double_ingots)/([a-z0-9_]+)\.json$',n)
        if m:
            try: d=json.loads(z.read(n))
            except Exception as e: print('bad',j,n,e); continue
            if d.get('neoforge:conditions'): pass
            for v in d.get('values',[]):
                if isinstance(v,dict): v=v['id']
                tags.setdefault((m.group(1),m.group(2)),set()).add((os.path.basename(j),v))

# ---- resolve each tag to items and find the item's texture
zips={os.path.basename(j):zipfile.ZipFile(j) for j in jars}
allnames={}
for z in zips.values():
    for n in z.namelist(): allnames.setdefault(n,z)
def items_of(name,seen=()):
    out=[]
    for jar,v in sorted(tags.get(('ingots',name),[]), key=lambda x:x[1]):
        if v.startswith('#c:ingots/'):
            n=v[len('#c:ingots/'):]
            if n not in seen: out+=items_of(n,seen+(name,))
        elif not v.startswith('#'): out.append(v)
    return out
def tex_of(item):
    ns,p=item.split(':')
    m=f'assets/{ns}/models/item/{p}.json'
    cands=[]
    if m in allnames:
        try:
            d=json.loads(allnames[m].read(m)); t=d.get('textures',{}).get('layer0')
            if t:
                tns,tp=(t.split(':')+[None])[:2] if ':' in t else ('minecraft',t)
                cands.append(f'assets/{tns}/textures/{tp}.png')
        except Exception: pass
    base=p.split('/')[-1]
    cands+= [f'assets/{ns}/textures/item/{base}.png',f'assets/{ns}/textures/items/{base}.png']
    cands+= [n for n in allnames if n.startswith(f'assets/{ns}/textures/') and n.endswith('/'+base+'.png')]
    for c in cands:
        if c in allnames: return c
    return None
TFC_HAVE={os.path.basename(n)[:-4] for n in allnames if n.startswith('assets/tfc/textures/block/metal/smooth/')}
result={}
for (kind,name) in sorted(tags):
    if kind!='ingots' or name in TFC_HAVE: continue
    its=items_of(name); tex=None; src=None
    for it in its:
        tex=tex_of(it)
        if tex: src=it; break
    result[name]=(src,tex)
missing=[k for k,v in result.items() if not v[1]]
print(len(result),'metals need textures; no texture found for:',missing)
src={k:list(v) for k,v in result.items()}

import io
from PIL import Image
FALLBACK={'borax':(230,230,225),'brick':(150,75,55),'iron':(216,216,216),'neodymium':(160,150,170),'redstone':(180,25,20),
 'slag':(75,65,58),'sodium':(220,220,205),'strontium':(210,200,170),'netherite':(75,65,68)}  # textures not in the jars
src.setdefault('netherite',[None,None])
TFCJAR=zips['TerraFirmaCraft.jar']
bases={k:Image.open(io.BytesIO(TFCJAR.read(f'assets/tfc/textures/block/metal/{k}/silver.png'))).convert('RGBA') for k in ('smooth','block')}
def avg(png):
    im=Image.open(io.BytesIO(png)).convert('RGBA')
    px=[p for p in im.getdata() if p[3]>200]
    px.sort(key=lambda p:p[0]+p[1]+p[2]); px=px[len(px)//4:]   # skip the dark outline
    return tuple(sum(p[i] for p in px)//len(px) for i in range(3))
out=zipfile.ZipFile(os.path.join(HERE,'ingot_piles.zip'),'w',zipfile.ZIP_DEFLATED)
for name,(item,tex) in sorted(src.items()):
    col=avg(allnames[tex].read(tex)) if tex else FALLBACK.get(name)
    if col is None: print('no colour for',name); continue
    for kind,b in bases.items():
        im=b.copy(); px=im.load()
        lums=[0.299*p[0]+0.587*p[1]+0.114*p[2] for p in b.getdata() if p[3]]; mean=sum(lums)/len(lums)
        for y in range(im.height):
            for x in range(im.width):
                r,g,bb,a=px[x,y]; l=(0.299*r+0.587*g+0.114*bb)/mean
                px[x,y]=tuple(max(0,min(255,int(c*l))) for c in col)+(a,)
        buf=io.BytesIO(); im.save(buf,'PNG'); out.writestr(f'assets/tfc/textures/block/metal/{kind}/{name}.png',buf.getvalue())
out.close()

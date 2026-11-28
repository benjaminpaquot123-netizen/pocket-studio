import json, subprocess, re
REPO="/home/user/pocket-studio"
g=lambda r,p: json.loads(subprocess.check_output(["git","-C",REPO,"show",f"origin/{r}:{p}"]))
NOTE=re.compile(r"\b([A-G]#?)(-?\d)\b")
def key(p):
    m=NOTE.findall(p or ""); return (m[-1][0]+m[-1][1]) if m else None
def midi(m):
    if m is None: return None
    return ["C","C#","D","D#","E","F","F#","G","G#","A","A#","B"][m%12]+str(m//12-1)
STAB="Stability AI Community License, Powered by Stability AI"
out=[]
# 1) cible-b
cb={s["name"]:s for s in g("eq/son-cible-b","docs/sons/cible/basses/index.json")["sounds"]}
TYP={"phrase":"phrase-de-basse","reese":"reese","sub":"sub"}
for i,c in [("dnb-phrase-01","bof (seul de sa case : aucun « garder » en phrase DnB)"),("dnb-reese-02","garder"),("dnb-reese-03","garder"),("dnb-sub-01","garder"),("edm-reese-01","garder"),("edm-reese-02","garder"),("techno-phrase-01","garder"),("techno-sub-01","garder"),("techno-sub-02","garder")]:
    s=cb[i]; st=s["style"]
    out.append(dict(id=i,src="cible-b",path=f"docs/sons/cible/basses/{i}.mp3",famille="basses",type=TYP[s["family"]] if s["family"] in TYP else s["family"],style=st,tempo=s.get("bpm"),tonalite=midi(s.get("root_midi")),licence="CC0 (son fait par le projet)",choix=c))
# 2) ia-essai subs
ie=g("eq/son-ia-essai","sons/ia-essai/index.json")["families"]
kept={k["file"][:-4]:k for f in ie.values() for k in f["kept"]}
for n in ["dnb-sub-raw-01","dnb-sub-raw-02","dnb-sub-raw-03","dnb-sub-raw-06"]+[f"techno-sub-lp-0{i}" for i in range(1,7)]+["techno-sub-raw-01"]:
    k=kept[n]; st=n.split("-")[0]
    out.append(dict(id="ia-"+n,src="ia-essai",path=f"sons/ia-essai/{n}.mp3",famille="basses",type="sub",style=st,tempo=None,tonalite=key(k["prompt"]),licence=STAB,choix="garder"))
# 3) ia-bass
ib=g("eq/son-ia-bass","sons/ia-bass/index.json")["sounds"]
idx={s["file"][:-4]:s for s in ib}
gard={"dnb-growl":[1,2,3,4,6,8,9,10],"dnb-wobble":list(range(1,13))+[15,16],"dubstep-growl":[3],"dubstep-wobble":[1,2,3,7,8,14,15,16],"dubstep-yoi":[1,3,4]}
FX={"riser","impact","foley","subdrop"}
TN={"subdrop":"sub-drop","stab":"stab-gras","screech":"screech-riddim"}
sel=[]
for fam,nums in gard.items():
    for n in nums: sel.append((f"{fam}-{n:02d}","garder"))
rated={"dnb-growl","dnb-wobble","dubstep-growl","dubstep-wobble","dubstep-yoi"}
for st in ["dnb","dubstep"]:
    for fam in ["yoi","reese","neuro","screech","subdrop","impact","riser","stab","foley"]:
        k=f"{st}-{fam}"
        if k in rated: continue
        c=sorted([s for s in ib if s["style"]==st and s["family"]==fam],key=lambda s:s["rank"])[:3]
        for s in c: sel.append((s["file"][:-4],f"sans note : {s['rank']}e meilleur de sa case selon docs/sons/ia-bass.md (distance {s['score_mp3']})"))
for n,c in sel:
    s=idx[n]; fam=s["family"]; st=s["style"]
    tempo={"dnb":174,"dubstep":140}[st] if "mesure" in s["cut"] else None
    out.append(dict(id="ia-"+n,src="ia-bass",path=f"sons/ia-bass/{n}.mp3",famille="effets" if fam in FX else "basses",type=TN.get(fam,fam),style=st,tempo=tempo,tonalite=key(s["prompt"]),licence=STAB,choix=c))
# 4) libres CC0
L=[("phrase-fs795746","phrase-de-basse","tous",140,"B","spaghettiSFX","https://freesound.org/people/spaghettiSFX/sounds/795746/","libre CC0 classé devant les nôtres (boom-bap, edm, pop, reggaeton-afro)"),
("sub-dnb-fs510041","sub","dnb",None,"C","blakengouda","https://freesound.org/people/blakengouda/sounds/510041/","libre CC0 classé devant le nôtre (sub DnB)"),
("sub-techno-fs83550","sub","techno",None,None,"zgump","https://freesound.org/people/zgump/sounds/83550/","libre CC0 classé devant le nôtre (sub techno)"),
("reese-fs528751","reese","tous",None,None,"El_Bardo","https://freesound.org/people/El_Bardo/sounds/528751/","libre CC0 à égalité avec les nôtres (reese DnB et drill)"),
("growl-fs801942","growl","tous",None,None,"Sauris","https://freesound.org/people/Sauris/sounds/801942/",None),
("wobble-fs384920","wobble","tous",None,None,"Streetpoptunez","https://freesound.org/people/Streetpoptunez/sounds/384920/",None),
("distordue-fs442122","basse-distordue","tous",None,None,"IgalBlech","https://freesound.org/people/IgalBlech/sounds/442122/",None),
("acid-fs361275","acid","tous",120,"D minor","SampleBasement","https://freesound.org/people/SampleBasement/sounds/361275/",None),
("moog-fs506109","minimoog","tous",None,None,"tripjazz","https://freesound.org/people/tripjazz/sounds/506109/",None),
("contrebasse-loop-fs620628","contrebasse-boucle","tous",85,None,"Bogotta","https://freesound.org/people/Bogotta/sounds/620628/",None),
("contrebasse-pizz-smolken","contrebasse-pizz","tous",None,"C1","D. Smolken","https://danigb.github.io/samples/dsmolken/double-bass/dsmolkenrubnerbasspizz.websfz.json",None),
("basse-electrique-smolken","basse-electrique","tous",None,"E2","D. Smolken","https://danigb.github.io/samples/dsmolken/glowlybass/growlybassangry.websfz.json",None),
("donk-sourceguy","donk","tous",None,None,"Source Guy","https://archive.org/details/source-guy-bass-collection",None),
("lofi-8bits-fs699753","lo-fi-8-bits","tous",None,"G","8bitmyketison","https://freesound.org/people/8bitmyketison/sounds/699753/",None),
("pluck-fs424452","pluck","tous",160,"F","__stone__","https://freesound.org/people/__stone__/sounds/424452/",None),
("saw-fs73004","saw","tous",None,None,"zgump","https://freesound.org/people/zgump/sounds/73004/",None),
("slap-synthe-fs721330","slap-synthe","tous",None,None,"tubbers","https://freesound.org/people/tubbers/sounds/721330/",None),
("neuro-fs876014","neuro","tous",160,None,"CAT-FOX_ALEX","https://freesound.org/people/CAT-FOX_ALEX/sounds/876014/",None),
("reese-distordue-fs367310","reese-distordue","tous",None,None,"PRIM_ORDial","https://freesound.org/people/PRIM_ORDial/sounds/367310/",None)]
for f,t,st,bpm,k,a,lien,c in L:
    out.append(dict(id="libre-"+f,src="libres",path=f"docs/sons/libres-basses/{f}.mp3",famille="basses",type=t,style=st,tempo=bpm,tonalite=k,licence="CC0",auteur=a,lien=lien,choix=c or "sans note : type absent de l'appli, comblé par du libre CC0 (docs/sons/libres-basses.md)"))
ids=[o["id"] for o in out]; assert len(ids)==len(set(ids))
print(len(out))
json.dump(out,open("sel.json","w"),ensure_ascii=False,indent=1)

# Relecture neuve : lot P-39

relu : 421d6fb2f938ab38e8aa1096fe3a6486581bfb5c'
found=None
def walk(o):
  global found
  if isinstance(o,str):
      if K in o and 'Verdict :' in o: found=o
  elif isinstance(o,dict): [walk(v) for v in o.values()]
  elif isinstance(o,list): [walk(v) for v in o]
for l in open(T):
  if '421d6fb2f938' in l and 'Verdict' in l: walk(json.loads(l))
b=found[found.index(K):]; b=b[:b.index('

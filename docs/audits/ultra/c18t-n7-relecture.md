# Relecture neuve du lot C18T-N7, à' in s: full=s
      elif '(a) Texte définitif' in s: last=s
def body(s,a,b):
  s=s[s.index(a):]; s=s[:s.index(b)+len(b)]
  return '\n'.join(x[2:] if x.startswith('  ') else x for x in s.split('\n'))
v='Verdict : 0 bloquant, 0 grave

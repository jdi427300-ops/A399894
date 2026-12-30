"""Render the 29-point solution in board coordinates and write the Lean witness."""
from pathlib import Path
from textwrap import dedent
import json
D=Path(__file__).resolve().parent
for stem,k in [('points29',11), ('points29-10',10)]:
    s=[tuple(p) for p in json.loads((D/(stem+'.json')).read_text())]
    pre=(D.parent/'Grids.lean').read_text(encoding='utf8').split('def grid11')[0]
    pre=pre.replace('on the three square grids','on the 13-grid')
    code=pre+'def near13 : List P := '+str(s)+'\n'+dedent(r"""
    def paired (s : List P) : List P :=
      s.filter (fun p => decide (p.1 + 13*p.2 < 84) && s.contains (12-p.1, 12-p.2))

    theorem witness : near13.length = 29 /\ valid 13 near13 /\ (paired near13).length = 11 := by
      unfold valid
      native_decide
    #print axioms witness
    end Trapezoids
    """)
    if k==10:
        code=code.replace('Trapezoids','TrapezoidsTen')
    code=code.replace('length = 11','length = '+str(k))
    (D/('Near13.lean' if k==11 else 'Near13Ten.lean')).write_text(code,encoding='utf8')
    a=['<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 590 630" width="590" height="630">',
       '<title>A399894 | 29 points on the 13 by 13 grid</title>',
       '<rect width="590" height="630" fill="#ffffff"/>',
       '<g font-family="Segoe UI, sans-serif" fill="#163552">',
       '<text x="37" y="42" font-weight="600" font-size="23">A399894   /   29 points on a 13 by 13 grid</text>']
    for i in range(13):
        x,y=72+39*i,550-39*i
        a.append(f'<path d="M{x} 82v468 M72 {y}h468" stroke="#d2dfe4" fill="none"/>')
        a.append(f'<text x="{x}" y="575" text-anchor="middle">{i}</text><text x="46" y="{y+5}" text-anchor="end">{i}</text>')
    a.append('<path d="M300 316h12 M306 310v12" stroke="#738799" stroke-width="2"/>')
    for x,y in s:
        u,v=72+39*x,550-39*y
        if (12-x,12-y) in s:
            a.append(f'<circle cx="{u}" cy="{v}" r="10.5" fill="#006e72"><title>({x}, {y})</title></circle>')
        else:
            a.append(f'<path d="M{u} {v-13}l13 13 -13 13 -13 -13z" fill="#c5551e"><title>({x}, {y})</title></path>')
    a+=['<circle cx="80" cy="604" r="8" fill="#006e72"/><text x="98" y="610">11 antipodal pairs</text>',
        '<path d="M330 594l10 10 -10 10 -10 -10z" fill="#c5551e"/><text x="348" y="610">7 unpaired points</text></g></svg>']
    (D/(stem+'.svg')).write_text('\n'.join(a).replace('11 antipodal',str(k)+' antipodal').replace('7 unpaired',str(29-2*k)+' unpaired'),encoding='utf8')

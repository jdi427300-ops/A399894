"""Small exhaustive test. Run with compiled Small.java in this folder."""
from itertools import combinations
import subprocess,ast
from verify import parallel,iso
def pt(i): return i%5,i//5
def bad(q):
    a,b,c,d=map(pt,q)
    return (parallel(a,b,a,c) and parallel(a,b,a,d)) or iso(a,b,c,d) or iso(a,c,b,d) or iso(a,d,b,c)
def canonical(P):
    return min(tuple(sorted((abs(x-4*u),abs(y-4*v)) if not t else (abs(y-4*v),abs(x-4*u)) for x,y in map(pt,P))) for u in range(2) for v in range(2) for t in range(2))
edges=[[] for _ in range(25)]
for q in combinations(range(25),4):
    if bad(q):edges[q[-1]].append(sum(1<<x for x in q[:-1]))
def brute(P=(),mask=0,start=0):
    if len(P)==10:
        yield P
        return
    for v in range(start,16+len(P)):
        if not any(e&mask==e for e in edges[v]):
            yield from brute(P+(v,),mask|1<<v,v+1)
if __name__=='__main__':
    boards=list(brute())
    direct=set(map(canonical,boards))
    out=subprocess.check_output(['java','-cp','.','Small','5','10'],text=True)
    calc={canonical(ast.literal_eval(line.split('FOUND ')[1])) for line in out.splitlines() if 'FOUND ' in line}
    print(len(boards),'direct layouts,',len(direct),'symmetry classes,',len(calc),'classes in java')
    if calc!=direct:raise ValueError('mismatch')
    print('OK')

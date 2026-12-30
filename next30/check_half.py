"""Independent checks of geometry, exported layouts and small-board counts."""
from collections import defaultdict, Counter
from itertools import combinations
from math import comb, gcd
from pathlib import Path
import hashlib
import json
import re
import subprocess
import sys

ROOT = Path(__file__).resolve().parent
def line(a,b,c):
    d = gcd(a,b,c)
    if a < 0 or (a == 0 and b < 0):
        d = -d
    return (a//d,b//d,c//d)

def forbidden(n):
    by_line, by_mirror = defaultdict(set), defaultdict(list)
    for p,q in combinations(range(n*n),2):
        x,y = p%n,p//n
        u,v = q%n,q//n
        by_line[line(v-y,x-u,x*v-y*u)].update((p,q))
        by_mirror[line(2*(u-x),2*(v-y),u*u+v*v-x*x-y*y)].append((p,q))
    bad = {tuple(sorted(c,reverse=True)) for s in by_line.values() for c in combinations(s,4)}
    for pairs in by_mirror.values():
        for f,g in combinations(pairs,2):
            assert not set(f).intersection(g)
            bad.add(tuple(sorted(f+g,reverse=True)))
    return sorted(bad)

def images(n,points):
    out=set()
    for flip in range(2):
        for turn in range(4):
            t=[]
            for p in points:
                x,y=p%n,p//n
                if flip:
                    x=n-1-x
                for _ in range(turn):
                    x,y=y,n-1-x
                t.append(n*y+x)
            out.add(tuple(sorted(t)))
    return out

def pairs(n,s):
    return sum(p < n*n-1-p and n*n-1-p in s for p in s)

def valid(n,s,k):
    assert len(s)==len(set(s))==k and 0<=min(s)<=max(s)<n*n
    lines=Counter()
    mirrors=set()
    for p,q in combinations(s,2):
        x,y=p%n,p//n
        u,v=q%n,q//n
        lines[line(v-y,x-u,x*v-y*u)]+=1
        mirrors.add(line(2*(u-x),2*(v-y),u*u+v*v-x*x-y*y))
    assert max(lines.values())<=3 and len(mirrors)==comb(k,2)

def small(n,goal):
    # Direct enumeration of all subsets up to goal, without symmetry reduction.
    end=[[] for _ in range(n*n)]
    for a,b,c,d in forbidden(n):
        end[a].append((1<<b)|(1<<c)|(1<<d))
    incidence=Counter()
    def step(start,mask,k,j):
        if k>=goal-1:
            for r in range(1,j+1):
                incidence[r,k]+=comb(j,r)
        if k==goal:
            return
        for p in range(start,n*n):
            if not any(mask & z == z for z in end[p]):
                step(p+1,mask | (1<<p),k+1,j+((mask>>(n*n-1-p))&1))
    step(0,0,0,0)
    out=subprocess.check_output(['java','-cp','build','Grow',str(n),str(goal),
                                 *map(str,range(1,goal//2+1))],cwd=ROOT.parent,text=True)
    checks=0
    for row in out.splitlines():
        if row.startswith("n="):
            r=int(re.search(r'pairs=(\d+)',row)[1])
        elif row.startswith("size="):
            k,result=map(int,re.match(r'size=(\d+) incidences=(\d+)',row).groups())
            assert result==incidence[r,k], (r,k,result,incidence[r,k])
            checks+=1
    assert checks==2*(goal//2)
    print(f'n={n} direct vs Grow: {checks} incidence counts OK')

def main():
    if not __debug__:
        raise ValueError('Run without -O')
    for n,k in [(11,12),(12,13),(13,14)]:
        bad=forbidden(n)
        digest=hashlib.sha256(b''.join(map(bytes,bad))).hexdigest()
        assert f'forbidden={len(bad)} sha256={digest}' in (ROOT/f'check{n}.log').read_text()
        reps=json.loads((ROOT/f'cores{n}.json').read_text())
        allsets=set()
        for rep in reps:
            valid(n,rep,2*k)
            assert pairs(n,rep)==k
            orbit=images(n,rep)
            assert len(orbit)==4 and min(orbit)==tuple(rep) and not allsets.intersection(orbit)
            allsets.update(orbit)
        log=(ROOT/f'half{n}.log').read_text()
        assert f'pairs={k} even={len(allsets)} withCenter=0\n' in log
        assert f'pairs={k+1} even=0 withCenter=0\n' in log
        print(f'n={n} forbidden={len(bad)} digest OK, {len(reps)} classes, {len(allsets)} layouts OK')
    def points(f):
        return [13*y+x for x,y in json.loads(f.read_text())]
    old=points(ROOT.parent/'grid13/points.json')
    new=points(ROOT/'points29.json')
    for s in (old,new):
        valid(13,s,29)
    assert (pairs(13,old),pairs(13,new))==(3,11)
    assert len(images(13,new))==8 and not images(13,new).intersection(images(13,old))
    assert 'size=29 incidences=8 example='+str(new) in (ROOT/'grow13.log').read_text()
    assert all(any(p in z and set(z)<=(set(new)|{p}) for z in bad) for p in set(range(169))-set(new))
    print('n=13 new witness: 29 points, 406 bisectors, 11 pairs, 8 images, no direct extension')
    other=points(ROOT/'points29-10.json')
    valid(13,other,29)
    assert pairs(13,other)==10 and len(images(13,other))==8
    assert all(any(p in z and set(z)<=(set(other)|{p}) for z in bad) for p in set(range(169))-set(other))
    print('n=13 second witness: 29 points, 406 bisectors, 10 pairs, 8 images, no direct extension')
    for n,census,logs in [(12,'half12.log',['grow12.log']),(13,'census13.log',['grow13.log','grow13-10.log'])]:
        full=dict(re.findall(r'pairs=(\d+) even=(\d+)',(ROOT/census).read_text()))
        inc={}
        for f in logs:
            for row in (ROOT/f).read_text().splitlines():
                if row.startswith('n='):
                    k,num=re.search(r'pairs=(\d+) cores=(\d+)',row).groups()
                    assert num==full[k]
                elif row.startswith('size='):
                    size,val=map(int,re.search(r'size=(\d+) incidences=(\d+)',row).groups())
                    inc[int(k),size]=val
        assert all(inc[k,2*n+4]==0 for k in range(10,n+2))
        exact={}
        for k in range(n+1,9,-1):
            exact[k]=inc[k,2*n+3]-sum(comb(j,k)*v for j,v in exact.items())
        assert all(v==(8 if n==13 and k in (10,11) else 0) for k,v in exact.items())
        print(f'n={n} unweighted core counts OK, size={2*n+3} exact pair counts {exact}')
    assert 'size=29 incidences=96 example='+str(other) in (ROOT/'grow13-10.log').read_text()
    for log in ['around29.log','around29-10.log']:
        rows=(ROOT/log).read_text().splitlines()
        assert len(rows)==9
        for h,row in enumerate(rows):
            assert row.startswith(f'h={h} deletion_sets={comb(29,h)} ') and row.endswith(' extensions=0')
    print('both local exclusion logs match C(29,h) for h=0..8')
    if '--small' in sys.argv:
        small(4,8)
        small(5,10)

if __name__=='__main__':
    main()

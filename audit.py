"""Verify witnesses and consistency of archived runs. Use reproduce.py to rerun."""
from verify import ROOT, SIZES, check
import json
from hashlib import sha256
import re


def read(name):
    return (ROOT/name).read_text(encoding='utf-8-sig')


def require(ok,msg):
    if not ok:
        raise ValueError(msg)


def one(pattern,text):
    matches=re.findall(pattern,text)
    require(len(matches)==1,(pattern, matches))
    return matches[0]


def audit():
    for row in read('original11/SHA256SUMS.txt').splitlines():
        expected,name=row.split()
        require(sha256((ROOT/'original11'/name).read_bytes()).hexdigest()==expected.lower(),name)
    data=json.loads(one(r'const data=(.*);',read('board.html')))
    for n in SIZES:
        pts=check(n)
        require(list(map(tuple,data[str(n)]))==pts,'board data')
        seq=one(fr'def grid{n} : List P := (.*)',read('Grids.lean'))
        require(seq=='['+','.join(f'({x},{y})' for x,y in pts)+']','Lean data')
        require(f"lower{n}' depends on axioms: [Lean.ofReduceBool]" in read('verification/lean.log'),'Lean log')
        folder=f'grid{n}/'
        main=read(folder+'upper.log')
        dual=read(folder+'dual.log')
        expected=read(folder+'census.log').strip().splitlines()
        matrix=re.findall(r's=\d by singles on other side: .*',main)
        require(matrix==expected and len(matrix)==14-n,('census',n))
        N=sum(sum(json.loads(line.split(': ')[1])) for line in matrix)
        k=3*n-8
        for log in (main,dual):
            require(f'n={n} K={k}' in log and int(one(r'profiles=(\d+)',log))==N,'profile count')
        a=int(one(r'tested=(\d+) passed=0\s*\Z',main))
        b=int(one(r'examined=(\d+) accepted=0\s*\Z',dual))
        require(min(a,b)>0 and f'| {n} | {k} | {N:,} | {a:,} | {b:,} | 0 |' in read('proof.md'),'proof table')
        print(f'{n}: profiles {N:,}, visits {a:,} and {b:,}, no survivors')
    print('Archive consistency OK. Upper searches were not rerun.')


if __name__=='__main__':
    audit()


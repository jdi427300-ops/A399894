from itertools import combinations
from math import gcd
S = sorted((p%11,p//11) for p in [120,77,7,54,83,60,20,96,35,9,103,98,51,64,28,33,34,102,26,113,69,45,112,17])
assert len(set(S))==24 and all(0<=min(p)<=max(p)<11 for p in S)
def parallel(a,b,c,d):
    return (a[0]-b[0])*(c[1]-d[1]) == (a[1]-b[1])*(c[0]-d[0])
def sq(p):
    return sum(t*t for t in p)
def iso(a,b,c,d):
    return parallel(a,b,c,d) and (a[0]-b[0])*(a[0]+b[0]-c[0]-d[0])+(a[1]-b[1])*(a[1]+b[1]-c[1]-d[1])==0
def check():
    count=0
    for a,b,c,d in combinations(S,4):
        count+=1
        if parallel(a,b,a,c) and parallel(a,b,a,d): raise ValueError('line')
        if iso(a,b,c,d) or iso(a,c,b,d) or iso(a,d,b,c): raise ValueError('trapezoid')
    B=set()
    for a,b in combinations(S,2):
        v=(2*(b[0]-a[0]),2*(b[1]-a[1]),sq(a)-sq(b))
        B.add(tuple(t//gcd(*v) for t in v))
    if len(B)!=276: raise ValueError('duplicate bisector')
    print(S)
    for y in range(11):print(''.join('#' if (x,y) in S else '.' for x in range(11)))
    print(count,'quadruples OK,',len(B),'distinct bisectors')
if __name__=='__main__': check()

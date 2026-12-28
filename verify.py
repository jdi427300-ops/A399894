"""Validate the coordinate files directly. No solver or network required."""
from itertools import combinations
from math import gcd, comb
from pathlib import Path
import csv
import json
import sys

ROOT = Path(__file__).resolve().parent
SIZES = {11: 24, 12: 27, 13: 29}


def cross(a, b, c, d):
    return (b[0]-a[0])*(d[1]-c[1]) - (b[1]-a[1])*(d[0]-c[0])


def bases(a, b, c, d):
    return cross(a,b,c,d) == 0 and sum(
        (a[i]-b[i])*(a[i]+b[i]-c[i]-d[i]) for i in (0,1)) == 0


def check(n, write=False):
    folder = ROOT / f'grid{n}'
    pts = [tuple(p) for p in json.loads((folder / 'points.json').read_text('utf-8-sig'))]
    if (len(pts) != SIZES[n] or len(set(pts)) != len(pts)
        or any(len(p)!=2 or any(type(i) is not int or not 0<=i<n for i in p) for p in pts)):
        raise ValueError('invalid point list')
    for a,b,c,d in combinations(pts,4):
        if cross(a,b,a,c) == cross(a,b,a,d) == 0:
            raise ValueError(('collinear',a,b,c,d))
        if bases(a,b,c,d) or bases(a,c,b,d) or bases(a,d,b,c):
            raise ValueError(('trapezoid',a,b,c,d))
    # Canonical primitive equation A*x+B*y=C of the perpendicular bisector.
    seen = set()
    rows = [['ax','ay','bx','by','A','B','C']]
    for a,b in combinations(sorted(pts),2):
        v = (2*(b[0]-a[0]),2*(b[1]-a[1]),sum(y*y-x*x for x,y in zip(a,b)))
        key = tuple(k//gcd(*v) for k in v)
        if key in seen:
            raise ValueError(('bisector',key))
        seen.add(key)
        rows.append([*a,*b,*key])
    if write:
        with (folder / 'witnesses.csv').open('w',newline='',encoding='ascii') as f:
            csv.writer(f).writerows(rows)
    with (folder / 'witnesses.csv').open(newline='',encoding='ascii') as f:
        if list(csv.reader(f)) != [list(map(str,row)) for row in rows]:
            raise ValueError('witness CSV mismatch')
    print(f'{n}x{n}: {len(pts)} points, {comb(len(pts),4)} quadruples, {len(seen)} distinct bisectors OK')
    return pts


if __name__ == '__main__':
    for size in SIZES:
        check(size,'--write' in sys.argv)


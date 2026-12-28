"""Recompute all upper bounds or one board. Keeps the shipped logs untouched."""
import argparse
import re
import subprocess
from pathlib import Path

root = Path(__file__).resolve().parent
build = root / "build"
parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument("n", nargs="?", type=int, choices=[11,12,13])
parser.add_argument("--threads", type=int, default=5)
parser.add_argument("--test", action="store_true", help="Only run small regression tests.")
args = parser.parse_args()
build.mkdir(exist_ok=True)
src = ["search/Join.java","search/Join13.java","verification/Dual.java",
       "original11/Census.java","verification/Count12.java","verification/Count13.java"]
subprocess.run(["javac","-encoding","UTF-8","-d",str(build),*src],cwd=root,check=True)


def rerun(name,n,k,reference,fields):
    cmd = ["java","-Xmx6g",f"-XX:ActiveProcessorCount={args.threads}",
           "-cp",str(build),name]
    if name in ("Join","Join13","Dual"):
        cmd.append(str(n))
    cmd.append(str(k))
    print(" ".join(cmd),flush=True)
    result = subprocess.run(cmd,cwd=root,capture_output=True,text=True)
    print(result.stdout,flush=True)
    if result.returncode:
        raise RuntimeError(result.stderr)
    expected = (root / reference).read_text('utf-8-sig')
    for regex in fields:
        actual = re.findall(regex,result.stdout)
        if not actual or actual != re.findall(regex,expected):
            raise ValueError((reference,regex,actual))


if args.test:
    for n,k in [(9,20),(11,26)]:
        for alg in ('Join13','Dual'):
            rerun(alg,n,k,f'verification/test{9 if n==9 else 26}-{alg}.log',
                  [r'profiles=\d+',r'(?:tested|examined)=\d+ (?:passed|accepted)=\d+'])
else:
    for n in [args.n] if args.n else [13,12,11]:
        k=3*n-8
        directory=f'grid{n}/'
        rerun("Census" if n==11 else f'Count{n}',n,k,directory+'census.log',[r's=\d by singles.*'])
        rerun('Join13' if n==13 else 'Join',n,k,directory+'upper.log',
              [r's=\d by singles.*',r'profiles=\d+',r'types=\d+ matched=\d+ tested=\d+ passed=0'])
        rerun('Dual',n,k,directory+'dual.log',[r'profiles=\d+',r'examined=\d+ accepted=0'])
print('All selected recomputations matched.')


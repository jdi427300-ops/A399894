from pathlib import Path
from zipfile import ZipFile,ZIP_DEFLATED
from hashlib import sha256
from tempfile import TemporaryDirectory
import subprocess,sys
root=Path(__file__).resolve().parent
dirs=['original11','grid11','grid12','grid13','verification','search','next30']
files=[root/p for p in ['README.md','README.zh-CN.md','boards.svg','proof.md','board.html','verify.py','audit.py','Grids.lean','pack.py','reproduce.py']]
files.extend(sorted(f for d in dirs for f in (root/d).iterdir() if f.is_file() and f.suffix not in ['.class','.zip']))
out=root/'A399894-11-13-proof.zip'
with ZipFile(out,'w',ZIP_DEFLATED) as z:
    digest=[]
    for f in files:
        p=f.relative_to(root).as_posix()
        digest.append(sha256(f.read_bytes()).hexdigest()+'  '+p)
        z.write(f,p)
    z.writestr('SHA256SUMS.txt','\n'.join(digest)+'\n')
(root/'build').mkdir(exist_ok=True)
with TemporaryDirectory(dir=root/'build') as temp:
    with ZipFile(out) as z:
        assert z.testzip() is None
        z.extractall(temp)
    for line in (Path(temp)/'SHA256SUMS.txt').read_text().splitlines():
        h,p=line.split('  ')
        if h!=sha256((Path(temp)/p).read_bytes()).hexdigest():raise ValueError(p)
    for cmd in [[sys.executable,'-B','audit.py'],[sys.argv[1] if len(sys.argv)>1 else 'node','verification/board-test.cjs'],[sys.executable,'-B','reproduce.py','--test']]:
        result=subprocess.run(cmd,cwd=temp,check=True,capture_output=True,text=True)
        print(result.stdout.splitlines()[-1])
print(out,len(files),sha256(out.read_bytes()).hexdigest())

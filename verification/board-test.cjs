const fs=require('node:fs'),vm=require('node:vm'),assert=require('node:assert/strict');
const read=f=>fs.readFileSync(f,'utf8').replace(/^\uFEFF/,'');
const src=read("board.html").split("<script>")[1].split("</script>")[0];
const nodes={};
const context={assert,read,console,document:{getElementById:id=>nodes[id]??={}}};
vm.runInNewContext(src+`
for(const m of [11,12,13]){
 select(m);
 assert.equal(JSON.stringify(P),JSON.stringify(JSON.parse(read('grid'+m+'/points.json'))));
 let open=0,incidents=0;
 for(let i=0;i<n;i++)for(let j=0;j<n;j++){
    let q=[i,j];if(P.some(p=>eq(p,q)))continue;
    pick(q);assert.ok(bad.length>0);
    open++;incidents+=bad.length;
    if(bad.length>1){$('next').onclick();assert.equal(pos,1);$('prev').onclick();assert.equal(pos,0)}
    assert.ok(!$('grid').innerHTML.includes('NaN'));
 }
 $('reset').onclick();pick(P[0]);pick(P[1]);assert.equal(pair.length,2);
 assert.ok($('detail').textContent.includes('='));
 console.log(n,'grid, tested',open,'vacancies,',incidents,'forbidden quadruples');
}`,context);

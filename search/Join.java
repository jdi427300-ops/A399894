import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.stream.*;
import java.nio.file.*;

// Bounds with slack <= 2; an empty line costs 3, so none can occur.
public class Join {
 static int n,K,L,slack,area;
 static final int PARTS=512;
 static long start=System.nanoTime();
 static synchronized void log(String s){System.out.printf(Locale.ROOT,"%.2f %s%n",(System.nanoTime()-start)*1e-9,s);}
 static int[] code=new int[4096],bits=new int[512];
 static final int BLOCK=4096;
 static class Bin{
  ArrayList<long[]> blocks=new ArrayList<>();int count=0;
  synchronized void append(long[] buf,int len){
   for(int j=0;j<len;j+=2){
    int i=count++%BLOCK;
    if(i==0)blocks.add(new long[2*BLOCK]);
    long[] block=blocks.get(blocks.size()-1);
    block[i*2]=buf[j];block[i*2+1]=buf[j+1];
   }
  }
 }
 static Bin[] bins=new Bin[PARTS];
 static LongAdder[][] census=new LongAdder[3][3];
 // The partition key is invariant under swapping shores and under both vertex permutations.
 static int mix(int x){x=(x^(x>>>16))*0x7feb352d;return x^(x>>>15);}
 static class Gen{
  int[] cols=new int[12],d=new int[12],left=new int[12],right=new int[12];
  long[][] buffer=new long[PARTS][256];int[] fill=new int[PARTS];
  void flush(){for(int b=0;b<PARTS;b++)bins[b].append(buffer[b],fill[b]);}
  void emit(int one,int two,int three,int S){
   if(Integer.bitCount(one)!=n)return;
   int r=n-Integer.bitCount(two);
   if(r>slack)return;
   for(int i=0;i<n;i++)d[i]=1+((two>>i)&1)+((three>>i)&1);
   for(int i=0;i<n/2;i++){int cmp=d[i]-d[n-1-i];if(cmp>0)return;if(cmp<0)break;}
   census[S][r].increment();
   long lo=0,hi=0;
   for(int i=0;i<6;i++)lo|=(long)code[cols[i]]<<(9*i);
   for(int i=6;i<n;i++)hi|=(long)code[cols[i]]<<(9*(i-6));
   Arrays.fill(left,0);int h=0;
   // First round: neighbor-degree sums. Second round: mixed neighbor colors.
   for(int i=0;i<n;i++){
    int m=cols[i],t=Integer.bitCount(m),z=t*7;
    for(;m!=0;m&=m-1){int j=Integer.numberOfTrailingZeros(m);left[j]+=t;z+=d[j];}
    right[i]=mix(z);
   }
   for(int i=0;i<n;i++)left[i]=mix(left[i]+7*d[i]);
   Arrays.fill(d,0);
   for(int i=0;i<n;i++){
    int z=right[i]*31;
    for(int m=cols[i];m!=0;m&=m-1){int j=Integer.numberOfTrailingZeros(m);z+=left[j];d[j]+=right[i];}
    h+=mix(z);
   }
   for(int i=0;i<n;i++)h+=mix(d[i]+left[i]*31);
   int b=mix(h)&(PARTS-1);int j=fill[b];buffer[b][j]=lo;buffer[b][j+1]=hi;
   if((fill[b]=j+2)==256){bins[b].append(buffer[b],256);fill[b]=0;}
  }
  void single(int s,int S,int first,int a,int b,int c){
   if(s==0){emit(a,b,c,S);return;}
   for(int i=first;i<n;i++){
    int m=1<<i;if((m&c)!=0)continue;cols[n-s]=m;
    single(s-1,S,i,a|m,b|(m&a),c|(m&b));
   }
  }
  // a,b,c represent the coordinates used >=1, >=2, >=3 times.
  void dfs(int free,int t,int pairs,int gap,int S,int p,int a,int b,int c,List<Runnable> jobs){
   if(jobs!=null && p==3){
    int[] copy=cols.clone();
    jobs.add(()->{Gen g=workers.get();System.arraycopy(copy,0,g.cols,0,p);g.dfs(free,t,pairs,gap,S,p,a,b,c,null);});return;
   }
   if(Integer.bitCount(c)>K-2*n+slack)return;
   if(t+pairs==0){
    if(n-Integer.bitCount(a)<=S)single(S,S,0,a,b,c);return;
   }
   int v=Integer.numberOfTrailingZeros(free),min=Math.max(0,v-n+1);
   int done=(1<<min)-1;
   if(Integer.bitCount(done&~a)>S || Integer.bitCount(done&~b)>S+slack)return;
   int rest=free&(free-1);
   if(gap>0)dfs(rest,t,pairs,gap-1,S,p,a,b,c,jobs);
   for(int i=min;2*i<v;i++){
    int j=v-i,m=(1<<i)|(1<<j);if((m&c)!=0)continue;
    if(pairs>0){cols[p]=m;dfs(rest,t,pairs-1,gap,S,p+1,a|m,b|(m&a),c|(m&b),jobs);}
    if(t>0)for(int k=j+1;k<n;k++){
     int u=(1<<(i+k))|(1<<(j+k));if((u&rest)!=u || (c&(1<<k))!=0)continue;
     int q=m|(1<<k);cols[p]=q;
     dfs(rest^u,t-1,pairs,gap,S,p+1,a|q,b|(a&q),c|(b&q),jobs);
    }
   }
  }
 }
 static ConcurrentLinkedQueue<Gen> gens=new ConcurrentLinkedQueue<>();
 static ThreadLocal<Gen> workers=ThreadLocal.withInitial(()->{Gen g=new Gen();gens.add(g);return g;});
 static class Graph {
  int[] a=new int[L], c=new int[L], u=new int[L],v=new int[L];
  int[] perm=new int[L],cand=new int[L],order=new int[L];
  int[] sizes=new int[2]; long[][] labels={new long[4],new long[4]};
  Graph next;
  void add(int side,long key){
   if(sizes[side]==labels[side].length) labels[side]=Arrays.copyOf(labels[side],sizes[side]*2);
   labels[side][sizes[side]++]=key;
  }
  int color(){
   int[] f=u,g=v;
   for(int i=0;i<L;i++)f[i]=Integer.bitCount(a[i])+17;
   for(int r=0;r<10;r++){
    for(int i=0;i<L;i++){
     int x=f[i]*0x64c53f17;
     for(int j=a[i];j!=0;j&=j-1)x+=f[Integer.numberOfTrailingZeros(j)];
     g[i]=(x^(x>>>16))*0x9e3779b1;
    }
    int[] tmp=f;f=g;g=tmp;
   }
   int h=0; for(int i=0;i<L;i++){c[i]=f[i];h+=f[i];}
   return h;
  }
  Graph(){}
  Graph(Graph src,Graph link){
   next=link; a=src.a.clone();c=src.c.clone();int fixed=0;
   for(int k=0;k<L;k++){
    int best=-1000,id=-1;
    for(int i=0;i<L;i++)if((fixed>>i&1)==0){
     int cost=0;for(int j=0;j<L;j++)if(c[i]==c[j])cost++;
     int score=32*Integer.bitCount(a[i]&fixed)-cost;
     if(score>best){best=score;id=i;}
    }
    order[k]=id; fixed|=1<<id;
   }
  }
  boolean map(Graph src,int side,ArrayList<int[]> all){
   for(int i=0;i<L;i++){
    int off=((i<n?0:1)^side)*n;
    int mask=0; for(int j=off;j<off+n;j++)if(c[i]==src.c[j])mask|=1<<j;
    if(mask==0)return false;cand[i]=mask;
   }
   return match(src,0,0,0,all);
  }
  boolean match(Graph src,int k,int used,int fixed,ArrayList<int[]> all){
   if(k==L){if(all==null)return true;all.add(perm.clone());return false;}
   int i=order[k],m=cand[i]&~used;
   for(int f=a[i]&fixed;f!=0;f&=f-1)m&=src.a[perm[Integer.numberOfTrailingZeros(f)]];
   for(;m!=0;m&=m-1){
    int j=Integer.numberOfTrailingZeros(m);perm[i]=j;
    if(match(src,k+1,used|1<<j,fixed|1<<i,all))return true;
   }
   return false;
  }
 }

 static LongAdder types=new LongAdder(),matched=new LongAdder(),done=new LongAdder();
 static class Group{
  HashMap<Integer,Graph> groups=new HashMap<>();
  int[] col=new int[12]; Graph g=new Graph();
  void save(long lo,long hi){
   for(int i=0;i<6;i++)col[i]=bits[(int)(lo>>>(i*9))&511];
   for(int i=6;i<n;i++)col[i]=bits[(int)(hi>>>((i-6)*9))&511];
   Arrays.fill(g.a,0);
   for(int i=0;i<n;i++){int b=col[i];g.a[n+i]=b;
    for(;b!=0;b&=b-1)g.a[Integer.numberOfTrailingZeros(b)]|=1<<(n+i);
   }
   int h=g.color(); Graph root=groups.get(h),t=root;
   for(;t!=null;t=t.next){
    boolean ok=false;
    for(int side=0;side<2;side++)if(t.map(g,side,null)){
     long w=0;for(int i=n-1;i>=0;i--)w=(w<<4)|t.perm[side*n+i];
     t.add(side,w);ok=true;
    }
    if(ok)return;
   }
   t=new Graph(g,root);groups.put(h,t);types.increment();
   long w=0;for(int i=n-1;i>=0;i--)w=(w<<4)|i;t.add(0,w);
   if(t.map(g,1,null)){w=0;for(int i=n-1;i>=0;i--)w=(w<<4)|t.perm[n+i];t.add(1,w);}
  }

  void process(Bin bin){
   for(int i=0;i<bin.count;i++){
    long[] block=bin.blocks.get(i/BLOCK);int idx=2*(i%BLOCK);
    save(block[idx],block[idx+1]);
   }
   bin.blocks.clear();
   Check check=new Check();
   for(Graph root:groups.values())for(Graph q=root;q!=null;q=q.next)if(q.sizes[1]>0){
    matched.increment();check.run(q);
   }
   done.increment();
   if(done.sum()%64==0)log("parts="+done+" checks="+total+" legal="+sol);
  }
 }
 static int[] ids=new int[256*256],lines=new int[256*256];
 static int gcd(int a,int b){return b==0?Math.abs(a):gcd(b,a%b);}
 static void tables(){
  HashMap<String,Integer> t=new HashMap<>(),l=new HashMap<>();
  for(int i=0;i<n*n;i++)for(int j=0;j<i;j++){
   int x=i%n,y=i/n,a=x-j%n,b=y-j/n,h=gcd(a,b);a/=h;b/=h;
   String s=a+","+b+",";
   lines[i*256+j]=lines[j*256+i]=l.computeIfAbsent(s+(b*x-a*y),k->l.size()+1);
   ids[i*256+j]=ids[j*256+i]=t.computeIfAbsent(s+(a*(x+j%n)+b*(y+j/n)),k->t.size()+1);
  }
 }
 static LongAdder total=new LongAdder(),sol=new LongAdder();
 static class Check{
  int[] mark=new int[32768],lc=new int[32768],x=new int[32],y=new int[32],pt=new int[32];
  int iter;
  void run(Graph g){
   int A=g.sizes[0],B=g.sizes[1];if(B==0)return;
   ArrayList<int[]> autos=new ArrayList<>();g.map(g,0,autos);
   long[] rows=g.labels[0],cols=g.labels[1];
   if(autos.isEmpty())throw new AssertionError(); long visits=0;
   for(int[] map:autos){
    int j=0;
    for(int i=0;i<n;i++)for(int w=g.a[i];w!=0;w&=w-1){
     y[j]=4*i;x[j++]=4*(map[Integer.numberOfTrailingZeros(w)]-n);
    }
    for(int r=0;r<A;r++){
     long R=rows[r];for(int i=0;i<K;i++)pt[i]=n*((int)(R>>>y[i])&15);
     outer:for(int c=0;c<B;c++){
      visits++; long C=cols[c];if(++iter==0){Arrays.fill(mark,0);iter=1;}
      for(int i=0;i<K;i++){
       int p=pt[i]+((int)(C>>>x[i])&15);point[i]=p;
       for(int b=0;b<i;b++){
        int id=ids[p*256+point[b]];
        if(mark[id]==iter)continue outer;mark[id]=iter;
       }
      }
      Arrays.fill(lc,0);
      for(int i=0;i<K;i++)for(int b=0;b<i;b++)if(++lc[lines[point[i]*256+point[b]]]>3)continue outer;
      sol.increment();if(sol.sum()<5)log("FOUND "+Arrays.toString(Arrays.copyOf(point,K)));
     }
    }
   }
   if(visits!=(long)A*B*autos.size())throw new AssertionError();
   total.add(visits);
  }
  int[] point=new int[32];
 }

 public static void main(String[] args){
  n=Integer.parseInt(args[0]);K=Integer.parseInt(args[1]);L=n*2;slack=5*n-3-2*K;
  if(n<6||n>12||slack<0||slack>2)throw new IllegalArgumentException();
  log("n="+n+" K="+K+" slack="+slack);
  tables();
  for(int m=1,j=0;m<(1<<n);m++)if(Integer.bitCount(m)<=3){code[m]=j;bits[j++]=m;}
  for(int i=0;i<PARTS;i++)bins[i]=new Bin();
  ArrayList<Runnable> jobs=new ArrayList<>();
  for(int s=0;s<=slack;s++){
   for(int i=0;i<3;i++)census[s][i]=new LongAdder();
   new Gen().dfs((1<<(2*n-2))-2,K-2*n+s,3*n-K-2*s,slack-s,s,0,0,0,0,jobs);
  }
  Collections.shuffle(jobs,new Random(399894));
  jobs.parallelStream().forEach(Runnable::run);
  gens.forEach(Gen::flush);
  for(int s=0;s<=slack;s++)log("s="+s+" by singles on other side: "+Arrays.toString(census[s]));
  log("profiles="+Arrays.stream(bins).mapToLong(b->b.count).sum());
  Arrays.stream(bins).parallel().forEach(b->new Group().process(b));
  log("types="+types+" matched="+matched+" tested="+total+" passed="+sol);
 }
}

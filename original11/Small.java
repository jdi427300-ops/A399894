import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.stream.*;
class Small {
 static int slack,n=11,K,L=22; static long time=System.nanoTime();
 static void log(String s){System.out.printf("%.2f %s%n",(System.nanoTime()-time)*1e-9,s);}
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
 static HashMap<Integer,Graph> groups=new HashMap<>();static int types; static long profiles;
 static class Gen{
  int[] d=new int[n],col=new int[n];Graph g=new Graph();
  void save(){
   int cmp=0;
   for(int i=0;i<n/2;i++){cmp=d[i]-d[n-1-i];if(cmp!=0)break;} if(cmp>0)return;
   profiles++;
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
   t=new Graph(g,root);groups.put(h,t);types++;
   long w=0;for(int i=n-1;i>=0;i--)w=(w<<4)|i;t.add(0,w);
   if(t.map(g,1,null)){w=0;for(int i=n-1;i>=0;i--)w=(w<<4)|t.perm[n+i];t.add(1,w);}
  }
  void singles(int s,int start){
   if(s==0){int r=0;for(int i=0;i<n;i++){if(d[i]==0)return;if(d[i]==1)r++;} if(r<=slack)save(); return;}
   for(int i=start;i<n;i++)if(d[i]<3){d[i]++;col[n-s]=1<<i;singles(s-1,i);d[i]--;}
  }
  void rec(int free,int t,int b,int s,int p){
   if(t==0&&b==0){
    int need=0;for(int i=0;i<n;i++){if(d[i]==0)need++;if(d[i]<2)need++;}
    if(need<=s+slack)singles(s,0);return;
   }
   int v=Integer.numberOfTrailingZeros(free);
   if(Integer.bitCount(free)>t*3+b)rec(free^(1<<v),t,b,s,p);
   for(int i=Math.max(0,v-n+1);2*i<v;i++){
    int j=v-i;if(d[i]==3||d[j]==3)continue;
    d[i]++;d[j]++;int x=(1<<i)|(1<<j);
    if(b>0){col[p]=x;rec(free^(1<<v),t,b-1,s,p+1);}
    if(t>0)for(int k=j+1;k<n;k++)if(d[k]<3){
     int m=(1<<v)|(1<<(i+k))|(1<<(j+k));if((free&m)==m){d[k]++;col[p]=x|(1<<k);rec(free^m,t-1,b,s,p+1);d[k]--;}
    }
    d[i]--;d[j]--;
   }
  }
 }
 static int[] ids=new int[128*128],lines=new int[128*128];
 static int gcd(int a,int b){return b==0?Math.abs(a):gcd(b,a%b);}
 static void tables(){
  HashMap<String,Integer> t=new HashMap<>(),l=new HashMap<>();
  for(int i=0;i<n*n;i++)for(int j=0;j<i;j++){
   int x=i%n,y=i/n,a=x-j%n,b=y-j/n,h=gcd(a,b);a/=h;b/=h;
   String s=a+","+b+",";
   lines[i*128+j]=lines[j*128+i]=l.computeIfAbsent(s+(b*x-a*y),k->l.size()+1);
   ids[i*128+j]=ids[j*128+i]=t.computeIfAbsent(s+(a*(x+j%n)+b*(y+j/n)),k->t.size()+1);
  }
 }
 static LongAdder total=new LongAdder(),sol=new LongAdder();
 static class Check{
  int[] mark=new int[16384],lc=new int[16384],x=new int[32],y=new int[32],pt=new int[32];
  int iter;
  void run(Graph g){
   int A=g.sizes[0],B=g.sizes[1];if(B==0)return;
   ArrayList<int[]> autos=new ArrayList<>();g.map(g,0,autos);
   long[] rows=g.labels[0],cols=g.labels[1];
   total.add((long)A*B*autos.size());
   for(int[] map:autos){
    int j=0;
    for(int i=0;i<n;i++)for(int w=g.a[i];w!=0;w&=w-1){
     y[j]=4*i;x[j++]=4*(map[Integer.numberOfTrailingZeros(w)]-n);
    }
    for(int r=0;r<A;r++){
     long R=rows[r];for(int i=0;i<K;i++)pt[i]=n*((int)(R>>>y[i])&15);
     outer:for(int c=0;c<B;c++){
      long C=cols[c];if(++iter==0){Arrays.fill(mark,0);iter=1;}
      for(int i=0;i<K;i++){
       int p=pt[i]+((int)(C>>>x[i])&15);point[i]=p;
       for(int b=0;b<i;b++){
        int id=ids[p*128+point[b]];
        if(mark[id]==iter)continue outer;mark[id]=iter;
       }
      }
      Arrays.fill(lc,0);
      for(int i=0;i<K;i++)for(int b=0;b<i;b++)if(++lc[lines[point[i]*128+point[b]]]>3)continue outer;
      sol.increment();if((n==5||sol.sum()<5))log("FOUND "+Arrays.toString(Arrays.copyOf(point,K)));
     }
    }
   }
  }
  int[] point=new int[32];
 }
 static ThreadLocal<Check> local=ThreadLocal.withInitial(Check::new);
 public static void main(String[]args){
  n=Integer.parseInt(args[0]);L=n*2;K=Integer.parseInt(args[1]);slack=5*n-3-2*K;if(slack>=3)throw new Error();tables();
  for(int s=0;s<=2;s++){
   int t=K-2*n+s,b=n-t-s;if(3*t+b>2*n-3)continue;
   new Gen().rec((1<<(2*n-2))-2,t,b,s,0);log("s="+s+" profiles="+profiles+" types="+types);
  }
  ArrayList<Graph> list=new ArrayList<>();
  for(Graph h:groups.values())for(Graph g=h;g!=null;g=g.next)if(g.sizes[1]>0)list.add(g);
  log("matched groups="+list.size());
  list.parallelStream().forEach(g->local.get().run(g));log("tested="+total+" passed="+sol);
 }
}

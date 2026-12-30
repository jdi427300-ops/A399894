import java.util.*;
import static java.lang.Long.*;

// Extend a symmetric 2k-point core by arbitrary individual cells.
// A completed board with j>=k antipodal pairs occurs C(j,k) times.
public class Grow extends Half {
    static long[] sl,sh;
    static int[][] rest;
    static int[] rank;
    static int goal;
    static int[] moves(int a){
        return new int[]{a,orbit(y[a]*n+n-1-x[a]),orbit(x[a]*n+y[a]),orbit(x[a]*n+n-1-y[a])};
    }
    static void mark(int a,int b,int c,int d,int[] cursor){
        int p=orbit(a),i=orbit(b),j=orbit(c),k=orbit(d);
        if(p!=i&&p!=j&&p!=k){
            if(i>j){int t=i;i=j;j=t;}
            if(j>k){int t=j;j=k;k=t;}
            if(i>j){int t=i;i=j;j=t;}
            if(j==k)j=i;
            int q=key(i,j,k);
            if(p<64)sl[q]|=1L<<p;else sh[q]|=1L<<p;
        }
        int ab=a*(last+1)+b;
        if(cursor[ab]==rest[ab].length)rest[ab]=Arrays.copyOf(rest[ab],2*cursor[ab]);
        rest[ab][cursor[ab]++]=(c<<8)|d;
    }
    static void pair(int a,int b,int c,int d,int[] cursor){
        mark(a,b,c,d,cursor);mark(b,a,c,d,cursor);
    }
    static void prepare(){
        sl=new long[lo.length];sh=new long[hi.length];
        rest=new int[(last+1)*(last+1)][16];
        int[] cursor=new int[rest.length];
        for(int a=0;a<=last;a++)for(int b=0;b<a;b++)
            for(int c=0;c<b;c++)for(int d=0;d<c;d++)if(conflict(a,b,c,d)){
                pair(a,b,c,d,cursor);pair(a,c,b,d,cursor);pair(a,d,b,c,cursor);
                pair(b,c,a,d,cursor);pair(b,d,a,c,cursor);pair(c,d,a,b,cursor);
            }
        for(int i=0;i<rest.length;i++)rest[i]=Arrays.copyOf(rest[i],cursor[i]);
        rank=new int[pairs];
        for(int a=0;a<pairs;a++)rank[a]=Arrays.stream(moves(a)).min().getAsInt();
    }
    final boolean[] used=new boolean[last+1];
    final int[][] pool=new int[goal+1][last+1];
    final long[] found=new long[goal+1];
    final int[][] example=new int[goal+1][];
    long cores,enough,nodes;
    int weight;
    void hit(int size){
        found[size]+=weight;
        if(example[size]==null){
            int[] s=example[size]=new int[size];
            int j=0;
            for(int i=0;i<=last;i++)if(used[i])s[j++]=i;
            if(j!=size)throw new AssertionError();
        }
    }
    void extend(int size,int count){
        nodes++;
        if(size>=goal-1)hit(size);
        if(size==goal)return;
        int[] from=pool[size],to=pool[size+1];
        for(int i=0;i<count&&size+count-i>=goal-1;i++){
            int a=from[i],t=0;
            if(size+1<goal){
                outer:for(int j=i+1;j<count;j++){
                    int b=from[j];
                    for(int cd:rest[a*(last+1)+b])if(used[cd>>8]&&used[cd&255])continue outer;
                    to[t++]=b;
                }
            }
            if(size+1+t<goal-1)continue;
            used[a]=true;
            extend(size+1,t);
            used[a]=false;
        }
    }
    void test(long l,long h){
        cores+=weight;
        int size=2*target;
        int cnt=2*(bitCount(l)+bitCount(h))-(extra==1&&has(l,h,pairs)?1:0);
        if(size+cnt<goal-1)return;
        enough+=weight;
        int[] list=pool[size];int t=0;
        while((l|h)!=0){
            int p;
            if(l!=0){p=numberOfTrailingZeros(l);l&=l-1;}
            else {p=64+numberOfTrailingZeros(h);h&=h-1;}
            list[t++]=p;
            if(p!=last-p)list[t++]=last-p;
        }
        if(t!=cnt)throw new AssertionError();
        for(int i=0;i<target;i++){int p=path[i];used[p]=used[last-p]=true;}
        extend(size,cnt);
        for(int i=0;i<target;i++){int p=path[i];used[p]=used[last-p]=false;}
    }
    void walk(int d,long l,long h,long u,long v){
        if(d==target){test(u,v);return;}
        while((l|h)!=0){
            if(d+bitCount(l)+bitCount(h)<target)return;
            int a;
            if(l!=0){a=numberOfTrailingZeros(l);l&=l-1;}
            else {a=64+numberOfTrailingZeros(h);h&=h-1;}
            int q=key(a,a,a);
            long bl=lo[q],bh=hi[q],il=sl[q],ih=sh[q];
            for(int j=0;j<d;j++){
                int b=path[j];
                q=key(b,b,a);
                bl|=lo[q];bh|=hi[q];il|=sl[q];ih|=sh[q];
                for(int i=0;i<j;i++){
                    q=key(path[i],b,a);
                    bl|=lo[q];bh|=hi[q];il|=sl[q];ih|=sh[q];
                }
            }
            if(a<64)il|=1L<<a;else ih|=1L<<a;
            path[d]=a;
            walk(d+1,l&~bl,h&~bh,u&~il,v&~ih);
        }
    }
    Grow run(int root){
        weight=(int)Arrays.stream(moves(root)).distinct().count();
        long l=0,h=0;
        for(int p=0;p<pairs;p++)if(rank[p]>root||p==root){
            if(p<64)l|=1L<<p;else h|=1L<<p;
        }
        // The minimum-rank pair is the chosen root. Place it before recursion.
        int q=key(root,root,root);
        long il=sl[q],ih=sh[q];
        if(root<64){l&=~(1L<<root);il|=1L<<root;}
        else {h&=~(1L<<root);ih|=1L<<root;}
        path[0]=root;
        walk(1,l&~lo[q],h&~hi[q],mask(m)&~il,mask(m-64)&~ih);
        return this;
    }
    public static void main(String[] args){
        long t=System.nanoTime();
        setup(Integer.parseInt(args[0]));prepare();
        goal=Integer.parseInt(args[1]);
        for(int arg=2;arg<args.length;arg++){
            target=Integer.parseInt(args[arg]);
            if(target<1||goal<2*target||goal>last+1)throw new IllegalArgumentException();
            List<Integer> jobs=new ArrayList<>();
            for(int a=0;a<pairs;a++)if(rank[a]==a)jobs.add(a);
            List<Grow> results=jobs.parallelStream().map(a->new Grow().run(a)).toList();
            System.out.printf("n=%d pairs=%d cores=%d enoughFor%d=%d nodesUnweighted=%d%n",
                n,target,results.stream().mapToLong(g->g.cores).sum(),goal-1,
                results.stream().mapToLong(g->g.enough).sum(),results.stream().mapToLong(g->g.nodes).sum());
            for(int s=goal-1;s<=goal;s++){
                long count=0;int[] first=null;
                for(Grow g:results){count+=g.found[s];if(first==null)first=g.example[s];}
                System.out.printf("size=%d incidences=%d example=%s%n",s,count,Arrays.toString(first));
            }
            System.out.printf(Locale.ROOT,"elapsed=%.3f%n",(System.nanoTime()-t)*1e-9);
        }
    }
}

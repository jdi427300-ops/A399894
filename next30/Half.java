import java.util.*;
import static java.lang.Long.*;

// Enumerate cores invariant under the half-turn about the board center.
// Each orbit is indexed by its smaller point id, id = n*y + x.
public class Half {
    static int n, last, m, pairs, start, extra, target;
    static int[] x,y;
    static long[] lo,hi;
    final int[] path=new int[m];
    static long[] counts,odd;
    static int[][] first, firstOdd;
    static long forbidden;
    static boolean bases(int a,int b,int c,int d){
        int u=x[a]-x[b],v=y[a]-y[b];
        return u*(y[c]-y[d])==v*(x[c]-x[d]) &&
            u*(x[a]+x[b]-x[c]-x[d])+v*(y[a]+y[b]-y[c]-y[d])==0;
    }
    static boolean line(int a,int b,int c){
        return (x[a]-x[b])*(y[a]-y[c])==(y[a]-y[b])*(x[a]-x[c]);
    }
    static boolean conflict(int a,int b,int c,int d){
        return (line(a,b,c)&&line(a,b,d))||bases(a,b,c,d)||bases(a,c,b,d)||bases(a,d,b,c);
    }
    static int orbit(int a){return Math.min(a,last-a);}
    static int key(int i,int j,int k){return (i*m+j)*m+k;}
    static void block(int a,int b,int c,int p){
        if(p==a||p==b||p==c)return;
        int q=key(a,b,c);
        if(p<64)lo[q]|=1L<<p;
        else hi[q]|=1L<<p;
    }
    static void record(int[] v){
        Arrays.sort(v);
        int d=1;
        for(int i=1;i<4;i++)if(v[i]!=v[d-1])v[d++]=v[i];
        int a=v[0],b=v[1],c=v[2],e=v[3];
        if(d==2){block(a,a,a,b);block(b,b,b,a);}
        else if(d==3){block(a,a,b,c);block(a,a,c,b);block(b,b,c,a);}
        else if(d==4){block(a,b,c,e);block(a,b,e,c);block(a,c,e,b);block(b,c,e,a);}
        else throw new AssertionError();
    }
    static void setup(int size){
        forbidden=0;
        if(size<2||size>15)throw new IllegalArgumentException();
        n=size;last=n*n-1;m=(last+2)/2;pairs=(last+1)/2;
        extra=m-pairs;
        x=new int[last+1];y=new int[last+1];
        counts=new long[m+1];odd=new long[m+1];
        first=new int[m+1][];firstOdd=new int[m+1][];
        lo=new long[m*m*m];hi=new long[m*m*m];
        int[] v=new int[4];
        for(int a=0;a<=last;a++){
            x[a]=a%n;y[a]=a/n;
            for(int b=0;b<a;b++)for(int c=0;c<b;c++)for(int d=0;d<c;d++)
                if(conflict(a,b,c,d)){
                    forbidden++;
                    v[0]=orbit(a);v[1]=orbit(b);v[2]=orbit(c);v[3]=orbit(d);
                    record(v);
                }
        }
    }
    static long mask(int k){return k>=64?-1L:k<=0?0L:(1L<<k)-1;}
    static boolean has(long l,long h,int a){return (((a<64?l:h)>>>a)&1)!=0;}
    void visit(int d,long l,long h){
        counts[d]++;
        if(first[d]==null)first[d]=Arrays.copyOf(path,d);
        if(extra!=0&&has(l,h,pairs)){
            odd[d]++;
            if(firstOdd[d]==null)firstOdd[d]=Arrays.copyOf(path,d);
        }
    }
    void dfs(int d,long l,long h){
        if(d>=start)visit(d,l,h);
        if(d==target)return;
        long left=l&mask(pairs),right=h&mask(pairs-64);
        while((left|right)!=0){
            if(d+bitCount(left)+bitCount(right)<start)return;
            int a;
            if(left!=0){a=numberOfTrailingZeros(left);left&=left-1;l&=l-1;}
            else {a=64+numberOfTrailingZeros(right);right&=right-1;h&=h-1;}
            int q=key(a,a,a);
            long u=l&~lo[q],v=h&~hi[q];
            for(int j=0;j<d;j++){
                int b=path[j];
                q=key(b,b,a);u&=~lo[q];v&=~hi[q];
                for(int i=0;i<j;i++){
                    q=key(path[i],b,a);u&=~lo[q];v&=~hi[q];
                }
            }
            path[d]=a;
            dfs(d+1,u,v);
        }
    }
    static String ids(int[] core,boolean center){
        int k=core.length;
        int[] set=Arrays.copyOf(core,k*2+(center?1:0));
        for(int i=0;i<k;i++)set[set.length-i-1]=last-core[i];
        if(center)set[k]=pairs;
        return Arrays.toString(set);
    }
    public static void main(String[] args){
        long t=System.nanoTime();
        setup(Integer.parseInt(args[0]));
        start=Integer.parseInt(args[1]);target=pairs;
        System.out.printf("n=%d forbidden=%d minPairs=%d%n",n,forbidden,start);
        new Half().dfs(0,mask(m),mask(m-64));
        for(int i=start;i<=pairs;i++){
            System.out.printf("pairs=%d even=%d withCenter=%d%n",i,counts[i],odd[i]);
            if(counts[i]==0)break;
            System.out.println("evenExample="+ids(first[i],false));
            if(odd[i]!=0)System.out.println("oddExample="+ids(firstOdd[i],true));
        }
        System.out.printf(Locale.ROOT,"seconds=%.3f%n",(System.nanoTime()-t)*1e-9);
    }
}

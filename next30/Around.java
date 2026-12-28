import java.util.*;
import static java.lang.Integer.*;
/**
 * Enumerate all 30-point extensions of subsets of a given 29-point witness.
 * For each deleted h-set, at least h+1 of the 140 outside points are needed.
 * A violation has 1, 2, 3 or 4 outside points. Store conflicts by the last
 * outside index, tagged with the earlier outside indices and a fixed mask.
 */
public class Around {
    static final int N=13, K=29, M=N*N-K;
    static final int[] x=new int[N*N],y=new int[N*N];
    static final int[][] singles=new int[M][];
    static final long[][] others=new long[M][];
    static int[] candidates=new int[M];
    static boolean[] taken=new boolean[M+1];
    static long subsets,survived,nodes;
    static int remove;
    static boolean parallel(int a,int b,int c,int d){
        return (x[a]-x[b])*(y[c]-y[d])==(y[a]-y[b])*(x[c]-x[d]);
    }
    static boolean bases(int a,int b,int c,int d){
        return parallel(a,b,c,d) && (x[a]-x[b])*(x[a]+x[b]-x[c]-x[d])
            +(y[a]-y[b])*(y[a]+y[b]-y[c]-y[d])==0;
    }
    static void load(String path)throws Exception{
        String text=java.nio.file.Files.readString(java.nio.file.Path.of(path));
        Scanner sc=new Scanner(text).useDelimiter("[^0-9]+");
        boolean[] board=new boolean[N*N];
        for(int i=0;i<K;i++){
            x[i]=sc.nextInt();y[i]=sc.nextInt();
            int p=N*y[i]+x[i];if(board[p]||x[i]>=N)throw new AssertionError();
            board[p]=true;
        }
        if(sc.hasNextInt())throw new AssertionError();
        for(int i=0,j=K;i<board.length;i++)if(!board[i]){x[j]=i%N;y[j++]=i/N;}
        for(int a=0;a<N*N;a++){
            ArrayList<Integer> one=new ArrayList<>();
            ArrayList<Long> rest=new ArrayList<>();
            for(int b=0;b<a;b++)for(int c=0;c<b;c++)for(int d=0;d<c;d++){
                if((parallel(a,b,a,c)&&parallel(a,b,a,d))||bases(a,b,c,d)||bases(a,c,b,d)||bases(a,d,b,c)){
                    if(a<K)throw new AssertionError("bad input");
                    if(b<K)one.add((1<<b)|(1<<c)|(1<<d));
                    else{
                        long mask=(c<K?1L<<c:0L)|(d<K?1L<<d:0L);
                        rest.add(mask|((long)(b-K+1)<<32)|((long)Math.max(0,c-K+1)<<40)|((long)Math.max(0,d-K+1)<<48));
                    }
                }
            }
            if(a>=K){
                singles[a-K]=one.stream().mapToInt(j->j).toArray();
                others[a-K]=rest.stream().mapToLong(j->j).toArray();
            }
        }
        taken[0]=true;
    }
    static void extend(int start,int end,int need){
        nodes++;
        if(need==0){
            System.out.println("FOUND deletion mask="+remove+" selected outsiders="+Arrays.toString(taken));
            System.exit(0);
        }
        outer:for(int i=start;i<=end-need;i++){
            int a=candidates[i];
            for(long q:others[a]){
                if(((int)q&remove)==0 && taken[(int)(q>>>32)&255] && taken[(int)(q>>>40)&255] && taken[(int)(q>>>48)&255])continue outer;
            }
            taken[a+1]=true;extend(i+1,end,need-1);taken[a+1]=false;
        }
    }
    static void test(int mask,int need){
        subsets++;remove=mask;
        int count=0;
        outer:for(int i=0;i<M;i++){
            for(int triple:singles[i])if((triple&mask)==0)continue outer;
            candidates[count++]=i;
        }
        if(count>=need){survived++;extend(0,count,need);}
    }
    public static void main(String[] args)throws Exception{
        load(args[0]);int max=parseInt(args[1]);
        for(int h=0;h<=max;h++){
            subsets=survived=nodes=0;
            if(h==0)test(0,1);
            else for(int m=(1<<h)-1;m<(1<<K);){
                test(m,h+1);
                int low=m&-m,add=m+low;
                m=add|(((add^m)>>>2)/low);
            }
            System.out.printf("h=%d deletion_sets=%d enough_candidates=%d nodes=%d extensions=0%n",h,subsets,survived,nodes);
        }
    }
}

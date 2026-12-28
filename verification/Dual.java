import java.util.*;
import java.util.concurrent.atomic.LongAdder;
import static java.lang.Integer.*;

// A second join, sharing only the one-dimensional generator, compression and bins.
// Match one shore via the graph of intersecting neighborhoods. At a leaf,
// identify the other shore from the full multiset of neighborhoods.
public class Dual extends Join13 {
    static class Pattern {
        int[][] masks = new int[2][n], colors = new int[2][n];
        int[] tmp = new int[n], sig = new int[2];
        void read(long low,long high){
            Arrays.fill(masks[0],0);
            for(int j=0;j<n;j++){
                int m=bits[(int)((j<6?low:high) >>> (9*(j<6?j:j-6))) & 511];
                masks[1][j]=m;
                for(int w=m;w!=0;w&=w-1)masks[0][numberOfTrailingZeros(w)] |= 1<<j;
            }
            for(int side=0;side<2;side++)
                for(int j=0;j<n;j++)colors[side][j]=bitCount(masks[side][j]);
            // Alternating one-shore updates are NOT shore invariant.
            // Compute simultaneous updates via two temporary vectors.
            for(int k=0;k<8;k++){
                step(0,tmp);
                step(1,colors[1]);
                int[] t=colors[0];colors[0]=tmp;tmp=t;
            }
            for(int i=0;i<2;i++){
                int sum=0; for(int c:colors[i])sum+=c;
                sig[i]=sum;
            }
        }
        void step(int side,int[] out){
            int[] adj=masks[side],other=colors[1-side],own=colors[side];
            for(int i=0;i<n;i++){
                int h=own[i]*43;
                for(int v=adj[i];v!=0;v&=v-1)h+=other[numberOfTrailingZeros(v)];
                out[i]=rotateLeft(h*0x9e3779b9,13)^h;
            }
        }
    }
    static class Type {
        int[] row,col,color,order,prior;
        long[] y=new long[4], x=new long[4]; int ny,nx; Type next;
        Type(Pattern p,int side,Type old){
            next=old;
            row=p.masks[side].clone();col=p.masks[1-side].clone();
            color=p.colors[side].clone();order=new int[n];prior=new int[n];
            int visited=0;
            for(int k=0;k<n;k++){
                int best=-1000;
                for(int i=0;i<n;i++)if((visited&(1<<i))==0){
                    int adjacent=0,ties=0;
                    for(int j=0;j<n;j++){
                        if(color[j]==color[i])ties++;
                        if((row[i]&row[j])!=0)adjacent|=1<<j;
                    }
                    int weight=20*bitCount(adjacent&visited)-ties;
                    if(weight>best){best=weight;order[k]=i;prior[k]=visited&adjacent;}
                }
                visited|=1<<order[k];
            }
        }
        void add(int side,long label){
            if(side==0){
                if(ny==y.length)y=Arrays.copyOf(y,2*ny);
                y[ny++]=label;
            }else{
                if(nx==x.length)x=Arrays.copyOf(x,2*nx);
                x[nx++]=label;
            }
        }
    }
    static class Match {
        HashMap<Integer,Type> index=new HashMap<>();
        Pattern p=new Pattern();
        int[] possible=new int[13], image=new int[13], reverse=new int[8192];
        int[] candRow,candCol;
        int direction;
        Type t;
        boolean found;
        long tested,legal;

        void ingest(int side){
            direction=side;
            candRow=p.masks[side];candCol=p.masks[1-side];
            int key=17*p.sig[side]+p.sig[1-side];
            Type head=index.get(key);
            for(int j=0;j<n;j++)reverse[candCol[j]] |= 1<<j;
            loop: for(t=head;t!=null;t=t.next){
                for(int i=0;i<n;i++){
                    int choices=0;
                    for(int j=0;j<n;j++)if(p.colors[side][j]==t.color[i])choices|=1<<j;
                    if(choices==0)continue loop;
                    possible[i]=choices;
                }
                found=false;
                assign(0,0);
                if(found)break;
            }
            if(t==null){
                t=new Type(p,side,head);index.put(key,t);
                for(int i=0;i<n;i++)possible[i]=0;
                for(int i=0;i<n;i++)for(int j=0;j<n;j++)
                    if(t.color[i]==t.color[j])possible[i]|=1<<j;
                found=false;
                assign(0,0);
                if(!found)throw new AssertionError("identity missing");
            }
            for(int j=0;j<n;j++)reverse[candCol[j]]=0;
        }
        void assign(int k,int used){
            if(k==n){finish(0,0,0L);return;}
            int i=t.order[k];
            outer:for(int w=possible[i]&~used;w!=0;w&=w-1){
                int j=numberOfTrailingZeros(w);
                for(int edges=t.prior[k];edges!=0;edges&=edges-1)
                    if((candRow[j]&candRow[image[numberOfTrailingZeros(edges)]])==0)continue outer;
                image[i]=j;
                assign(k+1,used|(1<<j));
                if(found && direction==0)return;
            }
        }
        void finish(int j,int used,long label){
            if(j==n){
                found=true;
                if(direction==0){
                    label=0;
                    for(int i=0;i<n;i++)label|=(long)image[i]<<(i*4);
                }
                t.add(direction,label);return;
            }
            int m=0;
            for(int w=t.col[j];w!=0;w&=w-1)m|=1<<image[numberOfTrailingZeros(w)];
            for(int w=reverse[m]&~used;w!=0;w&=w-1){
                int i=numberOfTrailingZeros(w);
                finish(j+1,used|(1<<i),label|((long)i<<(4*j)));
                if(found && direction==0)return;
            }
        }
        int[] yy=new int[32],xx=new int[32],loc=new int[32],q=new int[32],stamp=new int[32768];
        int clock;
        void check(Type g){
            if(g.nx==0||g.ny==0)return;
            int k=0;
            for(int i=n-1;i>=0;i--)for(int w=g.col[i];w!=0;w&=w-1){
                xx[k]=4*i;yy[k++]=4*numberOfTrailingZeros(w);
            }
            if(k!=K)throw new AssertionError();
            for(int j=0;j<g.ny;j++){
                for(int i=0;i<k;i++)loc[i]=((int)(g.y[j]>>>yy[i])&15);
                next:for(int h=0;h<g.nx;h++){
                    tested++;
                    long x=g.x[h];
                    if(++clock==0){Arrays.fill(stamp,0);clock=1;}
                    for(int i=0;i<k;i++){
                        int a=loc[i]+n*((int)(x>>>xx[i])&15);
                        q[i]=a;
                        for(int u=i-1;u>=0;u--){
                            int id=mirror[a][q[u]];
                            if(stamp[id]==clock)continue next;
                            stamp[id]=clock;
                        }
                    }
                    for(int i=0;i<k;i++)for(int b=0;b<i;b++){
                        int count=0;
                        for(int c=0;c<b;c++)if((q[i]%n-q[b]%n)*(q[i]/n-q[c]/n)==
                          (q[i]/n-q[b]/n)*(q[i]%n-q[c]%n) && ++count>=2)continue next;
                    }
                    if(++legal<=1)log("witness "+Arrays.toString(Arrays.copyOf(q,k)));
                }
            }
        }
        void process(Bin b){
            for(int i=b.count-1;i>=0;i--){
                long[] blk=b.blocks.get(i/BLOCK);int z=(i%BLOCK)*2;
                p.read(blk[z],blk[z+1]);
                if(p.sig[0]<=p.sig[1])ingest(0);
                if(p.sig[1]<=p.sig[0])ingest(1);
            }
            b.blocks.clear();
            for(Type h:index.values())for(Type t=h;t!=null;t=t.next)check(t);
            examined.add(tested);accepted.add(legal);
            long v=progress.incrementAndGet();
            if(v%64==0)log("bins="+v+" seen="+examined+" accepted="+accepted);
        }
    }
    static LongAdder examined=new LongAdder(),accepted=new LongAdder();
    static java.util.concurrent.atomic.AtomicLong progress=new java.util.concurrent.atomic.AtomicLong();
    static int[][] mirror;
    // Compare all pairs directly with the parallel-and-perpendicular criterion.
    static void mirrors(){
        int size=n*n,num=0;
        mirror=new int[size][size];
        for(int a=0;a<size;a++)for(int b=0;b<a;b++){
            int x=a%n-b%n,y=a/n-b/n;
            if(mirror[a][b]!=0)continue;
            mirror[a][b]=mirror[b][a]=++num;
            for(int c=a+1;c<size;c++)for(int d=0;d<c;d++)
                if(x*(c/n-d/n)==y*(c%n-d%n) &&
                  x*(a%n+b%n-c%n-d%n)+y*(a/n+b/n-c/n-d/n)==0)
                    mirror[c][d]=mirror[d][c]=num;
        }
    }
    public static void main(String[] args){
        n=parseInt(args[0]);K=parseInt(args[1]);L=n*2;slack=5*n-3-2*K;
        if(n<6||n>13||slack<0||slack>2)throw new IllegalArgumentException();
        log("Dual n="+n+" K="+K);
        mirrors();
        int z=0;
        for(int i=1;i<1<<n;i++)if(bitCount(i)<=3){code[i]=z;bits[z++]=i;}
        Arrays.setAll(bins,i->new Bin());
        List<Runnable> tasks=new ArrayList<>();
        for(int s=0;s<=slack;s++){
            Arrays.setAll(census[s],i->new LongAdder());
            new Gen().dfs((1<<(2*n-2))-2,K-2*n+s,3*n-K-2*s,slack-s,s,0,0,0,0,tasks);
        }
        Collections.shuffle(tasks,new Random(11213));
        tasks.parallelStream().forEach(Runnable::run);
        gens.forEach(Gen::flush);
        log("profiles="+Arrays.stream(bins).mapToLong(b->b.count).sum());
        Arrays.stream(bins).parallel().forEach(b->new Match().process(b));
        log("examined="+examined+" accepted="+accepted);
    }
}

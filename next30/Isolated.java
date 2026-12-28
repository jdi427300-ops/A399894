import java.util.*;
import java.util.concurrent.atomic.LongAdder;
/** n=13, K=30. Two singleton rows and columns, with at least one isolated edge. */
public class Isolated extends Join13 {
    static final class IsoGen extends Gen {
        @Override void emit(int a,int b,int c,int S){
            if(a!=8191 || Integer.bitCount(b)!=11)return;
            if(((cols[11]|cols[12])&~b)==0)return;
            super.emit(a,b,c,S);
        }
    }
    public static void main(String[] args){
        n=13;K=30;slack=2;L=26;
        log("n=13 K=30 singleton rows=2 singleton columns=2 isolated>=1");
        workers=ThreadLocal.withInitial(()->{Gen g=new IsoGen();gens.add(g);return g;});
        tables();
        for(int m=1,j=0;m<8192;m++)if(Integer.bitCount(m)<=3){code[m]=j;bits[j++]=m;}
        Arrays.setAll(bins,i->new Bin());
        Arrays.setAll(census[2],i->new LongAdder());
        List<Runnable> tasks=new ArrayList<>();
        new IsoGen().dfs((1<<24)-2,6,5,0,2,0,0,0,0,tasks);
        Collections.shuffle(tasks,new Random(13030));
        tasks.parallelStream().forEach(Runnable::run);
        gens.forEach(Gen::flush);
        log("profiles="+Arrays.stream(bins).mapToLong(b->b.count).sum());
        Arrays.stream(bins).parallel().forEach(b->new Group().process(b));
        log("types="+types+" matched="+matched+" tested="+total+" passed="+sol);
    }
}

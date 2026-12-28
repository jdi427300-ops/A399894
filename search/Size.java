import java.util.*;
import java.util.concurrent.atomic.LongAdder;
import java.util.stream.*;
public class Size extends Join13 {
 static class Tally extends Gen {
   @Override void emit(int a,int b,int c,int S){
     if(a!=8191)return;
     int r=13-Integer.bitCount(b);if(r>2)return;
     int revb=Integer.reverse(b)>>>19, revc=Integer.reverse(c)>>>19;
     int i=Integer.lowestOneBit((b^revb)|(c^revc));
     if(((b&i)+(c&i))>((revb&i)+(revc&i)))return;
     census[S][r].increment();
   }
 }
 public static void main(String[] args){
  n=13;K=30;L=26;slack=2;
  workers=ThreadLocal.withInitial(Tally::new);
  for(int s:new int[]{2,1,0}){
   ArrayList<Runnable> jobs=new ArrayList<>();
   Arrays.setAll(census[s],i->new LongAdder());
   new Tally().dfs((1<<24)-2,4+s,9-2*s,2-s,s,0,0,0,0,jobs);
   Collections.shuffle(jobs,new Random(2026));
   int pieces=64;
   for(int i=0;i<pieces;i++){
    jobs.subList(i*jobs.size()/pieces,(i+1)*jobs.size()/pieces).parallelStream().forEach(Runnable::run);
    if(i==0||i%8==7)log("s="+s+" batches="+(i+1)+"/64 "+Arrays.toString(census[s]));
   }
  }
 }
}

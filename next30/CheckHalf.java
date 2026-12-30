import java.util.*;
import java.nio.file.*;
import java.security.MessageDigest;

// Export one representative per dihedral class of maximum even cores.
// Use the same recursion as Grow, with no extensions.
public class CheckHalf extends Grow {
    static TreeSet<String> reps=new TreeSet<>();
    static class Export extends Grow {
        @Override void test(long l,long h){
            int[] best=null;
            for(int r=0;r<4;r++){
                int[] t=new int[target];
                for(int i=0;i<target;i++)t[i]=moves(path[i])[r];
                Arrays.sort(t);
                if(best==null||Arrays.compare(t,best)<0)best=t;
            }
            reps.add(ids(best,false));
        }
    }
    static class Positive extends Grow {
        boolean[] expected;
        @Override void test(long l,long h){
            int count=0;
            for(int p=0;p<=last;p++)if(expected[p]){
                if(p!=last-p&&expected[last-p])used[p]=true;
                else {
                    if(!has(l,h,orbit(p)))throw new AssertionError();
                    pool[2*target][count++]=p;
                }
            }
            weight=1;
            extend(2*target,count);
            if(found[goal]!=1)throw new AssertionError();
        }
        void check(Path input)throws Exception{
            expected=new boolean[last+1];
            try(Scanner sc=new Scanner(Files.readString(input)).useDelimiter("[^0-9]+")){
                while(sc.hasNextInt()){
                    int x=sc.nextInt(),y=sc.nextInt();
                    expected[y*n+x]=true;
                }
            }
            target=0;
            long l=0,h=0;
            for(int i=0;i<pairs;i++)if(expected[i]&&expected[last-i]){
                target++;
                if(i<64)l|=1L<<i;else h|=1L<<i;
            }
            walk(0,l,h,mask(m),mask(m-64));
            if(found[goal]!=1)throw new AssertionError();
            System.out.printf("recovered=%s pairs=%d goal=%d%n",input.getFileName(),target,goal);
        }
    }
    public static void main(String[] args){
        try{
            int size=Integer.parseInt(args[0]);
            setup(size);prepare();
            MessageDigest md=MessageDigest.getInstance("SHA-256");
            for(int a=0;a<=last;a++)for(int b=0;b<a;b++)
                for(int c=0;c<b;c++)for(int d=0;d<c;d++)if(conflict(a,b,c,d))
                    md.update(new byte[]{(byte)a,(byte)b,(byte)c,(byte)d});
            System.out.printf("n=%d forbidden=%d sha256=%s%n",n,forbidden,HexFormat.of().formatHex(md.digest()));
            target=Integer.parseInt(args[1]);goal=2*target;
            for(int i=0;i<pairs;i++)if(rank[i]==i)new Export().run(i);
            Files.writeString(Path.of("next30/cores"+n+".json"),"[\n"+String.join(",\n",reps)+"\n]\n");
            System.out.printf("n=%d pairs=%d representatives=%d%n",n,target,reps.size());
            if(n==13){
                goal=29;
                for(String f:new String[]{"grid13/points.json","next30/points29.json"})new Positive().check(Path.of(f));
            }
        }catch(Exception e){throw new RuntimeException(e);}
    }
}

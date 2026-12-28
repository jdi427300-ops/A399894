import java.util.*;
class Seek12 {
 static int n=12; static void log(String s){System.out.println(s);} static int[] ids=new int[144*144],lines=new int[144*144];
 static int gcd(int a,int b){return b==0?Math.abs(a):gcd(b,a%b);}
 static void tables(){
  HashMap<String,Integer> t=new HashMap<>(),l=new HashMap<>();
  for(int i=0;i<n*n;i++)for(int j=0;j<i;j++){
   int x=i%n,y=i/n,a=x-j%n,b=y-j/n,h=gcd(a,b);a/=h;b/=h;
   String s=a+","+b+",";
   lines[i*144+j]=lines[j*144+i]=l.computeIfAbsent(s+(b*x-a*y),k->l.size()+1);
   ids[i*144+j]=ids[j*144+i]=t.computeIfAbsent(s+(a*(x+j%n)+b*(y+j/n)),k->t.size()+1);
  }
 }
  static Random rnd=new Random(399894);
 static int[] board=new int[144], cnt=new int[16384],ln=new int[16384];
 static int update(int i,int p,int sign){
  int val=0;
  for(int j=0;j<27;j++)if(j!=i){
   int k=144*p+board[j],b=ids[k],l=lines[k];
   cnt[b]+=sign;ln[l]+=sign;
   if(cnt[b]>(sign>0?1:0))val++;
   if(ln[l]>(sign>0?3:2))val++;
  }return val;
 }
 public static void main(String[]z){
  rnd.setSeed(Long.parseLong(z[0])); tables();for(int i=0;i<144;i++)board[i]=i;
  int E=0,best=1000;
  for(int i=0;i<27;i++)E+=updateInit(i);
  for(int t=0;t<450000000;t++){
   int i=rnd.nextInt(27),j=27+rnd.nextInt(117);
   int a=board[i],b=board[j],loss=update(i,a,-1),gain=update(i,b,1);
   double temp=0.34-0.225*(t%500000)/500000.;
   if(gain<=loss||rnd.nextDouble()<Math.exp((loss-gain)/temp)){
    E+=gain-loss;board[i]=b;board[j]=a;
    if(E<best){best=E;if(best<=3)log(best+" "+Arrays.toString(Arrays.copyOf(board,27)));if(best==0)return;}
   }else{update(i,b,-1);update(i,a,1);}
  }
 }
 static int updateInit(int i){
  int val=0;for(int j=0;j<i;j++){int k=i*144+j;if(++cnt[ids[k]]>1)val++;if(++ln[lines[k]]>3)val++;}return val;
 }
}



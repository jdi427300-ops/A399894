import java.util.*;
class Seek extends Trap {
 static Random rnd=new Random(399894);
 static int[] board=new int[121], cnt=new int[16384],ln=new int[16384];
 static int update(int i,int p,int sign){
  int val=0;
  for(int j=0;j<24;j++)if(j!=i){
   int k=128*p+board[j],b=ids[k],l=lines[k];
   cnt[b]+=sign;ln[l]+=sign;
   if(cnt[b]>(sign>0?1:0))val++;
   if(ln[l]>(sign>0?3:2))val++;
  }return val;
 }
 public static void main(String[]z){
  tables();for(int i=0;i<121;i++)board[i]=i;
  int E=0,best=1000;
  for(int i=0;i<24;i++)E+=updateInit(i);
  for(int t=0;t<150000000;t++){
   int i=rnd.nextInt(24),j=24+rnd.nextInt(97);
   int a=board[i],b=board[j],loss=update(i,a,-1),gain=update(i,b,1);
   double temp=0.53-0.46*(t%300000)/300000.;
   if(gain<=loss||rnd.nextDouble()<Math.exp((loss-gain)/temp)){
    E+=gain-loss;board[i]=b;board[j]=a;
    if(E<best){best=E;if(best<=3)log(best+" "+Arrays.toString(Arrays.copyOf(board,24)));if(best==0)return;}
   }else{update(i,b,-1);update(i,a,1);}
  }
 }
 static int updateInit(int i){
  int val=0;for(int j=0;j<i;j++){int k=i*128+j;if(++cnt[ids[k]]>1)val++;if(++ln[lines[k]]>3)val++;}return val;
 }
}

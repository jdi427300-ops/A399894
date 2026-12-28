import java.util.*;
class Count13 {
 static long[][] count = new long[3][3];
 static int[] d=new int[13];
 static int S,limit;
 static void finish(int s,int first){
  if(s>0){
   for(int i=first;i<=12;i++)if(d[i]<3){d[i]++;finish(s-1,i);d[i]--;}
   return;
  }
  int r=0;for(int x:d){if(x==0)return;if(x==1)r++;}
  if(r>limit)return;
  for(int i=0;i<6;i++){if(d[i]>d[12-i])return;if(d[i]<d[12-i])break;}
  count[S][r]++;
 }
 static void dfs(int hi,int used,int t,int b,int gap){
  if(t+b==0){finish(S,0);return;}
  while((used&(1<<hi))!=0)hi--;
  if(gap>0)dfs(hi-1,used,t,b,gap-1);
  for(int j=Math.min(hi,12);2*j>hi;j--){
   int i=hi-j;
   if(d[i]>=3||d[j]>=3)continue;
   d[i]++;d[j]++;
   if(b>0)dfs(hi-1,used,t,b-1,gap);
   if(t>0)for(int k=0;k<i;k++)if(d[k]<3){
    int other=(1<<(k+i))|(1<<(k+j));
    if((other&used)!=0)continue;
    d[k]++;dfs(hi-1,used|other,t-1,b,gap);d[k]--;
   }
   d[i]--;d[j]--;
  }
 }
 public static void main(String[] args){
  int m=Integer.parseInt(args[0]);limit=62-2*m;
  for(S=0;S<=limit;S++){
   dfs(23,0,m-26+S,39-m-2*S,limit-S);
   System.out.println("s="+S+" by singles on other side: "+Arrays.toString(count[S]));
  }
 }
}



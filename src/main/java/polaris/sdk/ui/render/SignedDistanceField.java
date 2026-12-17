package polaris.sdk.ui.render;
/** Exact separable squared Euclidean distance transform of a glyph coverage mask.
 * Only cache misses use this CPU transform; glass geometry and per-frame rendering stay in GLSL.
 * RGB stores a scalar signed distance, not an MSDF edge-coloring approximation.
 */
final class SignedDistanceField {
 private static final double FAR=1e12;
 static byte[] encode(float[] alpha,int width,int height,float range){
  if(width<1||height<1||alpha.length!=width*height||!Float.isFinite(range)||range<=0)throw new IllegalArgumentException("SDF size/range");
  double[] outer=new double[alpha.length],inner=new double[alpha.length];
  for(int i=0;i<alpha.length;i++){
   double a=Math.max(0,Math.min(1,alpha[i]));
   outer[i]=a>=1?FAR:a<=0?0:Math.pow(Math.max(0,a-.5),2);
   inner[i]=a<=0?FAR:a>=1?0:Math.pow(Math.max(0,.5-a),2);
  }
  transform(outer,width,height);transform(inner,width,height);byte[] result=new byte[alpha.length];
  for(int i=0;i<result.length;i++){double d=Math.sqrt(outer[i])-Math.sqrt(inner[i]);result[i]=(byte)Math.round(255*Math.max(0,Math.min(1,.5+d/(2*range))));}
  return result;
 }
 private static void transform(double[] grid,int width,int height){
  int max=Math.max(width,height);double[] f=new double[max],d=new double[max],z=new double[max+1];int[] v=new int[max];
  for(int x=0;x<width;x++){for(int y=0;y<height;y++)f[y]=grid[y*width+x];line(f,d,v,z,height);for(int y=0;y<height;y++)grid[y*width+x]=d[y];}
  for(int y=0;y<height;y++){int row=y*width;System.arraycopy(grid,row,f,0,width);line(f,d,v,z,width);System.arraycopy(d,0,grid,row,width);}
 }
 private static void line(double[] f,double[] d,int[] v,double[] z,int n){
  int k=0;v[0]=0;z[0]=Double.NEGATIVE_INFINITY;z[1]=Double.POSITIVE_INFINITY;
  for(int q=1;q<n;q++){
   double s=((f[q]+(double)q*q)-(f[v[k]]+(double)v[k]*v[k]))/(2.0*(q-v[k]));
   while(k>0&&s<=z[k]){k--;s=((f[q]+(double)q*q)-(f[v[k]]+(double)v[k]*v[k]))/(2.0*(q-v[k]));}
   k++;v[k]=q;z[k]=s;z[k+1]=Double.POSITIVE_INFINITY;
  }
  k=0;for(int q=0;q<n;q++){while(z[k+1]<q)k++;double dx=q-v[k];d[q]=dx*dx+f[v[k]];}
 }
}

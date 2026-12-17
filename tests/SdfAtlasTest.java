package polaris.sdk.ui.render;
/** Verifies an actual signed-distance reconstruction, not a blurred alpha bitmap. */
public final class SdfAtlasTest {
 public static void main(String[] args){
  int w=41,h=41;float[] coverage=new float[w*h];for(int y=10;y<=30;y++)for(int x=10;x<=30;x++)coverage[y*w+x]=1;
  byte[] sdf=SignedDistanceField.encode(coverage,w,h,8);int count=0;
  if((sdf[20*w+20]&255)<240)throw new AssertionError("inside sign");count++;
  if((sdf[0]&255)>5)throw new AssertionError("outside sign");count++;
  for(int x=2;x<18;x++)if((sdf[20*w+x]&255)>(sdf[20*w+x+1]&255))throw new AssertionError("distance not monotonic");count++;
  java.util.Set<Integer> levels=new java.util.HashSet<Integer>();for(int x=3;x<18;x++)levels.add(sdf[20*w+x]&255);
  if(levels.size()<10)throw new AssertionError("only binary/coverage values, not a distance field");count++;
  for(int x=0;x<w;x++)if((sdf[20*w+x]&255)!=(sdf[20*w+w-1-x]&255))throw new AssertionError("asymmetric Euclidean transform");count++;
  byte[] empty=SignedDistanceField.encode(new float[25],5,5,4);for(byte b:empty)if((b&255)!=0)throw new AssertionError("empty glyph, e.g. space");count++;
  float[] full=new float[25];java.util.Arrays.fill(full,1);byte[] solid=SignedDistanceField.encode(full,5,5,4);for(byte b:solid)if((b&255)!=255)throw new AssertionError("full mask");count++;
  float[] aa={0,.25f,.5f,.75f,1};byte[] ramp=SignedDistanceField.encode(aa,5,1,4);if((ramp[2]&255)!=128||!(ramp[1]<ramp[2]||((ramp[1]&255)<(ramp[2]&255))))throw new AssertionError("subpixel edge seed");count++;
  System.out.println("TOTAL "+count+" SDF GLYPH TRANSFORM CHECKS PASSED");
 }
}

package polaris.sdk.ui.render;
import polaris.sdk.ui.*;
import java.awt.*;
import java.awt.font.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.nio.*;
import java.util.*;
/** DPI-native hinted coverage plus true scalar-SDF glyphs. Font files are never packaged. */
final class GlyphAtlas implements AutoCloseable {
 static final int SIZE=2048;
 static final class Glyph {int texture,x,y,w,h;float advanceEm,offsetXEm,offsetYEm,emPixels,range;boolean sdf;}
 private static final class Page{int texture,x=1,y=1,row;Page(int texture){this.texture=texture;}}
 private final NativeBackend backend;
 private final Map<String,Glyph> glyphs=new HashMap<String,Glyph>();
 private final Map<String,Font> fonts=new HashMap<String,Font>();
 private final java.util.List<Page> pages=new ArrayList<Page>();
 private final FontRenderContext frc=new FontRenderContext(new AffineTransform(),true,true);
 private final Set<String> available=new HashSet<String>(Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
 private String latin,cjk,requestedLatin,requestedCjk;private int sdfCount;
 GlyphAtlas(NativeBackend backend){this.backend=backend;configure(Theme.dark());}
 void configure(Theme theme){
  String a=theme.fontFamily==null?"":theme.fontFamily,b=theme.cjkFontFamily==null?"":theme.cjkFontFamily;
  if(a.equals(requestedLatin)&&b.equals(requestedCjk))return;requestedLatin=a;requestedCjk=b;
  latin=choose(a.isEmpty()?System.getProperty("liquidglass.font"):a,"Segoe UI Variable Text","Segoe UI","SF Pro Text","Inter","Helvetica Neue","Noto Sans","DejaVu Sans",Font.SANS_SERIF);
  cjk=choose(b.isEmpty()?System.getProperty("liquidglass.cjkFont"):b,"PingFang SC","Microsoft YaHei UI","Microsoft YaHei","Noto Sans CJK SC","WenQuanYi Micro Hei",Font.DIALOG);
 }
 private String choose(String requested,String... choices){if(requested!=null)for(String name:available)if(name.equalsIgnoreCase(requested.trim()))return name;for(String c:choices)if(available.contains(c))return c;return Font.DIALOG;}
 private Font font(String family,float pixels,int weight){String key=family+":"+pixels+":"+weight;Font f=fonts.get(key);if(f==null){Map<TextAttribute,Object> a=new HashMap<TextAttribute,Object>();a.put(TextAttribute.FAMILY,family);a.put(TextAttribute.SIZE,pixels);a.put(TextAttribute.WEIGHT,weight>=600?TextAttribute.WEIGHT_SEMIBOLD:weight>=500?TextAttribute.WEIGHT_MEDIUM:TextAttribute.WEIGHT_REGULAR);f=new Font(a);fonts.put(key,f);}return f;}
 Glyph get(int cp,float size,int weight,float dpi,boolean sdf,boolean antialias){
  float px=sdf?64f:Math.max(4,Math.min(256,Math.round(size*dpi*4)/4f));
  String family=cp>=0x2e80?cjk:latin;
  String key=family+":"+cp+":"+px+":"+weight+":"+sdf+":"+(sdf||antialias);
  Glyph cached=glyphs.get(key);if(cached!=null)return cached;
  if(glyphs.size()>=18000)throw new IllegalStateException("Glyph cache exceeds 18,000 entries; avoid unbounded runtime font/size changes");
  Font f=font(family,px,weight);if(!f.canDisplay(cp)){Font other=font(cp>=0x2e80?latin:cjk,px,weight);f=other.canDisplay(cp)?other:font(Font.DIALOG,px,weight);}
  String text=new String(Character.toChars(cp));GlyphVector gv=f.createGlyphVector(frc,text);Rectangle bounds=gv.getPixelBounds(frc,0,0);
  int pad=sdf?10:2,width=Math.max(1,bounds.width)+pad*2,height=Math.max(1,bounds.height)+pad*2;
  if(width+2>=SIZE||height+2>=SIZE)throw new IllegalStateException("Glyph exceeds atlas page");
  Page page=pages.isEmpty()?newPage():pages.get(pages.size()-1);
  if(page.x+width>=SIZE){page.x=1;page.y+=page.row+1;page.row=0;}if(page.y+height>=SIZE)page=newPage();
  BufferedImage image=new BufferedImage(width,height,BufferedImage.TYPE_INT_ARGB);Graphics2D g=image.createGraphics();
  g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,sdf||antialias?RenderingHints.VALUE_TEXT_ANTIALIAS_ON:RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
  g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,RenderingHints.VALUE_FRACTIONALMETRICS_ON);g.setColor(Color.WHITE);g.drawGlyphVector(gv,pad-bounds.x,pad-bounds.y);g.dispose();
  float[] alpha=new float[width*height];for(int y=0;y<height;y++)for(int x=0;x<width;x++)alpha[y*width+x]=(image.getRGB(x,y)>>>24)/255f;
  byte[] distance=sdf?SignedDistanceField.encode(alpha,width,height,8):null;
  ByteBuffer data=ByteBuffer.allocateDirect(width*height*4).order(ByteOrder.nativeOrder());
  for(int i=0;i<alpha.length;i++){byte d=distance==null?(byte)255:distance[i];data.put(d).put(d).put(d).put((byte)Math.round(alpha[i]*255));}
  data.flip();backend.upload(page.texture,page.x,page.y,width,height,data);
  Glyph glyph=new Glyph();glyph.texture=page.texture;glyph.x=page.x;glyph.y=page.y;glyph.w=width;glyph.h=height;glyph.emPixels=px;
  glyph.offsetXEm=(bounds.x-pad)/px;glyph.offsetYEm=(bounds.y-pad)/px;
  glyph.advanceEm=(float)gv.getGlyphPosition(gv.getNumGlyphs()).getX()/px;glyph.sdf=sdf;glyph.range=sdf?8:0;
  glyphs.put(key,glyph);if(sdf)sdfCount++;page.x+=width+1;page.row=Math.max(page.row,height);return glyph;
 }
 private Page newPage(){if(pages.size()>=12)throw new IllegalStateException("Glyph atlas exceeds 12 pages");Page p=new Page(backend.texture(SIZE,SIZE));pages.add(p);return p;}
 int size(){return glyphs.size();}int sdfCount(){return sdfCount;}
 String family(){return latin+" / "+cjk+" (native-DPI coverage + scalar SDF)";}
 @Override public void close(){for(Page p:pages)backend.deleteTexture(p.texture);pages.clear();glyphs.clear();fonts.clear();}
}

import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.nio.file.*;
import java.util.*;

class Atelier {
 static int dye(int rgb,int value) {
   int out=0;
   for(int shift=0;shift<24;shift+=8) out|=Math.clamp((rgb>>shift&255)+value,0,255)<<shift;
   return out;
 }
 public static void main(String[] args) throws Exception {
   var pigments=Files.readAllLines(Path.of("palette.tsv"));
   for(int formal=0;formal<=1;formal++){
    var cloth=new BufferedImage(512,512,BufferedImage.TYPE_INT_RGB);
    var random=new Random(21251);
    for(int id=0;id<pigments.size();id++){
      String[] p=pigments.get(id).split("\\s+");
      int base=Integer.parseInt(p[formal+1],16);
      for(int y=0;y<32;y++)for(int x=0;x<64;x++){
       int z=random.nextInt(-3,4);
       int d=switch (p[3]) {
        case "silk"->(int)(4*Math.sin(x*1.6)+6*Math.cos(.53*x))+z-((y%9==0&&x%3==0)?5:0);
        case "hair"->(int)(7*Math.sin(x*1.7)+10*Math.sin(x*.55)+7*Math.cos(y*.55))+z;
        case "leather"->z*2+((x*2+y)%7==0?6:0);
        case "wood"->(int)(7*Math.sin(y*2+.24*x)+4*Math.cos(x*.5+y*.3))+z;
        case "gem"->(int)(14*Math.sin(x*1.55-y*.7))+z*2;
        case "damask"->z+((Math.abs(x%8-4)+Math.abs(y%8-4)==3)?13:-2);
        case "lace"->z+((x+y)%5==0||(x-y)%5==0?13:-5);
        default->z;
       };
       cloth.setRGB((id%8)*64+x,(id/8)*32+y,dye(base,d));
      }
    }
    ImageIO.write(cloth,"png",Path.of("resources/assets/villagemind/textures/entity/elyon/"+(formal==1?"gala":"vesper")+".png").toFile());
   }
 }
}

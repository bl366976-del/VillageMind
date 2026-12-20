import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;

/** Original 128 px atlas. All coordinates follow the box UVs in ResidentModel. */
class Wardrobe {
  private static BufferedImage image;
  private static final int LEATHER = 0x6d3929, BRASS = 0xffc65c, LINEN = 0xf4dfbc, INK = 0x322634;

  private static int tint(int c, int delta) {
    int result = 0;
    for (int shift = 0; shift <= 16; shift += 8)
      result |= Math.clamp(((c >> shift) & 255) + delta, 0, 255) << shift;
    return result;
  }

  private static void pixel(int x, int y, int color) {
    image.setRGB(x, y, 0xff000000 | color);
  }

  private static void rect(int x, int y, int w, int h, int color) {
    for (int j = 0; j < h; j++) for (int i = 0; i < w; i++) pixel(x + i, y + j, color);
  }

  private static void woven(int x, int y, int w, int h, int color) {
    for (int j = 0; j < h; j++)
      for (int i = 0; i < w; i++)
        pixel(x + i, y + j, tint(color, Math.floorMod(i * 57 + j * 71 + i * j * 13, 18) - 9));
  }

  private static void box(int u, int v, int w, int h, int d, int color) {
    woven(u + d, v, 2 * w, d, tint(color, 13));
    woven(u, v + d, 2 * (w + d), h, color);
    woven(u, v + d, d, h, tint(color, -12));
    woven(u + w + d, v + d, d, h, tint(color, -12));
  }

  private record Face(int skin, int hair, int iris, String bangs, boolean beard) {}

  private static final Face[] FACES = {
    new Face(0xeda071, 0x75362a, 0x32856b, "33221124", false),
    new Face(0x985539, 0x302534, 0xbd7939, "23322332", true),
    new Face(0xf8bc90, 0xb2532b, 0x37769c, "52112325", false),
    new Face(0xbd7750, 0x35222a, 0x40957b, "31223214", false),
    new Face(0xe5a379, 0xb6b3b7, 0x5583a2, "32111123", true),
    new Face(0x884830, 0x47302e, 0x77aa6b, "42232124", false),
    new Face(0xf3b67f, 0xc68534, 0x448c87, "43222124", false),
    new Face(0xb46a47, 0x552e28, 0x5790ae, "22211233", true)
  };

  private static void portrait(int i) {
    Face f = FACES[i];
    int u = i % 4 * 32, v = i / 4 * 40;
    int x = u + 8, y = v + 8;
    int hair = f.hair, skin = f.skin;
    box(u, v, 8, 8, 8, hair);
    woven(x, y, 8, 8, skin);
    for (int side : new int[] {u, u + 16}) {
      woven(side, y + 5, 8, 3, tint(skin, -16));
      int ear = side == u ? side + 4 : side + 2;
      rect(ear, y + 4, 2, 2, tint(skin, 8));
      pixel(ear, y + 5, tint(skin, -30));
      if ((i & 1) == 0) pixel(ear, y + 6, BRASS);
    }
    for (int k = 0; k < 8; k++) {
      int height = f.bangs.charAt(k) - '0';
      rect(x + k, y, 1, height, tint(hair, 5 * k % 16));
      if (height < 4) pixel(x + k, y + height, tint(skin, -20));
    }
    for (int eye : new int[] {1, 5}) {
      rect(x + eye, y + 3, 2, 1, tint(hair, -25));
      rect(x + eye, y + 4, 2, 2, 0xfff1d9);
      int col = x + (eye == 1 ? 2 : 5);
      pixel(col, y + 4, 0x27222a);
      pixel(col, y + 5, f.iris);
    }
    rect(x, y + 6, 8, 1, tint(skin, -7));
    pixel(x + 1, y + 6, tint(skin, -24));
    pixel(x + 6, y + 6, tint(skin, -24));
    if (f.beard) {
      woven(x, y + 6, 8, 2, tint(hair, 10));
      for (int k : new int[] {0, 7}) rect(x + k, y + 4, 1, 2, hair);
    }
    rect(x + 3, y + 6, 2, 1, f.beard ? INK : tint(skin, -57));
    // Outer locks have transparent gaps so the brows and lids remain legible.
    woven(u + 8, v + 16, 8, 8, tint(hair, 15));
    woven(u, v + 24, 8, 3, hair);
    woven(u + 16, v + 24, 16, 3, hair);
    for (int k = 0; k < 8; k++) {
      int h = f.bangs.charAt(k) - '0';
      rect(x + k, v + 24, 1, h, tint(hair, k % 3 * 8 - 5));
      pixel(x + k, v + 24 + (k % 2), tint(hair, 22));
      int length = i == 2 || i == 5 ? 8 : 4 + k % 3;
      rect(u + 24 + k, v + 24, 1, length, tint(hair, k % 3 * 7));
    }
    if (i == 2 || i == 5) {
      rect(u, v + 26, 4, 6, hair);
      rect(u + 20, v + 26, 4, 6, hair);
    }
    box(u, v + 32, 6, 2, 1, skin);
    for (int col : new int[] {1, 5}) rect(u + col, v + 34, 2, 1, tint(hair, -27));
    box(u + 14, v + 32, 2, 1, 1, tint(skin, -19));
    box(u + 20, v + 32, 2, 1, 1, 0x753536);
    pixel(u + 21, v + 33, 0xe58972);
  }

  private record Suit(String job, int jacket, int sleeves, int trim, int pants, boolean apron) {}

  private static final Suit[] SUITS = {
    new Suit("none", 0x227d7c, 0xe2be88, 0xf49c40, 0x344256, false),
    new Suit("nitwit", 0x7caa4a, 0xffdb87, 0xb5db64, 0x453849, false),
    new Suit("farmer", 0x42754b, 0xffda86, 0xe65b30, 0x374f59, true),
    new Suit("fisherman", 0x325f87, 0xaccdca, 0xf3a83e, 0x263748, false),
    new Suit("fletcher", 0x326859, 0x669665, 0xefb965, 0x453b3d, false),
    new Suit("shepherd", 0x955c4e, 0xe9cc9e, 0x97d4c0, 0x43394b, false),
    new Suit("mason", 0x93614c, 0x9cb0bb, 0xd7a169, 0x3d414b, true),
    new Suit("leatherworker", 0x875032, 0xd29851, 0x58b2a1, 0x553634, true),
    new Suit("butcher", 0x994140, 0xe4cdb3, 0xb63242, 0x4a3c47, true),
    new Suit("toolsmith", 0x395569, 0x80b6bb, 0xfa8b40, 0x2d3343, true),
    new Suit("weaponsmith", 0x573844, 0x878397, 0xe75038, 0x313046, true),
    new Suit("armorer", 0x35465a, 0xa0c0c3, 0xf2b942, 0x303045, true),
    new Suit("cartographer", 0x287a8e, 0xefd59e, 0x5bd2d3, 0x403b4c, false),
    new Suit("librarian", 0x823d53, 0xefd8ae, 0x4ec2b0, 0x3c3047, false),
    new Suit("cleric", 0x643f84, 0xaa77bb, 0xfacc61, 0x3c2b54, false)
  };

  private static void clothes(Suit s) {
    int trim = s.trim;
    box(0, 80, 8, 12, 4, s.jacket);
    rect(7, 84, 2, 5, LINEN);
    for (int j = 0; j < 8; j++) {
      pixel(5 + j / 3, 84 + j, tint(s.jacket, -31));
      pixel(10 - j / 3, 84 + j, tint(s.jacket, 23));
    }
    if (s.apron) {
      int bib = s.job.equals("butcher") ? LINEN : s.job.equals("farmer") ? 0x385977 : 0x704336;
      for (int i : new int[] {5, 10}) {
        rect(i, 84, 1, 6, LEATHER);
        pixel(i, 87, BRASS);
      }
      woven(5, 88, 6, 8, bib);
      rect(6, 89, 4, 2, tint(bib, -18));
      pixel(6, 89, BRASS);
      pixel(9, 89, BRASS);
    } else {
      for (int j = 0; j < 8; j++) pixel(11 - j, 85 + j, LEATHER);
      rect(5, 89, 2, 2, trim);
      pixel(6, 89, BRASS);
    }
    rect(0, 92, 24, 2, LEATHER);
    rect(7, 92, 2, 2, BRASS);
    pixel(8, 93, 0x935822);
    for (int u : new int[] {24, 40}) {
      box(u, 80, 4, 12, 4, s.sleeves);
      woven(u, 84, 16, 3, tint(s.jacket, 7));
      rect(u, 87, 16, 1, trim);
      woven(u, 92, 16, 4, tint(LEATHER, -12));
      rect(u, 92, 16, 1, BRASS);
      rect(u + 5, 94, 2, 1, tint(LEATHER, 10));
      rect(u + 4, 80, 4, 4, s.jacket);
      rect(u + 8, 80, 4, 4, LEATHER);
    }
    for (int u : new int[] {56, 72}) {
      box(u, 80, 4, 12, 4, s.pants);
      woven(u, 91, 16, 4, LEATHER);
      rect(u, 91, 16, 1, tint(LEATHER, 29));
      rect(u, 95, 16, 1, INK);
      pixel(u + 5, 92, BRASS);
      rect(u + 8, 80, 4, 4, INK);
      rect(u + 4, 88, 4, 2, tint(s.pants, 13));
      int seam = u == 56 ? 7 : 4;
      rect(u + seam, 84, 1, 7, tint(s.pants, -12));
      rect(u + seam, 91, 1, 4, tint(LEATHER, -23));
    }
    int straw = s.job.equals("fisherman") ? 0x397899 : 0xd9943c;
    box(0, 96, 12, 1, 12, straw);
    for (int i = 0; i < 48; i += 2) pixel(i, 108, tint(straw, 30));
    box(0, 109, 9, 2, 9, tint(straw, 16));
    rect(0, 119, 36, 1, trim);
    // Fine spectacle frame. Only the front pixels are opaque.
    int metal = s.job.equals("librarian") ? 0x583841 : BRASS;
    for (int x : new int[] {50, 58}) {
      rect(x, 121, 6, 1, metal);
      rect(x + 1, 126, 4, 1, metal);
      rect(x, 122, 1, 4, metal);
      rect(x + 5, 122, 1, 4, metal);
      pixel(x + 1, 122, 0xfffcec);
    }
    rect(56, 123, 2, 1, metal);
    pixel(49, 122, metal);
    pixel(64, 122, metal);
    box(48, 101, 9, 2, 1, LEATHER);
    for (int x : new int[] {50, 54}) {
      rect(x, 102, 3, 2, BRASS);
      rect(x + 1, 102, 1, 2, 0x55bfc4);
      pixel(x + 1, 102, 0xbdf9f3);
    }
    box(48, 106, 8, 2, 5, trim);
    rect(48, 112, 26, 1, tint(trim, -22));
    box(70, 96, 3, 3, 1, 0x985333);
    pixel(72, 98, BRASS);
    box(80, 96, 6, 7, 2, 0x87442d);
    rect(90, 98, 6, 2, 0xb76d3d);
    rect(92, 99, 2, 2, BRASS);
    rect(91, 102, 4, 2, 0x6c392d);
  }

  public static void main(String[] args) throws Exception {
    var dir = Path.of("src/main/resources/assets/villagemind/textures/entity/resident");
    Files.createDirectories(dir);
    for (var s : SUITS) {
      image = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
      for (int i = 0; i < FACES.length; i++) portrait(i);
      clothes(s);
      ImageIO.write(image, "png", dir.resolve(s.job + ".png").toFile());
    }
  }
}

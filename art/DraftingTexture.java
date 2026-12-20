import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

class DraftingTexture {
  static final String symbols = "0123456789abcdef";
  static final int[] palette = {
    0x261e27, 0x422932, 0x643634, 0x874534, 0xa95c38, 0xc47743, 0xe5984f, 0xffcc78, 0x243041,
    0x415262, 0x708493, 0xa3b6b9, 0xe2e7d2, 0x133a62, 0x1d668b, 0x7cdbef
  };

  static void save(String name, String... rows) throws Exception {
    var im = new BufferedImage(16, 16, BufferedImage.TYPE_INT_RGB);
    for (int y = 0; y < 16; y++) {
      if (rows[y].length() != 16) throw new Exception(rows[y]);
      for (int x = 0; x < 16; x++) im.setRGB(x, y, palette[symbols.indexOf(rows[y].charAt(x))]);
    }
    var file =
        new File(
            "src/main/resources/assets/villagemind/textures/block/drafting_table_" + name + ".png");
    file.getParentFile().mkdirs();
    ImageIO.write(im, "png", file);
  }

  public static void main(String... args) throws Exception {
    save(
        "side",
        "2776766767776672",
        "7654555655454547",
        "3211111111111123",
        "161dddddddddd161",
        "151deee77eeed151",
        "141ddee66eedd141",
        "1351111111111531",
        "1753634453463571",
        "1642454454542461",
        "1641111111111461",
        "1543554544553451",
        "1542444343442451",
        "1432111111112341",
        "3d3dddddddddd3d3",
        "2745556555655472",
        "1132222222222311");
    save(
        "top",
        "1776766776767771",
        "7554535443544557",
        "65bbbbbbbbbb8236",
        "64ceeeeeeeec8276",
        "54ceffffffec8175",
        "64cefdeedfeca167",
        "54cefefeffec8156",
        "64cefffeefeca146",
        "54ceeeeddfec8146",
        "64cefffeffec8137",
        "54cefdefefec8126",
        "64ceeeeeeeec8116",
        "65bccccccccb8356",
        "7443334433344347",
        "6557775757577556",
        "1776677676767671");
    save(
        "bottom",
        "1111111111111111",
        "1654213334312561",
        "1543213443312451",
        "1543233443332451",
        "1443543333453441",
        "1542145334532451",
        "1542114545312451",
        "1542113443212451",
        "1542113443212451",
        "1542114545312451",
        "1542145334532451",
        "1443543333453441",
        "1543233443332451",
        "1543213443312451",
        "1654213334312561",
        "1111111111111111");
  }
}

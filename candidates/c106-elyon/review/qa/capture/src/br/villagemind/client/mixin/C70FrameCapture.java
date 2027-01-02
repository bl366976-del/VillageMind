package br.villagemind.client.mixin;
import br.villagemind.client.ClientSolarDemo;
import net.minecraft.client.Screenshot;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.nio.file.*;
import java.nio.channels.FileChannel;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/** Real GPU framebuffer only; PNG compression off render thread, bounded native image queue. */
@Mixin(GameRenderer.class)
public class C70FrameCapture {
 private static final AtomicInteger pending=new AtomicInteger();
 private static final AtomicBoolean reference=new AtomicBoolean();
 private static final ExecutorService enc=Executors.newFixedThreadPool(2,r->{Thread t=new Thread(r,"C70-frame-encoder");t.setDaemon(true);return t;});
 private static long last;
 @Inject(method="render",at=@At("TAIL"))
 private void capture(CallbackInfo ci){
  if(!ClientSolarDemo.capture)return;
  long stamp=System.nanoTime();
  if(stamp-last<0L||pending.get()>=10)return;
  last=stamp;pending.incrementAndGet();
  try {
   Screenshot.takeScreenshot(((GameRenderer)(Object)this).mainRenderTarget(),img->{
    try{enc.submit(()->{try(img){
          Path dir=Path.of(System.getProperty("vm.capture.dir"));
          if(Boolean.getBoolean("vm.capture.raw")){
            Path path=dir.resolve(String.format("%019d.%dx%d.rgba.z",stamp,img.getWidth(),img.getHeight()));
            var compressor=new java.util.zip.Deflater(1);
            try(var dst=Files.newOutputStream(path,StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE);
                var file=new java.util.zip.DeflaterOutputStream(dst,compressor,65536)){
              var bytes=img.getPixelBytes().duplicate();bytes.position(0);
              byte[] buffer=new byte[65536];
              while(bytes.hasRemaining()){int count=Math.min(buffer.length,bytes.remaining());bytes.get(buffer,0,count);file.write(buffer,0,count);}
            }finally{compressor.end();}
            if(reference.compareAndSet(false,true))img.writeToFile(dir.resolve(String.format("%019d.reference.png",stamp)));
          }else img.writeToFile(dir.resolve(String.format("%019d.png",stamp)));
        }
        catch(Throwable e){System.err.println("C70_CAPTURE_ERROR "+e);}finally{pending.decrementAndGet();}});}
    catch(Throwable e){img.close();pending.decrementAndGet();System.err.println("C70_CAPTURE_ERROR "+e);}
   });
  }catch(Throwable e){pending.decrementAndGet();System.err.println("C70_CAPTURE_ERROR "+e);}
 }
}

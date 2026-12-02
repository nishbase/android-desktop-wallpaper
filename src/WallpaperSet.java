// SPDX-License-Identifier: Apache-2.0
import java.io.*;
import java.lang.reflect.*;
import java.util.*;

public class WallpaperSet {
    public static void main(String[] args) {
        try {
            run(args);
        } catch (InvocationTargetException e) {
            e.getCause().printStackTrace(System.err);
            System.exit(1);
        } catch (Throwable e) {
            e.printStackTrace(System.err);
            System.exit(1);
        }
    }

    static void run(String[] args) throws Exception {
        if (args.length != 2) throw new IllegalArgumentException("Expected phone and desktop image paths");
        byte[] image = compose(args[0], args[1]);
        Class<?> sm = Class.forName("android.os.ServiceManager");
        Class<?> ib = Class.forName("android.os.IBinder");
        Class<?> wm = Class.forName("android.app.IWallpaperManager");
        Class<?> stub = Class.forName("android.app.IWallpaperManager$Stub");
        Class<?> callback = Class.forName("android.app.IWallpaperManagerCallback");
        Class<?> bundle = Class.forName("android.os.Bundle");
        Class<?> pfd = Class.forName("android.os.ParcelFileDescriptor");
        Class<?> rect = Class.forName("android.graphics.Rect");
        Class<?> point = Class.forName("android.graphics.Point");
        Class<?> desc = Class.forName("android.app.wallpaper.WallpaperDescription");
        Class<?> builderClass = Class.forName("android.app.wallpaper.WallpaperDescription$Builder");
        Object binder = sm.getMethod("getService", String.class).invoke(null, "wallpaper");
        Object service = stub.getMethod("asInterface", ib).invoke(null, binder);
        Constructor<?> r = rect.getConstructor(int.class, int.class, int.class, int.class);
        Constructor<?> p = point.getConstructor(int.class, int.class);
        Map<Object, Object> crops = new LinkedHashMap<>();
        crops.put(p.newInstance(1080, 2410), r.newInstance(0, 0, 1080, 2410));
        crops.put(p.newInstance(1920, 1080), r.newInstance(1080, 0, 3490, 1080));
        Object builder = builderClass.getConstructor().newInstance();
        builderClass.getMethod("setCropHints", Map.class).invoke(builder, crops);
        Object description = builderClass.getMethod("build").invoke(builder);
        System.out.println("Description built: " + crops);
        Object extras = bundle.getConstructor().newInstance();
        Method set = wm.getMethod("setWallpaper", String.class, String.class,
            desc, boolean.class, bundle, int.class, callback, int.class);
        System.out.println("API resolved");
        try (InputStream in = new ByteArrayInputStream(image)) {
            Object fd = set.invoke(service, null, "com.android.shell", description,
                false, extras, 1, null, 0);
            if (fd == null) throw new IllegalStateException("Wallpaper request rejected");
            System.out.println("File descriptor obtained");
            Class<?> stream = Class.forName("android.os.ParcelFileDescriptor$AutoCloseOutputStream");
            try (OutputStream out = (OutputStream) stream.getConstructor(pfd).newInstance(fd)) {
                byte[] buffer = new byte[65536];
                int n;
                while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
            }
        }
        System.out.println("Wallpaper data written");
        System.out.println("Result: " + extras);
    }
    static byte[] compose(String phone, String desktop) throws Exception {
        Class<?> bitmap = Class.forName("android.graphics.Bitmap");
        Class<?> config = Class.forName("android.graphics.Bitmap$Config");
        Class<?> canvas = Class.forName("android.graphics.Canvas");
        Class<?> paint = Class.forName("android.graphics.Paint");
        Class<?> rect = Class.forName("android.graphics.Rect");
        Class<?> rectf = Class.forName("android.graphics.RectF");
        Class<?> factory = Class.forName("android.graphics.BitmapFactory");
        Object target = bitmap.getMethod("createBitmap", int.class, int.class, config)
            .invoke(null, 3490, 2410, config.getField("ARGB_8888").get(null));
        Object c = canvas.getConstructor(bitmap).newInstance(target);
        canvas.getMethod("drawColor", int.class).invoke(c, 0xff000000);
        Object brush = paint.getConstructor(int.class).newInstance(3);
        String[] paths = {phone, desktop};
        int[] xs = {0, 1080}, widths = {1080, 2410}, heights = {2410, 1355};
        for (int i = 0; i < paths.length; i++) {
            Object src = factory.getMethod("decodeFile", String.class).invoke(null, paths[i]);
            if (src == null) throw new IOException("Cannot decode image: " + paths[i]);
            try {
                int w = (Integer) bitmap.getMethod("getWidth").invoke(src);
                int h = (Integer) bitmap.getMethod("getHeight").invoke(src);
                double scale = Math.max((double) widths[i]/w, (double) heights[i]/h);
                int sw = Math.max(1, Math.min(w, (int)Math.round(widths[i]/scale)));
                int sh = Math.max(1, Math.min(h, (int)Math.round(heights[i]/scale)));
                int left = (w-sw)/2, top = (h-sh)/2;
                Object source = rect.getConstructor(int.class,int.class,int.class,int.class)
                    .newInstance(left,top,left+sw,top+sh);
                Object dest = rectf.getConstructor(float.class,float.class,float.class,float.class)
                    .newInstance((float)xs[i],0f,(float)(xs[i]+widths[i]),(float)heights[i]);
                canvas.getMethod("drawBitmap",bitmap,rect,rectf,paint).invoke(c,src,source,dest,brush);
            } finally { bitmap.getMethod("recycle").invoke(src); }
        }
        Class<?> format = Class.forName("android.graphics.Bitmap$CompressFormat");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            if (!(Boolean) bitmap.getMethod("compress",format,int.class,OutputStream.class)
                .invoke(target,format.getField("PNG").get(null),100,out))
                throw new IOException("Cannot encode wallpaper");
            return out.toByteArray();
        } finally { bitmap.getMethod("recycle").invoke(target); }
    }
}

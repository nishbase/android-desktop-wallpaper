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
        if (args.length != 6 && args.length != 7) throw new IllegalArgumentException("Expected image paths and four dimensions");
        String mode = args.length == 7 ? args[6] : "legacy";
        if (!Arrays.asList("legacy", "diagnose", "full-crop", "compensate").contains(mode)) throw new IllegalArgumentException("Unknown mode: " + mode);
        int pw = Integer.parseInt(args[2]), ph = Integer.parseInt(args[3]);
        int dw = Integer.parseInt(args[4]), dh = Integer.parseInt(args[5]);
        if (pw < 1 || ph <= pw || dh < 1 || dw <= dh || Math.max(Math.max(pw,ph),Math.max(dw,dh)) > 8192)
            throw new IllegalArgumentException("Expected portrait phone and landscape desktop dimensions up to 8192");
        int lw = Math.max(ph,dw);
        int lh = Math.max(dh, (int)((long)lw*dh/dw));
        int cw = pw+lw, ch = Math.max(ph,lh);
        if ((long)cw*ch > 32000000L) throw new IllegalArgumentException("Composite exceeds 32 megapixels");
        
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
        crops.put(p.newInstance(pw, ph), r.newInstance(0, 0, pw, ph));
        crops.put(p.newInstance(dw, dh), r.newInstance(pw, 0, cw, mode.equals("full-crop") ? lh : dh));
        System.out.println("Composite: " + cw + "x" + ch + "; crops: " + crops);
        if (mode.equals("diagnose")) {
            for (Method method : wm.getMethods()) {
                if (method.getName().toLowerCase(Locale.ROOT).contains("crop")) System.out.println("Binder: " + method);
            }
            for (Method method : Class.forName("android.app.WallpaperManager").getMethods()) {
                if (method.getName().toLowerCase(Locale.ROOT).contains("crop")) System.out.println("Framework: " + method);
            }
            try {
                Class<?> resources = Class.forName("android.content.res.Resources");
                Object res = resources.getMethod("getSystem").invoke(null);
                for (String name : Arrays.asList("config_wallpaperMinScale", "config_wallpaperMaxScale")) {
                    int id = (Integer) resources.getMethod("getIdentifier", String.class, String.class, String.class)
                        .invoke(res, name, "dimen", "android");
                    if (id != 0) System.out.println(name + ": " + resources.getMethod("getFloat", int.class).invoke(res, id));
                    else System.out.println(name + ": unavailable");
                }
            } catch (ReflectiveOperationException e) {
                System.out.println("Scale resource query failed: " + e);
            }
            Object sizes = Arrays.asList(p.newInstance(pw, ph), p.newInstance(dw, dh));
            Object bitmapSize = p.newInstance(cw, ch);
            Method predict = wm.getMethod("getFutureBitmapCrops", point, List.class, int[].class, List.class);
            for (String variant : Arrays.asList("legacy", "full-crop")) {
                List<Object> hints = Arrays.asList(r.newInstance(0, 0, pw, ph),
                    r.newInstance(pw, 0, cw, variant.equals("legacy") ? dh : lh));
                try {
                    Object predicted = predict.invoke(service, bitmapSize, sizes, new int[]{0, 1}, hints);
                    System.out.println("Predicted " + variant + ": " + predicted);
                } catch (InvocationTargetException e) {
                    System.out.println("Prediction failed (" + variant + "): " + e.getCause());
                }
            }
            try {
                Object current = wm.getMethod("getCurrentBitmapCrops", int.class, int.class).invoke(service, 1, 0);
                System.out.println("Current crop bundle: " + current);
                if (current != null) {
                    for (Object key : (Set<?>) bundle.getMethod("keySet").invoke(current)) {
                        Object value = bundle.getMethod("get", String.class).invoke(current, key);
                        System.out.println("Current crop " + key + ": " + value);
                    }
                }
            } catch (InvocationTargetException e) {
                System.out.println("Current crop query failed: " + e.getCause());
            }
            return;
        }
        byte[] image = compose(args[0], args[1], pw, ph, lw, lh, cw, ch, mode.equals("compensate") ? 1.1 : 1.0);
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
    static byte[] compose(String phone, String desktop, int pw, int ph, int lw, int lh, int cw, int ch, double desktopZoom) throws Exception {
        Class<?> bitmap = Class.forName("android.graphics.Bitmap");
        Class<?> config = Class.forName("android.graphics.Bitmap$Config");
        Class<?> canvas = Class.forName("android.graphics.Canvas");
        Class<?> paint = Class.forName("android.graphics.Paint");
        Class<?> rect = Class.forName("android.graphics.Rect");
        Class<?> rectf = Class.forName("android.graphics.RectF");
        Class<?> factory = Class.forName("android.graphics.BitmapFactory");
        Object target = bitmap.getMethod("createBitmap", int.class, int.class, config)
            .invoke(null, cw, ch, config.getField("ARGB_8888").get(null));
        Object c = canvas.getConstructor(bitmap).newInstance(target);
        canvas.getMethod("drawColor", int.class).invoke(c, 0xff000000);
        Object brush = paint.getConstructor(int.class).newInstance(3);
        String[] paths = {phone, desktop};
        int[] xs = {0, pw}, widths = {pw, lw}, heights = {ph, lh};
        for (int i = 0; i < paths.length; i++) {
            Class<?> options = Class.forName("android.graphics.BitmapFactory$Options");
            Object opts = options.getConstructor().newInstance();
            options.getField("inJustDecodeBounds").setBoolean(opts, true);
            Method decode = factory.getMethod("decodeFile", String.class, options);
            decode.invoke(null, paths[i], opts);
            int iw = options.getField("outWidth").getInt(opts);
            int ih = options.getField("outHeight").getInt(opts);
            if (iw <= 0 || ih <= 0) throw new IOException("Invalid image: " + paths[i]);
            int sample = 1;
            while (Math.max(iw, ih) / sample > 8192 ||
                   ((long)iw / sample) * ((long)ih / sample) > 16000000L) sample *= 2;
            options.getField("inJustDecodeBounds").setBoolean(opts, false);
            options.getField("inSampleSize").setInt(opts, sample);
            Object src = decode.invoke(null, paths[i], opts);
            if (src == null) throw new IOException("Cannot decode image: " + paths[i]);
            src = orient(src, paths[i], bitmap);
            try {
                int w = (Integer) bitmap.getMethod("getWidth").invoke(src);
                int h = (Integer) bitmap.getMethod("getHeight").invoke(src);
                double scale = Math.max((double) widths[i]/w, (double) heights[i]/h);
                int sw = Math.max(1, Math.min(w, (int)Math.round(widths[i]/scale)));
                int sh = Math.max(1, Math.min(h, (int)Math.round(heights[i]/scale)));
                int left = (w-sw)/2, top = (h-sh)/2;
                Object source = rect.getConstructor(int.class,int.class,int.class,int.class)
                    .newInstance(left,top,left+sw,top+sh);
                float insetX = i == 1 ? (float)(widths[i] * (1 - 1 / desktopZoom) / 2) : 0f;
                float insetY = i == 1 ? (float)(heights[i] * (1 - 1 / desktopZoom) / 2) : 0f;
                Object dest = rectf.getConstructor(float.class,float.class,float.class,float.class)
                    .newInstance(xs[i]+insetX,insetY,xs[i]+widths[i]-insetX,heights[i]-insetY);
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
    static Object orient(Object src, String path, Class<?> bitmap) throws Exception {
        Class<?> exif = Class.forName("android.media.ExifInterface");
        Object metadata;
        try (InputStream input = new BufferedInputStream(new FileInputStream(path))) {
            metadata = exif.getConstructor(InputStream.class).newInstance(input);
        }
        catch (InvocationTargetException e) {
            if (e.getCause() instanceof IOException) return src;
            throw e;
        }
        int orientation = (Integer) exif.getMethod("getAttributeInt", String.class, int.class)
            .invoke(metadata, "Orientation", 1);
        if (orientation < 2 || orientation > 8) return src;
        Class<?> matrix = Class.forName("android.graphics.Matrix");
        Object m = matrix.getConstructor().newInstance();
        float[][] values = {
            {-1,0,0,0,1,0,0,0,1}, {-1,0,0,0,-1,0,0,0,1},
            {1,0,0,0,-1,0,0,0,1}, {0,1,0,1,0,0,0,0,1},
            {0,-1,0,1,0,0,0,0,1}, {0,-1,0,-1,0,0,0,0,1},
            {0,1,0,-1,0,0,0,0,1}
        };
        matrix.getMethod("setValues", float[].class).invoke(m, (Object) values[orientation-2]);
        int w = (Integer) bitmap.getMethod("getWidth").invoke(src);
        int h = (Integer) bitmap.getMethod("getHeight").invoke(src);
        Object result = bitmap.getMethod("createBitmap", bitmap,int.class,int.class,int.class,int.class,matrix,boolean.class)
            .invoke(null,src,0,0,w,h,m,true);
        if (result != src) bitmap.getMethod("recycle").invoke(src);
        return result;
    }
}

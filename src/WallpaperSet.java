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
        try (InputStream in = new FileInputStream(args[0])) {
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
}

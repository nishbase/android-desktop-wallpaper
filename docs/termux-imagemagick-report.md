# Draft upstream report: ImageMagick fails to start on Android 17

Not yet submitted. Verify upstream duplicate issues before filing.

## Environment
- Pixel 11 Pro, Android 17 build CP4A.261105.040.D1
- Termux ImageMagick 7.1.2.25, libjxl 0.11.2-1

## Reproduction
Run `magick -version`.

## Actual result
The linker cannot locate symbol JxlResizableParallelRunner referenced by /system/lib64/libdng_sdk.so.

## Observations
- Android libdng_sdk.so requires libjxl.so and references JxlResizableParallelRunner@LIBJXL_PLATFORM.
- Termux libjxl_threads.so exports the function with JXL_0.
- The dependency listing resolves libjxl.so to Termux.
- Preloading libjxl_threads.so and clearing LD_LIBRARY_PATH and LD_PRELOAD did not resolve the issue.
- A reboot coinciding with a build change from CD1A.260905.001.B1 is a suspected trigger, not a confirmed cause.

Expected: ImageMagick starts normally.

The downstream wallpaper project removed ImageMagick as a dependency; this does not fix the upstream linker issue. No validated upstream workaround is known.

package com.zsd.lunarphonic.ai;

import java.nio.file.Path;
import java.util.List;

public class OrtNatives {
    public static void select(Path nativesRoot) {
        Path root = nativesRoot.toAbsolutePath();
        boolean cuda = loadCuda(root.resolve("cuda"));
        System.setProperty("onnxruntime.native.path", root.resolve(cuda ? "cuda" : "dml").toString());
    }

    private static boolean loadCuda(Path dir) {
        try {
            System.loadLibrary("nvcuda");
            for (String lib : List.of("cudart64_12", "cublasLt64_12", "cublas64_12", "cufft64_11", "cudnn64_9")) {
                System.load(dir.resolve(lib + ".dll").toString());
            }
            return true;
        } catch (UnsatisfiedLinkError e) {
            return false;
        }
    }
}
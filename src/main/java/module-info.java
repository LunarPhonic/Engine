module com.zsd.lunarphonic {
    requires com.microsoft.onnxruntime;
    requires jdk.crypto.ec;

    exports com.zsd.lunarphonic.ai;
    exports com.zsd.lunarphonic.format;
    exports com.zsd.lunarphonic.format.lab;
    exports com.zsd.lunarphonic.format.nnsvs;
}
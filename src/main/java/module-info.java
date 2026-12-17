module com.zsd.lunarphonic {
    requires com.microsoft.onnxruntime;
    requires jdk.crypto.ec;
    requires commons.math3;
    requires jlibrosa;
    requires java.desktop;

    exports jp.f_matano44.ja_world;

    exports com.zsd.lunarphonic.ai;
    exports com.zsd.lunarphonic.format;
    exports com.zsd.lunarphonic.format.lab;
    exports com.zsd.lunarphonic.format.nnsvs;
    exports com.zsd.lunarphonic.audio;
    exports com.zsd.lunarphonic.audio.dsp;
    exports com.zsd.lunarphonic.audio.dsp.processes;
    exports com.zsd.lunarphonic.linguistics;
}
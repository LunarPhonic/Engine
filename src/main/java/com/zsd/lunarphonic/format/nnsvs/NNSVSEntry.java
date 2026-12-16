package com.zsd.lunarphonic.format.nnsvs;

import com.zsd.lunarphonic.format.lab.Lab;

public class NNSVSEntry {
    public double[] wav;
    public Lab lab;

    public NNSVSEntry(double[] wav, Lab lab) {
        this.wav = wav;
        this.lab = lab;
    }
}

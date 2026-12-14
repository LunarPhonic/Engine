package com.zsd.lunarphonic.format.nnsvs;

import com.zsd.lunarphonic.devkit.format.lab.Lab;

public class NNSVSEntry {
    public String wav;
    public Lab lab;

    public NNSVSEntry(String wav, Lab lab) {
        this.wav = wav;
        this.lab = lab;
    }
}

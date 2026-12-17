package com.zsd.lunarphonic.format.nnsvs;

import com.zsd.lunarphonic.audio.Audio;
import com.zsd.lunarphonic.format.FormatUtils;
import com.zsd.lunarphonic.format.lab.LabWriter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class NNSVSWriter {
    public static void writeNNSVS(Path path, NNSVS nnsvs) throws IOException {
        Path wavPath = path.resolve("wav");
        Path labPath = path.resolve("lab");
        FormatUtils.makrDir(path);
        FormatUtils.makrDir(wavPath);
        FormatUtils.makrDir(labPath);

        for (Map.Entry<String, NNSVSEntry> entry : nnsvs.entrySet()) {
            Audio.writeWav(wavPath.resolve(entry.getKey() + ".wav").toFile(), entry.getValue().wav);
            LabWriter.writeLab(labPath.resolve(entry.getKey() + ".lab"), entry.getValue().lab);
        }
    }
}

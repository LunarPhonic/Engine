package com.zsd.lunarphonic.format.nnsvs;

import com.zsd.lunarphonic.audio.Audio;
import com.zsd.lunarphonic.format.FormatUtils;
import com.zsd.lunarphonic.format.lab.LabReader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class NNSVSReader {
    public static NNSVS readNNSVS(String path) {
        return readNNSVS(Path.of(path));
    }

    public static NNSVS readNNSVS(Path path) {
        NNSVS finalNNSVS = new NNSVS();
        try {
            if (Files.exists(path)) {
                List<String> items = FormatUtils.readPath(path);
                if (items.contains("wav") && items.contains("lab")) {
                    List<String> labs = FormatUtils.readPath(path.resolve("lab"));
                    List<String> wavs = FormatUtils.readPath(path.resolve("wav"));
                    ArrayList<String> cleanedWavs = new ArrayList<>();
                    ArrayList<String> validLabs = new ArrayList<>();
                    for (String wav : wavs)
                        cleanedWavs.add(FormatUtils.fileName(wav));
                    for (String lab : labs)
                        if (cleanedWavs.contains(FormatUtils.fileName(lab)))
                            validLabs.add(lab);
                    for (String labName : validLabs) {
                        String name = FormatUtils.fileName(labName);
                        finalNNSVS.put(name, new NNSVSEntry(Audio.readAudio(path.resolve("wav").resolve(name + ".wav").toFile()), LabReader.readLabFromFile(path.resolve("lab").resolve(labName))));
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return finalNNSVS;
    }
}

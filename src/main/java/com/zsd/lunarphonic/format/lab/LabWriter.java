package com.zsd.lunarphonic.format.lab;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class LabWriter {
    public static void writeLab(Path path, Lab lab) throws IOException {
        String result = "";
        for (LabEntry entry : lab.entries())
            result += entry.startTime * 10_000_000.0 + " " + entry.endTime * 10_000_000.0 + " " + lab.name() + "\n";
        Files.writeString(path, result);
    }
}

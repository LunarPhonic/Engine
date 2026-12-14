package com.zsd.lunarphonic.format.lab;

import com.zsd.lunarphonic.devkit.format.FormatUtils;

import java.nio.file.Path;
import java.util.ArrayList;

public class LabReader {
    public static Lab readLabFromFile(String path) {
        return readLabFromFile(Path.of(path));
    }

    public static Lab readLabFromFile(Path path) {
        String file = path.getFileName().toString();
        return readLab(FormatUtils.readText(path), FormatUtils.fileName(file));
    }

    public static Lab readLab(String data, String labName) {
        Lab finalLab = new Lab(labName != null ? labName : "", new ArrayList<>());

        for (String fullEntry : data.split("\\R")) {
            String[] entryData = fullEntry.split(" ", 3);
            if (entryData.length < 2) continue;

            double startTime = Double.parseDouble(entryData[0]) / 10_000_000.0;
            double endTime = Double.parseDouble(entryData[1]) / 10_000_000.0;
            String name = entryData.length > 2 ? entryData[2] : "";

            LabEntry entry = new LabEntry(name, startTime, endTime);
            finalLab.entries().add(entry);
        }

        return finalLab;
    }
}

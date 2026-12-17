package com.zsd.lunarphonic.format;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.MalformedInputException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class FormatUtils {
    public static String readText(String path) {
        return readText(Path.of(path));
    }

    public static String readText(Path path) {
        try {
            try {
                return Files.readString(path);
            } catch (MalformedInputException e) {
                return Files.readString(path, Charset.forName("windows-31j"));
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static List<String> readPath(String path) {
        return readPath(Path.of(path));
    }

    public static List<String> readPath(Path path) {
        return Arrays.asList(Objects.requireNonNull(new File(path.toString()).list()));
    }

    public static String fileName(Path file)
    {
        return fileName(file.toString());
    }

    public static String fileName(String file) {
        int dot = file.lastIndexOf('.');
        return dot >= 0 ? file.substring(0, dot) : file;
    }

    public static void makrDir(Path path) throws IOException {
        if (!Files.exists(path))
            Files.createDirectory(path);
    }
}

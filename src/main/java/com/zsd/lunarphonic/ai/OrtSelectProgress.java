package com.zsd.lunarphonic.ai;

@FunctionalInterface
public interface OrtSelectProgress {
    void update(String file, long doneBytes, long totalBytes);
}
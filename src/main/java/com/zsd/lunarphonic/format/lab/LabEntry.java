package com.zsd.lunarphonic.format.lab;

public class LabEntry {
    public String name;
    public double startTime;
    public double endTime;
    public LabEntry prev;
    public LabEntry next;

    public LabEntry(String name, double startTime, double endTime) {
        this.name = name;
        this.startTime = startTime;
        this.endTime = endTime;
    }
}
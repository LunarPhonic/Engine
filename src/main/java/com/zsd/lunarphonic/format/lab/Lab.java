package com.zsd.lunarphonic.format.lab;

import java.util.ArrayList;

public record Lab(String name, ArrayList<LabEntry> entries) {
    @Override public String toString() {
        String res = name() + " = {\n";
        for (LabEntry entry : entries())
            res += "  " + entry.startTime + " - " + entry.endTime + (!entry.name.isEmpty() ? " | " + entry.name + "\n" : "\n");
        res += "    }";
        return res;
    }
}

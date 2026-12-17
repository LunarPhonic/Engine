package com.zsd.lunarphonic.format.nnsvs;

import com.zsd.lunarphonic.format.lab.Lab;

import java.util.HashMap;

public class NNSVS extends HashMap<String,NNSVSEntry> {
    private String stringifyLab(Lab lab) {
        return lab.toString().replace("\n", "\n    ").replace("        }", "    }").replaceFirst(lab.name(), "lab/" + lab.name() + ".lab");
    }

    @Override public String toString() {
        String res = "{\n";
        for (String key : keySet())
            res += "  " + key + ": {\n    wav: wav/" + key + ".wav\n    lab: " + stringifyLab(get(key).lab) + "\n  },\n";
        res += "}";
        return res;
    }
}

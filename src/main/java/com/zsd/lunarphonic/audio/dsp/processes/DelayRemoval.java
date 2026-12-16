package com.zsd.lunarphonic.audio.dsp.processes;

public class DelayRemoval {
    static int findDelay(double[] original, double[] delayed) {
        final int maxShift = 256;

        int bestShift = 0;
        double bestMatch = -Double.MAX_VALUE;

        // Slide the delayed audio against the original and keep the shift that matches best.
        for (int shift = -maxShift; shift <= maxShift; shift++) {
            int firstIndex = Math.max(0, -shift);
            int lastIndex = Math.min(delayed.length, original.length - shift);

            double match = 0;
            for (int i = firstIndex; i < lastIndex; i++) {
                match += original[i + shift] * delayed[i];
            }

            if (match > bestMatch) {
                bestMatch = match;
                bestShift = shift;
            }
        }
        return -bestShift;
    }

    static double[] removeDelay(double[] samples, int delay) {
        double[] result = new double[samples.length];
        for (int i = 0; i < samples.length; i++) {
            int sourceIndex = i + delay;
            if (sourceIndex >= 0 && sourceIndex < samples.length) {
                result[i] = samples[sourceIndex];
            }
        }
        return result;
    }
}

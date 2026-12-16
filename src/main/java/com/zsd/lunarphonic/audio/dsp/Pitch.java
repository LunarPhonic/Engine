package com.zsd.lunarphonic.audio.dsp;

import jp.f_matano44.ja_world.Dio;
import jp.f_matano44.ja_world.StoneMask;

import static com.zsd.lunarphonic.audio.dsp.Globals.*;

public class Pitch {
    public static float[] forVocoder(double[] samples, int melFrameCount) {
        Dio.Option option = new Dio.Option();
        option.f0_floor = 60;
        option.f0_ceil = 1100;
        option.frame_period = 1000.0 * HOP_SIZE / SAMPLE_RATE;

        double[][] f0Info = Dio.estimateF0(samples, SAMPLE_RATE, option);
        double[] pitch = StoneMask.refineF0(samples, f0Info[0], f0Info[1], SAMPLE_RATE);
        double[] filled = fillGaps(pitch);

        // Stretches to exactly melFrameCount values.
        float[] result = new float[melFrameCount];
        for (int i = 0; i < melFrameCount; i++) {
            double position = melFrameCount == 1 ? 0 : (double) i / (melFrameCount - 1);
            result[i] = (float) valueAt(filled, position * (filled.length - 1));
        }
        return result;
    }

    // Draws straight lines across the unvoiced parts.
    private static double[] fillGaps(double[] pitch) {
        double[] filled = new double[pitch.length];
        int before = -1; // Last voiced frame seen.
        for (int i = 0; i < pitch.length; i++) {
            if (pitch[i] <= 0) {
                continue;
            }
            filled[i] = pitch[i];
            for (int gap = before + 1; gap < i; gap++) {
                if (before == -1)
                    filled[gap] = pitch[i]; // Gap at the very start.
                else {
                    double fraction = (double) (gap - before) / (i - before);
                    filled[gap] = pitch[before] + fraction * (pitch[i] - pitch[before]);
                }
            }
            before = i;
        }

        for (int i = before + 1; i < pitch.length; i++) // Gap at the very end.
            filled[i] = before == -1 ? 200.0 : pitch[before];
        return filled;
    }

    // Value between two entries.
    private static double valueAt(double[] values, double position) {
        int left = (int) position;
        if (left >= values.length - 1) {
            return values[values.length - 1];
        }
        double fraction = position - left;
        return values[left] + fraction * (values[left + 1] - values[left]);
    }
}


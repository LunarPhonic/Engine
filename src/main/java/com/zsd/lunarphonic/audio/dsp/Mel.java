package com.zsd.lunarphonic.audio.dsp;

import com.jlibrosa.audio.process.AudioFeatureExtraction;
import java.lang.reflect.Method;
import org.apache.commons.math3.complex.Complex;

import static com.zsd.lunarphonic.audio.dsp.Globals.*;

public class Mel {
    // We need to do conversions manually, because jLibrosa has hardcoded assumptions which won't
    // be compatible with the rest of the audio pipeline that this is being used in. All of this
    // extra bullshit for a mel, man
    // At least is still does SOME of the work
    public static double[][] spectrogram(double[] samples) {
        AudioFeatureExtraction jlibrosa = new AudioFeatureExtraction();
        jlibrosa.setSampleRate(SAMPLE_RATE);
        jlibrosa.setN_fft(FFT_SIZE);
        jlibrosa.setHop_length(HOP_SIZE);
        jlibrosa.setN_mels(MEL_BANDS);
        jlibrosa.setfMin(40);
        jlibrosa.setfMax(16000);

        int padding = (FFT_SIZE - HOP_SIZE) / 2;
        float[] padded = mirrorPad(samples, padding);
        Complex[][] spectra = jlibrosa.extractSTFTFeaturesAsComplexValues(padded, false);
        double[][] filters = melFilters(jlibrosa);

        int frameCount = spectra[0].length;
        double[][] mel = new double[frameCount][MEL_BANDS];
        for (int frame = 0; frame < frameCount; frame++) {
            double[] magnitudes = new double[spectra.length];
            for (int bin = 0; bin < spectra.length; bin++) {
                double real = spectra[bin][frame].getReal();
                double imaginary = spectra[bin][frame].getImaginary();
                magnitudes[bin] = Math.sqrt(real * real + imaginary * imaginary + 1e-9);
            }

            for (int band = 0; band < MEL_BANDS; band++) {
                double sum = 0;
                for (int bin = 0; bin < spectra.length; bin++)
                    sum += (float) filters[band][bin] * magnitudes[bin];
                mel[frame][band] = Math.log(Math.max(sum, 1e-5));
            }
        }
        return mel;
    }

    // jLibrosa has this as a private method, so we just need to make it accessible from the outside
    private static double[][] melFilters(AudioFeatureExtraction jlibrosa) {
        try {
            Method method = AudioFeatureExtraction.class.getDeclaredMethod("melFilter");
            method.setAccessible(true);
            return (double[][]) method.invoke(jlibrosa);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    private static float[] mirrorPad(double[] samples, int amount) {
        float[] padded = new float[samples.length + 2 * amount];
        for (int i = 0; i < padded.length; i++) {
            int source = i - amount;
            if (source < 0) {
                source = -source;
            }
            if (source >= samples.length) {
                source = 2 * samples.length - 2 - source;
            }
            padded[i] = (float) samples[source];
        }
        return padded;
    }

    public static double[][] smooth(double[][] mel) {
        double[][] result = new double[mel.length][MEL_BANDS];
        for (int frame = 0; frame < mel.length; frame++) {
            for (int wave = 0; wave < 24; wave++) {
                double scale = Math.sqrt((wave == 0 ? 1.0 : 2.0) / MEL_BANDS);
                double strength = 0;
                for (int band = 0; band < MEL_BANDS; band++)
                    strength += mel[frame][band] * cosineWave(wave, band);
                strength *= scale;
                for (int band = 0; band < MEL_BANDS; band++)
                    result[frame][band] += scale * strength * cosineWave(wave, band);
            }
        }
        return result;
    }

    private static double cosineWave(int wave, int band) {
        return Math.cos(Math.PI * wave * (2 * band + 1) / (2.0 * MEL_BANDS));
    }

    public static double[][] shiftMelTo(double[][] mel, double[][] from, double[][] to) {
        double[][] newMel = new double[mel.length][];
        for (int frame = 0; frame < mel.length; frame++)
            newMel[frame] = mel[frame].clone();
        double[] currentShape = average(from, 0, from.length);
        double[] targetShape = average(to, 0, to.length);

        double[] difference = new double[MEL_BANDS];
        double mean = 0;
        for (int band = 0; band < MEL_BANDS; band++) {
            difference[band] = targetShape[band] - currentShape[band];
            mean += difference[band] / MEL_BANDS;
        }

        for (int frame = 0; frame < from.length; frame++)
            for (int band = 0; band < MEL_BANDS; band++)
                // Subtracting the mean keeps the overall level the same, I think.
                newMel[frame][band] += difference[band] - mean;

        return newMel;
    }

    // The average frame between start and end.
    public static double[] average(double[][] frames, int start, int end) {
        double[] result = new double[MEL_BANDS];
        for (int frame = start; frame < end; frame++) {
            for (int band = 0; band < MEL_BANDS; band++) {
                result[band] += frames[frame][band] / (end - start);
            }
        }
        return result;
    }
}

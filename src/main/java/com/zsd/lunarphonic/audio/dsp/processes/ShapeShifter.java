package com.zsd.lunarphonic.audio.dsp.processes;

import ai.onnxruntime.OrtException;
import com.zsd.lunarphonic.ai.HiFiGAN;
import com.zsd.lunarphonic.audio.dsp.Mel;
import com.zsd.lunarphonic.audio.dsp.Pitch;

public class ShapeShifter {
    public static double[] shift(double[] orig, double[] ref, HiFiGAN hifigan) {
        double[] result;

        double[][] origMel = Mel.spectrogram(orig);
        float[] pitch = Pitch.forVocoder(orig, origMel.length);
        double[][] refMel = Mel.spectrogram(ref);

        double[][] newMel = Mel.shiftMelTo(origMel, Mel.smooth(origMel), Mel.smooth(refMel));
        double[] changed = null;
        try {
            changed = hifigan.run(newMel, pitch, orig.length);
        } catch (OrtException e) {
            throw new RuntimeException(e);
        }
        result = DelayRemoval.removeDelay(changed,DelayRemoval.findDelay(orig, changed));

        return result;
    }
}

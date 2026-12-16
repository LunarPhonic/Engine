package com.zsd.lunarphonic.ai;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtException;
import ai.onnxruntime.OrtSession;
import com.zsd.lunarphonic.audio.dsp.Globals;

import java.util.Map;

public class HiFiGAN implements AutoCloseable {
    public OrtEnvironment environment;
    public OrtSession session;

    public HiFiGAN(String modelPath) {
        try {
            environment = OrtEnvironment.getEnvironment();
            session = environment.createSession(modelPath, OrtNatives.prepSessionOptions());
        } catch (OrtException e) {
            throw new RuntimeException(e);
        }
    }

    public double[] run(double[][] mel, float[] pitch, int length) throws OrtException {
        float[][][] melInput = new float[1][mel.length][Globals.MEL_BANDS];
        for (int frame = 0; frame < mel.length; frame++)
            for (int band = 0; band < Globals.MEL_BANDS; band++)
                melInput[0][frame][band] = (float) mel[frame][band];
        float[][] pitchInput = { pitch };

        OnnxTensor melTensor = OnnxTensor.createTensor(environment, melInput);
        OnnxTensor pitchTensor = OnnxTensor.createTensor(environment, pitchInput);
        OrtSession.Result result = session.run(Map.of("mel", melTensor, "f0", pitchTensor));

        float[][] audio = (float[][]) result.get(0).getValue();
        double[] samples = new double[length];
        for (int i = 0; i < Math.min(length, audio[0].length); i++)
            samples[i] = audio[0][i];

        return samples;
    }

    @Override
    public void close() throws OrtException {
        session.close();
    }
}

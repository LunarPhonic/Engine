package com.zsd.lunarphonic.audio;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.ByteArrayInputStream;
import java.io.File;

import static com.zsd.lunarphonic.audio.dsp.Globals.*;

public class Audio {
    public static double[] readAudio(File file) {
        try {
            AudioFormat format = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, SAMPLE_RATE, 16, 1, 2, SAMPLE_RATE, false);
            AudioInputStream source = AudioSystem.getAudioInputStream(file);
            AudioInputStream converted = AudioSystem.getAudioInputStream(format, source);

            byte[] bytes = converted.readAllBytes();
            double[] samples = new double[bytes.length / 2];
            for (int i = 0; i < samples.length; i++) {
                short value = (short) ((bytes[2 * i + 1] << 8) | (bytes[2 * i] & 0xFF));
                samples[i] = value / 32768.0;
            }
            return samples;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // 16 bps, mono, 44100 sample rate, signed pcm.
    public static void writeWav(File file, double[] samples) {
        try {
            byte[] bytes = new byte[samples.length * 2];
            for (int i = 0; i < samples.length; i++) {
                double clamped = Math.max(-1.0, Math.min(1.0, samples[i]));
                short value = (short) Math.round(clamped * 32767.0);
                bytes[2 * i] = (byte) (value & 0xFF);
                bytes[2 * i + 1] = (byte) ((value >> 8) & 0xFF);
            }

            AudioFormat format = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, SAMPLE_RATE, 16, 1, 2, SAMPLE_RATE, false);
            AudioInputStream stream = new AudioInputStream(new ByteArrayInputStream(bytes), format, samples.length);
            AudioSystem.write(stream, AudioFileFormat.Type.WAVE, file);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

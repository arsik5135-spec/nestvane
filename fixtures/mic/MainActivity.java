package dev.nestvane.mic;

import android.app.Activity;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.TextView;

import java.io.OutputStream;

public class MainActivity extends Activity {
    private static final String TAG = "NestvaneMic";
    private TextView text;
    private int nextSource = MediaRecorder.AudioSource.UNPROCESSED;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        text = new TextView(this);
        text.setTextSize(22);
        text.setPadding(48, 96, 48, 48);
        text.setText("Tap to record five seconds with the unprocessed source.\n\n");
        text.setOnClickListener(view -> {
            if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                int source = nextSource;
                nextSource = source == MediaRecorder.AudioSource.MIC ? MediaRecorder.AudioSource.UNPROCESSED : MediaRecorder.AudioSource.MIC;
                text.setText("Tap to record five seconds with the " +
                        (nextSource == MediaRecorder.AudioSource.MIC ? "standard" : "unprocessed") + " source.\n\n");
                new Thread(() -> record(source)).start();
            }
        });
        setContentView(text);
        if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
            new Thread(() -> record(MediaRecorder.AudioSource.MIC)).start();
        else
            requestPermissions(new String[] {android.Manifest.permission.RECORD_AUDIO}, 1);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grants) {
        super.onRequestPermissionsResult(requestCode, permissions, grants);
        if (requestCode == 1 && grants.length > 0 && grants[0] == PackageManager.PERMISSION_GRANTED)
            new Thread(() -> record(MediaRecorder.AudioSource.MIC)).start();
        else
            show("microphone permission denied");
    }

    private void record(int source) {
        try {
            final int rate = 48000;
            final int minimum = AudioRecord.getMinBufferSize(rate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
            AudioRecord recorder = new AudioRecord(source, rate, AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT, Math.max(minimum, rate));
            short[] warmup = new short[rate * 2];
            short[] samples = new short[rate * 5];
            recorder.startRecording();
            int warmed = 0;
            while (warmed < warmup.length) {
                int got = recorder.read(warmup, warmed, warmup.length - warmed);
                if (got <= 0) break;
                warmed += got;
            }
            int read = 0;
            while (read < samples.length) {
                int got = recorder.read(samples, read, samples.length - read);
                if (got <= 0) break;
                read += got;
            }
            recorder.stop();
            recorder.release();
            long sum = 0;
            int peak = 0;
            for (int i = 0; i < read; ++i) {
                sum += (long) samples[i] * samples[i];
                peak = Math.max(peak, Math.abs(samples[i]));
            }
            double rms = Math.sqrt(sum / (double) Math.max(1, read));
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, "nestvane-" +
                    (source == MediaRecorder.AudioSource.MIC ? "mic" : "raw") + "-" + System.currentTimeMillis() + ".wav");
            values.put(MediaStore.MediaColumns.MIME_TYPE, "audio/wav");
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, "Download/");
            android.net.Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (uri == null) throw new IllegalStateException("could not create WAV");
            try (OutputStream output = getContentResolver().openOutputStream(uri)) {
                if (output == null) throw new IllegalStateException("could not open WAV");
                writeWav(output, samples, read, rate);
            }
            show((source == MediaRecorder.AudioSource.MIC ? "MIC" : "UNPROCESSED") + ": recorded " + read +
                    " samples, peak " + peak + ", rms " + String.format("%.1f", rms) + ", " + uri);
        } catch (Exception e) {
            show("failed: " + e);
        }
    }

    private static void writeWav(OutputStream output, short[] samples, int count, int rate) throws java.io.IOException {
        byte[] header = new byte[44];
        System.arraycopy("RIFF".getBytes(java.nio.charset.StandardCharsets.US_ASCII), 0, header, 0, 4);
        put32(header, 4, 36 + count * 2);
        System.arraycopy("WAVEfmt ".getBytes(java.nio.charset.StandardCharsets.US_ASCII), 0, header, 8, 8);
        put32(header, 16, 16);
        put16(header, 20, 1);
        put16(header, 22, 1);
        put32(header, 24, rate);
        put32(header, 28, rate * 2);
        put16(header, 32, 2);
        put16(header, 34, 16);
        System.arraycopy("data".getBytes(java.nio.charset.StandardCharsets.US_ASCII), 0, header, 36, 4);
        put32(header, 40, count * 2);
        output.write(header);
        byte[] pcm = new byte[count * 2];
        for (int i = 0; i < count; ++i) put16(pcm, i * 2, samples[i]);
        output.write(pcm);
    }

    private static void put16(byte[] bytes, int at, int value) {
        bytes[at] = (byte) value;
        bytes[at + 1] = (byte) (value >> 8);
    }

    private static void put32(byte[] bytes, int at, int value) {
        put16(bytes, at, value);
        put16(bytes, at + 2, value >> 16);
    }

    private void show(String line) {
        Log.i(TAG, line);
        runOnUiThread(() -> text.append(line + "\n\n"));
    }
}

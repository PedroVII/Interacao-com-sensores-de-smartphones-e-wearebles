package com.example.listadetarefas;

import android.content.Intent;
import android.media.AudioDeviceInfo;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private MediaPlayer mediaPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializa AudioHelper
        AudioHelper audioHelper = new AudioHelper(this);

        boolean isSpeakerAvailable =
                audioHelper.audioOutputAvailable(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER);

        boolean isBluetoothHeadsetConnected =
                audioHelper.audioOutputAvailable(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP);

        // Mostra status rápido
        Toast.makeText(
                this,
                "Speaker: " + isSpeakerAvailable + ", Bluetooth: " + isBluetoothHeadsetConnected,
                Toast.LENGTH_SHORT
        ).show();

        // Se não houver fone Bluetooth conectado, oferece abrir as configurações.
        if (!isBluetoothHeadsetConnected) {
            pedirConexaoBluetooth();
        }

        // Botão de teste para tocar som (precisa do arquivo res/raw/alerta.mp3)
        Button bt = findViewById(R.id.button);
        bt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isSpeakerAvailable || isBluetoothHeadsetConnected) {
                    tocarSom();
                } else {
                    pedirConexaoBluetooth();
                }
            }
        });

        // (Opcional) suporte simples para items em ListView
        ListView listView = findViewById(R.id.listView);
        // deixe a lista vazia por enquanto ou popule conforme necessário
    }

    private void tocarSom() {
        // Verifique se o recurso existe e reproduza
        try {
            releaseMediaPlayer();
            mediaPlayer = MediaPlayer.create(this, R.raw.alerta);
            if (mediaPlayer != null) {
                mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                    @Override
                    public void onCompletion(MediaPlayer mp) {
                        releaseMediaPlayer();
                    }
                });
                mediaPlayer.start();
            } else {
                Toast.makeText(this, "Arquivo de áudio não encontrado em res/raw/alerta.mp3", Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Erro ao tocar som: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void releaseMediaPlayer() {
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) mediaPlayer.stop();
            } catch (IllegalStateException ignored) {}
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        releaseMediaPlayer();
    }

    private void pedirConexaoBluetooth() {
        new AlertDialog.Builder(this)
                .setTitle("Bluetooth necessário")
                .setMessage("Conecte um fone Bluetooth para continuar.")
                .setPositiveButton("Abrir Bluetooth", (dialog, which) -> abrirConfiguracoesBluetooth())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void abrirConfiguracoesBluetooth() {
        Intent intent = new Intent(Settings.ACTION_BLUETOOTH_SETTINGS);
        intent.putExtra("EXTRA_CONNECTION_ONLY", true);
        intent.putExtra("EXTRA_CLOSE_ON_CONNECT", true);
        intent.putExtra("android.bluetooth.devicepicker.extra.FILTER_TYPE", 1);
        startActivity(intent);
    }
}

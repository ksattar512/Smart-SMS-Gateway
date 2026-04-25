package com.example.esmsapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;

public class MainActivity extends AppCompatActivity {

    private static final int SMS_PERMISSION_CODE = 101;
    private static final int SERVER_PORT = 8080;

    private TextView statusTextView;
    private Button toggleServerButton;

    private ServerSocket serverSocket;
    private Thread serverThread;
    private boolean isServerRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusTextView = findViewById(R.id.statusTextView);
        toggleServerButton = findViewById(R.id.toggleServerButton);

        checkSmsPermission();

        toggleServerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isServerRunning) {
                    stopServer();
                } else {
                    startServer();
                }
            }
        });
    }

    private void checkSmsPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.SEND_SMS}, SMS_PERMISSION_CODE);
        }
    }

    private void startServer() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "SMS Permission is required to start the server.", Toast.LENGTH_SHORT).show();
            checkSmsPermission();
            return;
        }

        serverThread = new Thread(new ServerThread());
        serverThread.start();
        isServerRunning = true;
        updateUi(true);
    }

    private void stopServer() {
        isServerRunning = false;
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        if (serverThread != null) {
            serverThread.interrupt();
        }
        updateUi(false);
    }

    private void updateUi(final boolean isRunning) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (isRunning) {
                    statusTextView.setText("Listening on port: " + SERVER_PORT);
                    toggleServerButton.setText("Stop Server");
                } else {
                    statusTextView.setText("Server Stopped");
                    toggleServerButton.setText("Start Server");
                }
            }
        });
    }

    class ServerThread implements Runnable {
        @Override
        public void run() {
            try {
                serverSocket = new ServerSocket(SERVER_PORT);
                while (isServerRunning) {
                    Socket socket = serverSocket.accept();
                    handleClient(socket);
                }
            } catch (IOException e) {
                if (isServerRunning) { // Don't show error if we closed the socket intentionally
                    e.printStackTrace();
                    runOnUiThread(() -> Toast.makeText(MainActivity.this, "Server Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                }
            } finally {
                stopServer();
            }
        }
    }

    private void handleClient(final Socket socket) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            final String phoneNo = reader.readLine();
            final String message = reader.readLine();

            if (phoneNo != null && message != null) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Received request to send to: " + phoneNo, Toast.LENGTH_SHORT).show());
                sendSms(phoneNo, message);
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void sendSms(String phoneNo, String message) {
        try {
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage(phoneNo, null, message, null, null);
            runOnUiThread(() -> Toast.makeText(getApplicationContext(), "SMS sent successfully.", Toast.LENGTH_LONG).show());
        } catch (Exception e) {
            runOnUiThread(() -> Toast.makeText(getApplicationContext(), "SMS failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
            e.printStackTrace();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopServer();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == SMS_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "SMS Permission Granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "SMS Permission Denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}

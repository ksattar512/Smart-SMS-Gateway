# ESmsApp - Tiny SMS Gateway Server

ESmsApp is a lightweight Android application that transforms your smartphone into a dedicated SMS Gateway. It hosts a local TCP server on the device, allowing you to send SMS messages directly from your computer via a USB connection.

## Features
- **TCP Server:** Listens for incoming SMS requests on a configurable port (default: 8080).
- **USB Bridging:** Uses ADB port forwarding for secure, reliable communication without needing a shared Wi-Fi network.
- **Branded UI:** Simple "One-Tap" interface to start and stop the gateway.
- **API Ready:** Can be controlled via simple scripts in Python, C#, or even command-line tools like Telnet.

---

## Prerequisites
1. **Android Device:** A physical device with a working SIM card.
2. **USB Debugging:** Enabled on your device (Settings > Developer Options).
3. **ADB (Android Debug Bridge):** Installed on your computer (part of Android SDK Platform-Tools).

---

## Getting Started

### 1. Deploy and Setup
- Install and launch the **ESmsApp** on your Android device.
- Grant the **SMS Permission** when prompted.

### 2. Establish the USB Bridge
Connect your device to your computer via USB. Open a terminal (CMD or PowerShell) on your machine and run:

```bash
adb forward tcp:8080 tcp:8080
```

*This command tells your PC to forward any traffic sent to its own port 8080 over to the Android device's port 8080.*

### 3. Start the Server
- In the app, tap the **"Start Server"** button.
- The status should change to: `Listening on port: 8080`.

---

## How to Send Messages (API Usage)

The server expects a simple raw TCP stream with two lines of text:
1. The destination phone number.
2. The message content.

### Using Python
```python
import socket

def send_sms(number, text):
    with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
        s.connect(('127.0.0.1', 8080))
        s.sendall(f"{number}\n{text}\n".encode())

send_sms("1234567890", "Hello from Python!")
```

### Using C#
```csharp
using (var client = new TcpClient("127.0.0.1", 8080))
using (var writer = new StreamWriter(client.GetStream()) { AutoFlush = true })
{
    writer.WriteLine("1234567890");
    writer.WriteLine("Hello from C#!");
}
```

### Using Command Line (Windows Telnet)
1. Run `telnet localhost 8080`.
2. Type the phone number and press **Enter**.
3. Type your message and press **Enter**.

---

## Troubleshooting
- **Connection Refused:** Ensure `adb forward` was successful and the server is "Started" in the app.
- **SMS Not Sent:** Check if the device has a signal, a valid SIM, and that the "SMS Permission" is granted in App Info.
- **Multiple Devices:** If you have multiple devices connected, use `adb -s <serial_number> forward tcp:8080 tcp:8080`.

## License
v1.0 | Copyright © 2024

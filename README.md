# Android Tracker App

This is a native Android application (Kotlin) that tracks GPS and Sensor data (Accelerometer, Gyroscope, Magnetometer) and sends it to an MQTT broker.

## Features
- **Background Tracking**: Runs as a Foreground Service with WakeLock to ensure continuous operation.
- **MQTT Publishing**: Sends JSON payloads to a configured topic.
- **Configurable**: Settings for MQTT Broker, Topic, Tenant, Branch, and Update Interval.
- **Sensors**: Collects GPS, Accel, Gyro, Mag.

## Prerequisites
- **Android Studio** (Koala or newer recommended).
- **Android SDK** (API 34 / Android 14).
- **Gradle** (Wrapper included in project generation).

## How to Build and Run
1.  **Open in Android Studio**:
    - Open Android Studio.
    - Select **Open** and choose the `tracker` folder (this directory).
    - Wait for Gradle Sync to complete.

2.  **Build**:
    - Go to `Build > Make Project`.

3.  **Run on Device**:
    - Connect your Android device via USB (Developer Options > USB Debugging enabled).
    - Click the **Run** button (Green Play icon) in Android Studio.
    - Select your device.

## How to Use
1.  **Grant Permissions**:
    - On first launch, grant Location and Notification permissions if prompted.
    - If not prompted immediately, press "Start Tracker" to trigger permission requests.
2.  **Configuration**:
    - Click **Settings**.
    - Enter your MQTT Broker URI (e.g., `tcp://broker.hivemq.com:1883` or `ssl://broker.hivemq.com:8883` for secure connection).
    - Enter Topic (e.g., `devices/my-device/data`).
    - Enter Tenant/Branch info.
    - Click **Save**.
3.  **Start**:
    - Click **Start Tracker**.
    - Observe the "Status: Running" and the Console Log.
    - A notification will appear in the system tray.

## Troubleshooting
- **Not Connecting**: Check internet connection and MQTT credentials.
- **No GPS**: Ensure you are outdoors or have a GPS lock. "Coarse" location might be used indoors.

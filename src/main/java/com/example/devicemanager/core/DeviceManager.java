package com.example.devicemanager.core;

import com.example.devicemanager.model.IDevice;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class DeviceManager {
    private static final DeviceManager INSTANCE = new DeviceManager();
    private final List<IDevice> devices = new ArrayList<>();
    private final List<DeviceListener> listeners = new ArrayList<>();

    private DeviceManager() {}

    public static DeviceManager getInstance() { return INSTANCE; }

    public synchronized void addDevice(IDevice d) {
        devices.add(d);
        notifyListeners();
    }

    public synchronized void removeDevice(String id) {
        devices.removeIf(d -> d.getId().equals(id));
        notifyListeners();
    }

    public synchronized void replaceDevice(String id, IDevice newDevice) {
        for (int i = 0; i < devices.size(); i++) {
            if (devices.get(i).getId().equals(id)) {
                devices.set(i, newDevice);
                break;
            }
        }
        notifyListeners();
    }

    public synchronized List<IDevice> getDevices() {
        return Collections.unmodifiableList(new ArrayList<>(devices));
    }

    public synchronized Optional<IDevice> findById(String id) {
        return devices.stream().filter(d -> d.getId().equals(id)).findFirst();
    }

    public synchronized void addListener(DeviceListener l) {
        listeners.add(l);
        l.onDevicesChanged(getDevices());
    }

    public synchronized void removeListener(DeviceListener l) { listeners.remove(l); }

    private void notifyListeners() {
        List<IDevice> snapshot = getDevices();
        for (DeviceListener l : listeners) l.onDevicesChanged(snapshot);
    }
}

package com.example.devicemanager.core;

import com.example.devicemanager.model.IDevice;
import java.util.List;

public interface DeviceListener {
    void onDevicesChanged(List<IDevice> devices);
}

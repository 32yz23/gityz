package com.example.devicemanager.model;

import java.util.UUID;

public class DeviceFactory {
    public static IDevice create(String name, String type) {
        String id = UUID.randomUUID().toString();
        return new Device(id, name, type, "");
    }
}

package com.example.devicemanager.model;

import java.util.Objects;

public class Device implements IDevice {
    private final String id;
    private final String name;
    private final String type;
    private final String description;

    public Device(String id, String name, String type, String description) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.description = description == null ? "" : description;
    }

    @Override
    public String getId() { return id; }

    @Override
    public String getName() { return name; }

    @Override
    public String getType() { return type; }

    @Override
    public String getDescription() { return description; }

    public Device withDescription(String desc) {
        return new Device(id, name, type, desc);
    }

    @Override
    public String toString() {
        return name + " (" + type + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Device device = (Device) o;
        return Objects.equals(id, device.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}

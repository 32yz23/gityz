package com.example.devicemanager.model;

public abstract class DeviceDecorator implements IDevice {
    protected final IDevice inner;

    public DeviceDecorator(IDevice inner) { this.inner = inner; }

    @Override
    public String getId() { return inner.getId(); }

    @Override
    public String getName() { return inner.getName(); }

    @Override
    public String getType() { return inner.getType(); }

    @Override
    public String getDescription() { return inner.getDescription(); }
}

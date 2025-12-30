package com.example.devicemanager.model;

public class WarrantyDecorator extends DeviceDecorator {
    private final String warrantyInfo;

    public WarrantyDecorator(IDevice inner, String warrantyInfo) {
        super(inner);
        this.warrantyInfo = warrantyInfo;
    }

    @Override
    public String getDescription() {
        String base = inner.getDescription();
        if (base == null || base.isEmpty()) return "Warranty: " + warrantyInfo;
        return base + " | Warranty: " + warrantyInfo;
    }
}

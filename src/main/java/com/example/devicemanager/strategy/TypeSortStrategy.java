package com.example.devicemanager.strategy;

import com.example.devicemanager.model.IDevice;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class TypeSortStrategy implements SortStrategy {
    @Override
    public void sort(List<IDevice> devices) {
        Collections.sort(devices, Comparator.comparing(IDevice::getType, String.CASE_INSENSITIVE_ORDER));
    }
}

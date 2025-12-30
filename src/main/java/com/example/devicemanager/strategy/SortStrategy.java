package com.example.devicemanager.strategy;

import com.example.devicemanager.model.IDevice;
import java.util.List;

public interface SortStrategy {
    void sort(List<IDevice> devices);
}

package com.example.devicemanager;

import com.example.devicemanager.core.DeviceManager;
import com.example.devicemanager.model.DeviceFactory;
import com.example.devicemanager.ui.MainFrame;
import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ex) {
            System.err.println("Failed to initialize LaF");
        }

        SwingUtilities.invokeLater(() -> {
            // Create UI
            MainFrame f = new MainFrame();
            f.setVisible(true);

            // Add sample devices to showcase features
            DeviceManager mgr = DeviceManager.getInstance();
            mgr.addDevice(DeviceFactory.create("办公打印机","打印设备"));
            mgr.addDevice(DeviceFactory.create("会议投影仪","显示设备"));
            mgr.addDevice(DeviceFactory.create("笔记本-研发","计算设备"));
        });
    }
}

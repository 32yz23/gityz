package com.example.devicemanager.ui;

import com.example.devicemanager.core.DeviceListener;
import com.example.devicemanager.core.DeviceManager;
import com.example.devicemanager.model.DeviceFactory;
import com.example.devicemanager.model.IDevice;
import com.example.devicemanager.model.WarrantyDecorator;
import com.example.devicemanager.strategy.NameSortStrategy;
import com.example.devicemanager.strategy.SortStrategy;
import com.example.devicemanager.strategy.TypeSortStrategy;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class MainFrame extends JFrame implements DeviceListener {
    private final DeviceManager manager = DeviceManager.getInstance();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JLabel statusLabel;

    public MainFrame() {
        super("设备管理系统 - 设计模式示例");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);

        // UI tweaks
        UIManager.put("Table.font", new Font("Segoe UI", Font.PLAIN, 14));
        UIManager.put("TableHeader.font", new Font("Segoe UI", Font.BOLD, 14));
        UIManager.put("Button.font", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("Label.font", new Font("Segoe UI", Font.PLAIN, 13));

        tableModel = new DefaultTableModel(new Object[]{"ID","名称","类型","描述"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.setShowGrid(false);
        table.getTableHeader().setReorderingAllowed(false);

        // alternate row colors
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private final Color ODD = new Color(250,250,250);
            private final Color EVEN = new Color(240,248,255);
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) c.setBackground(row % 2 == 0 ? EVEN : ODD);
                c.setForeground(Color.DARK_GRAY);
                return c;
            }
        });

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        // Top toolbar with controls
        JPanel top = new JPanel(new BorderLayout(8,8));
        JPanel leftControls = new JPanel(new FlowLayout(FlowLayout.LEFT,8,8));
        JButton addBtn = new JButton("添加设备", UIManager.getIcon("FileView.directoryIcon"));
        JButton removeBtn = new JButton("删除设备", UIManager.getIcon("FileView.fileIcon"));
        JButton decorateBtn = new JButton("添加保修", UIManager.getIcon("OptionPane.informationIcon"));
        JComboBox<String> sortBox = new JComboBox<>(new String[]{"无排序","按名称","按类型"});

        addBtn.setPreferredSize(new Dimension(120,32));
        removeBtn.setPreferredSize(new Dimension(120,32));
        decorateBtn.setPreferredSize(new Dimension(120,32));

        addBtn.addActionListener(this::onAdd);
        removeBtn.addActionListener(this::onRemove);
        decorateBtn.addActionListener(this::onDecorate);
        sortBox.addActionListener(e -> onSort((String)sortBox.getSelectedItem()));

        leftControls.add(addBtn); leftControls.add(removeBtn); leftControls.add(decorateBtn); leftControls.add(new JLabel("排序:")); leftControls.add(sortBox);

        // Search field on right
        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,8));
        JTextField searchField = new JTextField(18);
        searchField.setToolTipText("搜索：按名称或类型过滤");
        JLabel searchLabel = new JLabel("搜索:");
        rightControls.add(searchLabel);
        rightControls.add(searchField);

        top.add(leftControls, BorderLayout.WEST);
        top.add(rightControls, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Status bar
        statusLabel = new JLabel("设备数量: 0");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(6,10,6,10));
        add(statusLabel, BorderLayout.SOUTH);

        // search listener
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            private void update() {
                String txt = searchField.getText().trim();
                if (txt.isEmpty()) sorter.setRowFilter(null);
                else {
                    String regex = "(?i)" + Pattern.quote(txt);
                    sorter.setRowFilter(RowFilter.regexFilter(regex, 1, 2));
                }
            }
            public void insertUpdate(DocumentEvent e) { update(); }
            public void removeUpdate(DocumentEvent e) { update(); }
            public void changedUpdate(DocumentEvent e) { update(); }
        });

        manager.addListener(this);
    }

    private void onAdd(ActionEvent e) {
        JTextField nameField = new JTextField();
        JTextField typeField = new JTextField();
        Object[] message = {"名称:", nameField, "类型:", typeField};
        int option = JOptionPane.showConfirmDialog(this, message, "添加设备", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String type = typeField.getText().trim();
            if (!name.isEmpty() && !type.isEmpty()) {
                IDevice d = DeviceFactory.create(name, type);
                manager.addDevice(d);
            }
        }
    }

    private void onRemove(ActionEvent e) {
        int r = table.getSelectedRow();
        if (r >= 0) {
            // convert view index to model index
            int modelRow = table.convertRowIndexToModel(r);
            String id = (String) tableModel.getValueAt(modelRow, 0);
            manager.removeDevice(id);
        }
    }

    private void onDecorate(ActionEvent e) {
        int r = table.getSelectedRow();
        if (r >= 0) {
            int modelRow = table.convertRowIndexToModel(r);
            String id = (String) tableModel.getValueAt(modelRow, 0);
            String info = JOptionPane.showInputDialog(this, "保修信息(例如:1年)", "添加保修", JOptionPane.PLAIN_MESSAGE);
            if (info != null && !info.trim().isEmpty()) {
                manager.findById(id).ifPresent(d -> {
                    IDevice decorated = new WarrantyDecorator(d, info.trim());
                    manager.replaceDevice(id, decorated);
                });
            }
        }
    }

    private void onSort(String key) {
        List<IDevice> list = new ArrayList<>(manager.getDevices());
        SortStrategy strategy = null;
        if ("按名称".equals(key)) strategy = new NameSortStrategy();
        else if ("按类型".equals(key)) strategy = new TypeSortStrategy();
        if (strategy != null) strategy.sort(list);
        refreshTable(list);
    }

    @Override
    public void onDevicesChanged(List<IDevice> devices) {
        refreshTable(devices);
    }

    private void refreshTable(List<IDevice> devices) {
        SwingUtilities.invokeLater(() -> {
            tableModel.setRowCount(0);
            for (IDevice d : devices) {
                tableModel.addRow(new Object[]{d.getId(), d.getName(), d.getType(), d.getDescription()});
            }
            statusLabel.setText("设备数量: " + devices.size());
        });
    }
}

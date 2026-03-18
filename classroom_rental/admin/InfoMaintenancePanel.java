package admin;

import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Vector;
import util.DatabaseConnection;

public class InfoMaintenancePanel extends JPanel {
    private JTabbedPane tabbedPane;
    
    public InfoMaintenancePanel() {
        setLayout(new BorderLayout());
        initComponents();
    }
    
    private void initComponents() {
        tabbedPane = new JTabbedPane();
        
        // 楼宇管理
        tabbedPane.addTab("楼宇管理", new BuildingManagementPanel());
        
        // 教室管理
        tabbedPane.addTab("教室管理", new ClassroomInfoPanel());
        
        add(tabbedPane, BorderLayout.CENTER);
    }
}

class BuildingManagementPanel extends JPanel {
    private JTable buildingTable;
    private DefaultTableModel tableModel;
    private JTextField idField, nameField, phoneField, campusField;
    
    public BuildingManagementPanel() {
        setLayout(new BorderLayout());
        initComponents();
        loadData();
    }
    
    private void initComponents() {
        // 输入面板
        JPanel inputPanel = new JPanel(new GridLayout(2, 4, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("楼宇信息"));
        
        inputPanel.add(new JLabel("楼编号:"));
        idField = new JTextField();
        inputPanel.add(idField);
        
        inputPanel.add(new JLabel("楼名称:"));
        nameField = new JTextField();
        inputPanel.add(nameField);
        
        inputPanel.add(new JLabel("联系电话:"));
        phoneField = new JTextField();
        inputPanel.add(phoneField);
        
        inputPanel.add(new JLabel("所在校区:"));
        campusField = new JTextField();
        inputPanel.add(campusField);
        
        add(inputPanel, BorderLayout.NORTH);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("添加");
        JButton updateButton = new JButton("修改");
        JButton deleteButton = new JButton("删除");
        JButton clearButton = new JButton("清空");
        
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        
        add(buttonPanel, BorderLayout.CENTER);
        
        // 表格
        String[] columnNames = {"楼编号", "楼名称", "联系电话", "所在校区"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        buildingTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(buildingTable);
        add(scrollPane, BorderLayout.SOUTH);
        
        // 事件处理
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addBuilding();
            }
        });
        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateBuilding();
            }
        });
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteBuilding();
            }
        });
        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearFields();
            }
        });
        
        // 表格选择事件
        buildingTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    loadSelectedBuilding();
                }
            }
        });
    }
    
    private void loadData() {
        tableModel.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM building_info ORDER BY building_id");
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("building_id"));
                row.add(rs.getString("building_name"));
                row.add(rs.getString("building_phone"));
                row.add(rs.getString("campus"));
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载数据失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void addBuilding() {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String campus = campusField.getText().trim();
        
        if (id.isEmpty() || name.isEmpty() || campus.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请填写楼编号、楼名称和所在校区", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO building_info (building_id, building_name, building_phone, campus) VALUES (?, ?, ?, ?)")) {
            pstmt.setString(1, id);
            pstmt.setString(2, name);
            pstmt.setString(3, phone);
            pstmt.setString(4, campus);
            
            int result = pstmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "添加成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                loadData();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "添加失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateBuilding() {
        int selectedRow = buildingTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要修改的楼宇", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String campus = campusField.getText().trim();
        
        if (id.isEmpty() || name.isEmpty() || campus.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请填写楼编号、楼名称和所在校区", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "UPDATE building_info SET building_name = ?, building_phone = ?, campus = ? WHERE building_id = ?")) {
            pstmt.setString(1, name);
            pstmt.setString(2, phone);
            pstmt.setString(3, campus);
            pstmt.setString(4, id);
            
            int result = pstmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "修改成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                loadData();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "修改失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteBuilding() {
        int selectedRow = buildingTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要删除的楼宇", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String buildingId = (String) tableModel.getValueAt(selectedRow, 0);
        
        // 检查是否存在关联数据
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT COUNT(*) FROM classroom_info WHERE building_id = ?")) {
            pstmt.setString(1, buildingId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                JOptionPane.showMessageDialog(this, 
                    "删除失败，该楼宇下存在 " + rs.getInt(1) + " 间教室，请先删除所有教室后再删除楼宇", 
                    "删除失败", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "确定要删除楼宇 " + buildingId + " 吗？", "确认删除", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement("DELETE FROM building_info WHERE building_id = ?")) {
                pstmt.setString(1, buildingId);
                
                int result = pstmt.executeUpdate();
                if (result > 0) {
                    JOptionPane.showMessageDialog(this, "删除成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                    clearFields();
                    loadData();
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "删除失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void loadSelectedBuilding() {
        int selectedRow = buildingTable.getSelectedRow();
        if (selectedRow != -1) {
            idField.setText((String) tableModel.getValueAt(selectedRow, 0));
            nameField.setText((String) tableModel.getValueAt(selectedRow, 1));
            phoneField.setText((String) tableModel.getValueAt(selectedRow, 2));
            campusField.setText((String) tableModel.getValueAt(selectedRow, 3));
        }
    }
    
    private void clearFields() {
        idField.setText("");
        nameField.setText("");
        phoneField.setText("");
        campusField.setText("");
        buildingTable.clearSelection();
    }
}

class ClassroomInfoPanel extends JPanel {
    private JTable classroomTable;
    private DefaultTableModel tableModel;
    private JTextField idField, nameField, floorField, capacityField;
    private JComboBox<String> buildingCombo;
    
    public ClassroomInfoPanel() {
        setLayout(new BorderLayout());
        initComponents();
        loadData();
    }
    
    private void initComponents() {
        // 输入面板
        JPanel inputPanel = new JPanel(new GridLayout(3, 4, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("教室信息"));
        
        inputPanel.add(new JLabel("教室编号:"));
        idField = new JTextField();
        inputPanel.add(idField);
        
        inputPanel.add(new JLabel("教室名称:"));
        nameField = new JTextField();
        inputPanel.add(nameField);
        
        inputPanel.add(new JLabel("所属楼宇:"));
        buildingCombo = new JComboBox<String>();
        loadBuildings();
        inputPanel.add(buildingCombo);
        
        inputPanel.add(new JLabel("楼层:"));
        floorField = new JTextField();
        inputPanel.add(floorField);
        
        inputPanel.add(new JLabel("容量:"));
        capacityField = new JTextField();
        inputPanel.add(capacityField);
        
        // 添加空标签以保持布局整齐
        inputPanel.add(new JLabel(""));
        inputPanel.add(new JLabel(""));
        
        add(inputPanel, BorderLayout.NORTH);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("添加");
        JButton updateButton = new JButton("修改");
        JButton deleteButton = new JButton("删除");
        JButton clearButton = new JButton("清空");
        
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        
        add(buttonPanel, BorderLayout.CENTER);
        
        // 表格
        String[] columnNames = {"教室编号", "教室名称", "所属楼宇", "楼层", "容量", "校区"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        classroomTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(classroomTable);
        add(scrollPane, BorderLayout.SOUTH);
        
        // 事件处理
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addClassroom();
            }
        });
        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateClassroom();
            }
        });
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteClassroom();
            }
        });
        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearFields();
            }
        });
        
        // 表格选择事件
        classroomTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    loadSelectedClassroom();
                }
            }
        });
    }
    
    private void loadBuildings() {
        buildingCombo.removeAllItems();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT building_id, building_name FROM building_info ORDER BY building_id");
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                buildingCombo.addItem(rs.getString("building_id") + " - " + rs.getString("building_name"));
            }
            
            // 如果没有楼宇数据，显示提示
            if (buildingCombo.getItemCount() == 0) {
                buildingCombo.addItem("请先添加楼宇信息");
                buildingCombo.setEnabled(false);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载楼宇信息失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            buildingCombo.addItem("加载失败");
            buildingCombo.setEnabled(false);
        }
    }
    
    private void loadData() {
        tableModel.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT c.*, b.building_name, b.campus FROM classroom_info c " +
                 "JOIN building_info b ON c.building_id = b.building_id ORDER BY c.classroom_id");
             ResultSet rs = pstmt.executeQuery()) {
            
            int count = 0;
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("classroom_id"));
                row.add(rs.getString("classroom_name"));
                row.add(rs.getString("building_name"));
                row.add(rs.getInt("floor"));
                row.add(rs.getInt("capacity"));
                row.add(rs.getString("campus"));
                tableModel.addRow(row);
                count++;
            }
            
            // 显示加载结果
            if (count == 0) {
                System.out.println("教室管理: 没有找到教室数据，请先添加教室信息");
            } else {
                System.out.println("教室管理: 成功加载 " + count + " 条教室记录");
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            String errorMsg = "加载教室数据失败: " + e.getMessage();
            System.err.println("教室管理: " + errorMsg);
            JOptionPane.showMessageDialog(this, errorMsg, "数据库连接错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateStatusLabel() {
        // 简化状态更新，避免复杂的组件访问
        // 可以在这里添加简单的状态更新逻辑
    }
    
    private void addClassroom() {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String floorText = floorField.getText().trim();
        String capacityText = capacityField.getText().trim();
        
        // 验证必填字段
        if (id.isEmpty() || name.isEmpty() || floorText.isEmpty() || capacityText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请填写所有必填字段", "输入验证", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 验证楼宇选择
        if (buildingCombo.getSelectedItem() == null || buildingCombo.getSelectedItem().toString().contains("请先添加") || buildingCombo.getSelectedItem().toString().contains("加载失败")) {
            JOptionPane.showMessageDialog(this, "请先添加楼宇信息，或选择有效的楼宇", "楼宇验证", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 验证教室编号格式
        if (id.length() > 20) {
            JOptionPane.showMessageDialog(this, "教室编号不能超过20个字符", "输入验证", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 验证教室名称格式
        if (name.length() > 50) {
            JOptionPane.showMessageDialog(this, "教室名称不能超过50个字符", "输入验证", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            int floor = Integer.parseInt(floorText);
            int capacity = Integer.parseInt(capacityText);
            
            if (floor < 1 || floor > 50) {
                JOptionPane.showMessageDialog(this, "楼层必须在1-50之间", "输入验证", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            if (capacity < 1 || capacity > 500) {
                JOptionPane.showMessageDialog(this, "容量必须在1-500之间", "输入验证", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String buildingId = ((String) buildingCombo.getSelectedItem()).split(" - ")[0];
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(
                     "INSERT INTO classroom_info (classroom_id, classroom_name, building_id, floor, capacity) VALUES (?, ?, ?, ?, ?)")) {
                pstmt.setString(1, id);
                pstmt.setString(2, name);
                pstmt.setString(3, buildingId);
                pstmt.setInt(4, floor);
                pstmt.setInt(5, capacity);
                
                int result = pstmt.executeUpdate();
                if (result > 0) {
                    System.out.println("教室管理: 成功添加教室 - " + id + " (" + name + ")");
                    JOptionPane.showMessageDialog(this, "教室添加成功！\n教室编号: " + id + "\n教室名称: " + name, "添加成功", JOptionPane.INFORMATION_MESSAGE);
                    clearFields();
                    loadData();
                } else {
                    JOptionPane.showMessageDialog(this, "添加失败，请重试", "操作失败", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "楼层和容量必须为有效的数字", "输入验证", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            e.printStackTrace();
            String errorMsg = e.getMessage();
            if (errorMsg.contains("Duplicate entry")) {
                JOptionPane.showMessageDialog(this, "教室编号 '" + id + "' 已存在，请使用其他编号", "重复数据", JOptionPane.ERROR_MESSAGE);
            } else if (errorMsg.contains("foreign key constraint")) {
                JOptionPane.showMessageDialog(this, "选择的楼宇不存在，请重新选择", "外键约束", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "添加失败: " + errorMsg, "数据库错误", JOptionPane.ERROR_MESSAGE);
            }
            System.err.println("教室管理: 添加教室失败 - " + errorMsg);
        }
    }
    
    private void updateClassroom() {
        int selectedRow = classroomTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要修改的教室", "选择提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String floorText = floorField.getText().trim();
        String capacityText = capacityField.getText().trim();
        
        // 验证必填字段
        if (id.isEmpty() || name.isEmpty() || floorText.isEmpty() || capacityText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请填写所有必填字段", "输入验证", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 验证楼宇选择
        if (buildingCombo.getSelectedItem() == null || buildingCombo.getSelectedItem().toString().contains("请先添加") || buildingCombo.getSelectedItem().toString().contains("加载失败")) {
            JOptionPane.showMessageDialog(this, "请选择有效的楼宇", "楼宇验证", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            int floor = Integer.parseInt(floorText);
            int capacity = Integer.parseInt(capacityText);
            
            if (floor < 1 || floor > 50) {
                JOptionPane.showMessageDialog(this, "楼层必须在1-50之间", "输入验证", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            if (capacity < 1 || capacity > 500) {
                JOptionPane.showMessageDialog(this, "容量必须在1-500之间", "输入验证", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String buildingId = ((String) buildingCombo.getSelectedItem()).split(" - ")[0];
            String originalId = (String) tableModel.getValueAt(selectedRow, 0);
            
            // 确认修改操作
            int confirm = JOptionPane.showConfirmDialog(this, 
                "确定要修改教室信息吗？\n原编号: " + originalId + "\n新编号: " + id, 
                "确认修改", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(
                     "UPDATE classroom_info SET classroom_id = ?, classroom_name = ?, building_id = ?, floor = ?, capacity = ? WHERE classroom_id = ?")) {
                pstmt.setString(1, id);
                pstmt.setString(2, name);
                pstmt.setString(3, buildingId);
                pstmt.setInt(4, floor);
                pstmt.setInt(5, capacity);
                pstmt.setString(6, originalId);
                
                int result = pstmt.executeUpdate();
                if (result > 0) {
                    System.out.println("教室管理: 成功修改教室 - " + originalId + " -> " + id);
                    JOptionPane.showMessageDialog(this, "教室信息修改成功！", "修改成功", JOptionPane.INFORMATION_MESSAGE);
                    clearFields();
                    loadData();
                } else {
                    JOptionPane.showMessageDialog(this, "修改失败，教室可能已被删除", "操作失败", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "楼层和容量必须为有效的数字", "输入验证", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            e.printStackTrace();
            String errorMsg = e.getMessage();
            if (errorMsg.contains("Duplicate entry")) {
                JOptionPane.showMessageDialog(this, "教室编号 '" + id + "' 已存在，请使用其他编号", "重复数据", JOptionPane.ERROR_MESSAGE);
            } else if (errorMsg.contains("foreign key constraint")) {
                JOptionPane.showMessageDialog(this, "选择的楼宇不存在，请重新选择", "外键约束", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "修改失败: " + errorMsg, "数据库错误", JOptionPane.ERROR_MESSAGE);
            }
            System.err.println("教室管理: 修改教室失败 - " + errorMsg);
        }
    }
    
    private void deleteClassroom() {
        int selectedRow = classroomTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要删除的教室", "选择提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String classroomId = (String) tableModel.getValueAt(selectedRow, 0);
        String classroomName = (String) tableModel.getValueAt(selectedRow, 1);
        
        // 检查是否存在关联数据
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT COUNT(*) FROM reservation_info WHERE classroom_id = ?")) {
            pstmt.setString(1, classroomId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                JOptionPane.showMessageDialog(this, 
                    "删除失败！\n教室 " + classroomId + " (" + classroomName + ") 存在 " + rs.getInt(1) + " 条预约记录。\n请先处理相关预约后再删除教室。", 
                    "关联数据检查", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "检查关联数据时发生错误: " + e.getMessage(), "数据库错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // 确认删除操作
        int confirm = JOptionPane.showConfirmDialog(this, 
            "确定要删除教室吗？\n教室编号: " + classroomId + "\n教室名称: " + classroomName + "\n\n此操作不可撤销！", 
            "确认删除", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement("DELETE FROM classroom_info WHERE classroom_id = ?")) {
                pstmt.setString(1, classroomId);
                
                int result = pstmt.executeUpdate();
                if (result > 0) {
                    System.out.println("教室管理: 成功删除教室 - " + classroomId + " (" + classroomName + ")");
                    JOptionPane.showMessageDialog(this, "教室删除成功！\n教室编号: " + classroomId + "\n教室名称: " + classroomName, "删除成功", JOptionPane.INFORMATION_MESSAGE);
                    clearFields();
                    loadData();
                } else {
                    JOptionPane.showMessageDialog(this, "删除失败，教室可能已被删除", "操作失败", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException e) {
                e.printStackTrace();
                String errorMsg = e.getMessage();
                JOptionPane.showMessageDialog(this, "删除失败: " + errorMsg, "数据库错误", JOptionPane.ERROR_MESSAGE);
                System.err.println("教室管理: 删除教室失败 - " + errorMsg);
            }
        }
    }
    
    private void loadSelectedClassroom() {
        int selectedRow = classroomTable.getSelectedRow();
        if (selectedRow != -1) {
            idField.setText((String) tableModel.getValueAt(selectedRow, 0));
            nameField.setText((String) tableModel.getValueAt(selectedRow, 1));
            floorField.setText(tableModel.getValueAt(selectedRow, 3).toString());
            capacityField.setText(tableModel.getValueAt(selectedRow, 4).toString());
            
            // 设置楼宇选择
            String buildingName = (String) tableModel.getValueAt(selectedRow, 2);
            for (int i = 0; i < buildingCombo.getItemCount(); i++) {
                String item = (String) buildingCombo.getItemAt(i);
                if (item.contains(buildingName)) {
                    buildingCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
    }
    
    private void clearFields() {
        idField.setText("");
        nameField.setText("");
        floorField.setText("");
        capacityField.setText("");
        buildingCombo.setSelectedIndex(-1);
        classroomTable.clearSelection();
    }
}

class MajorManagementPanel extends JPanel {
    public MajorManagementPanel() {
        setLayout(new BorderLayout());
        add(new JLabel("专业管理功能开发中..."), BorderLayout.CENTER);
    }
}

class ClassManagementPanel extends JPanel {
    public ClassManagementPanel() {
        setLayout(new BorderLayout());
        add(new JLabel("班级管理功能开发中..."), BorderLayout.CENTER);
    }
}

package disaster;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;

public class DisasteraApplication extends JFrame {
	
    private static final int MAX_RECORDS = 100;
    private disaster[] disasterList;
    private int count;

    private disasterQueue dispatchQueue;
    private ActionStack actionStack;
    private DisasterBST disasterBST;

    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel statusLabel;
    private JTextField searchField;
    private JComboBox<String> sortCombo;

    public DisasteraApplication() {
        disasterList = new disaster[MAX_RECORDS];
        count = FileManager.loadDisasters(disasterList);

        dispatchQueue = new disasterQueue();
        actionStack = new ActionStack();
        disasterBST = new DisasterBST();

        rebuildStructures();

        setTitle("Disasterá - Global Disaster Response System");
        setSize(960, 540);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // Top Panel
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 4, 10));

        JLabel titleLabel = new JLabel("Disasterá | Global Disaster Management");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        topPanel.add(titleLabel, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        searchField = new JTextField(14);
        JButton btnLinearSearch = new JButton("Linear Search");
        JButton btnBinarySearch = new JButton("Binary Search (ID)");
        JButton btnBSTLookup = new JButton("BST Lookup (ID)");
        JButton btnReset = new JButton("Show All");

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(btnLinearSearch);
        searchPanel.add(btnBinarySearch);
        searchPanel.add(btnBSTLookup);
        searchPanel.add(btnReset);
        topPanel.add(searchPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Center Table
        String[] columns = {"ID", "Type", "Country", "Location", "Severity (1-10)", "Affected", "Status", "Date"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        table.setRowHeight(22);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        add(scrollPane, BorderLayout.CENTER);

        // Right Buttons Panel
        JPanel sidePanel = new JPanel();
        sidePanel.setLayout(new GridLayout(9, 1, 5, 6));
        sidePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        sidePanel.setPreferredSize(new Dimension(190, 0));

        JButton btnAdd = new JButton("Add Disaster");
        JButton btnDelete = new JButton("Delete Selected");
        JButton btnDispatch = new JButton("Dispatch Next (Queue)");
        JButton btnResolve = new JButton("Mark Resolved");
        JButton btnUndo = new JButton("Undo Last (Stack)");
        JButton btnViewQueue = new JButton("View Pending Queue");
        JButton btnViewHistory = new JButton("View Action Stack");
        JButton btnExport = new JButton("Export Report (.txt)");

        sortCombo = new JComboBox<String>(new String[]{
            "Sort: Select...",
            "Bubble Sort (Severity)",
            "Bubble Sort (ID)",
            "Insertion Sort (Affected)",
            "Insertion Sort (Date)"
        });

        sidePanel.add(btnAdd);
        sidePanel.add(btnDelete);
        sidePanel.add(btnDispatch);
        sidePanel.add(btnResolve);
        sidePanel.add(btnUndo);
        sidePanel.add(btnViewQueue);
        sidePanel.add(btnViewHistory);
        sidePanel.add(btnExport);
        sidePanel.add(sortCombo);

        add(sidePanel, BorderLayout.EAST);

        // Bottom Status Bar
        statusLabel = new JLabel(" Ready. Loaded " + count + " records from disasters.txt");
        statusLabel.setBorder(BorderFactory.createEtchedBorder());
        add(statusLabel, BorderLayout.SOUTH);

        refreshTable(disasterList, count);

        // Button Actions
        btnAdd.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                addDisasterDialog();
            }
        });

        btnDelete.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deleteSelected();
            }
        });

        btnDispatch.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispatchNextFromQueue();
            }
        });

        btnResolve.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                markSelectedResolved();
            }
        });

        btnUndo.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                undoLastAction();
            }
        });

        btnViewQueue.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(null, dispatchQueue.getQueueSummary(),
                        "Pending Dispatch Queue (" + dispatchQueue.size() + ")",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });

        btnViewHistory.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(null, actionStack.getHistoryText(),
                        "Action History Stack (" + actionStack.size() + ")",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });

        btnBSTLookup.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                bstLookupDialog();
            }
        });

        btnExport.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                exportReport();
            }
        });

        btnLinearSearch.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String kw = searchField.getText().trim();
                if (kw.equals("")) {
                    refreshTable(disasterList, count);
                    statusLabel.setText(" Showing all records.");
                    return;
                }
                disaster[] found = SortSearchUtil.linearSearch(disasterList, count, kw);
                refreshTable(found, found.length);
                statusLabel.setText(" Linear Search for '" + kw + "': " + found.length + " match(es).");
            }
        });

        btnBinarySearch.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String id = searchField.getText().trim();
                if (id.equals("")) {
                    JOptionPane.showMessageDialog(null, "Enter an exact Disaster ID (e.g., D101).");
                    return;
                }
                disaster found = SortSearchUtil.binarySearchById(disasterList, count, id);
                if (found != null) {
                    disaster[] one = {found};
                    refreshTable(one, 1);
                    statusLabel.setText(" Binary Search found: " + found.getId());
                } else {
                    JOptionPane.showMessageDialog(null, "No disaster found with ID: " + id);
                    statusLabel.setText(" Binary Search: ID '" + id + "' not found.");
                }
            }
        });

        btnReset.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                searchField.setText("");
                refreshTable(disasterList, count);
                statusLabel.setText(" Showing all " + count + " records.");
            }
        });

        sortCombo.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int idx = sortCombo.getSelectedIndex();
                if (idx == 1) {
                    SortSearchUtil.bubbleSortBySeverityDesc(disasterList, count);
                    statusLabel.setText(" Sorted using Bubble Sort (Severity High to Low).");
                } else if (idx == 2) {
                    SortSearchUtil.bubbleSortByIdAsc(disasterList, count);
                    statusLabel.setText(" Sorted using Bubble Sort (ID Ascending).");
                } else if (idx == 3) {
                    SortSearchUtil.insertionSortByAffectedDesc(disasterList, count);
                    statusLabel.setText(" Sorted using Insertion Sort (Affected People High to Low).");
                } else if (idx == 4) {
                    SortSearchUtil.insertionSortByDateDesc(disasterList, count);
                    statusLabel.setText(" Sorted using Insertion Sort (Newest Date First).");
                }
                refreshTable(disasterList, count);
            }
        });
    }

    private void rebuildStructures() {
        dispatchQueue.clear();
        disasterBST.clear();
        for (int i = 0; i < count; i++) {
            disasterBST.insert(disasterList[i]);
            if (disasterList[i].getStatus().equalsIgnoreCase("Pending")) {
                dispatchQueue.enqueue(disasterList[i]);
            }
        }
    }

    private void refreshTable(disaster[] arr, int size) {
        tableModel.setRowCount(0);
        for (int i = 0; i < size; i++) {
            disaster d = arr[i];
            tableModel.addRow(new Object[]{
                d.getId(), d.getType(), d.getCountry(), d.getLocation(),
                d.getSeverity(), d.getAffectedPeople(), d.getStatus(), d.getDate()
            });
        }
    }

    private void saveAndRefresh() {
        rebuildStructures();
        refreshTable(disasterList, count);
    }

    private int findIndexById(String id) {
        for (int i = 0; i < count; i++) {
            if (disasterList[i].getId().equalsIgnoreCase(id)) {
                return i;
            }
        }
        return -1;
    }

    private void removeAtIndex(int index) {
        if (index < 0 || index >= count) return;
        for (int i = index; i < count - 1; i++) {
            disasterList[i] = disasterList[i + 1];
        }
        disasterList[count - 1] = null;
        count--;
    }

    private void addDisasterDialog() {
        if (count >= MAX_RECORDS) {
            JOptionPane.showMessageDialog(this, "Maximum capacity reached (" + MAX_RECORDS + ").");
            return;
        }

        JTextField tfId = new JTextField();
        String[] types = {"Earthquake", "Flood", "Wildfire", "Typhoon", "Tsunami", "Volcano", "Landslide", "Drought"};
        JComboBox<String> cbType = new JComboBox<String>(types);
        JTextField tfCountry = new JTextField();
        JTextField tfLocation = new JTextField();
        JTextField tfSeverity = new JTextField("5");
        JTextField tfAffected = new JTextField("100");
        JTextField tfDate = new JTextField("2026-12-31");

        Object[] fields = {
            "Disaster ID (e.g. D109):", tfId,
            "Type:", cbType,
            "Country:", tfCountry,
            "Location/City:", tfLocation,
            "Severity (1-10):", tfSeverity,
            "Affected People:", tfAffected,
            "Date (YYYY-MM-DD):", tfDate
        };

        int opt = JOptionPane.showConfirmDialog(this, fields, "Add New Disaster", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            try {
                String id = tfId.getText().trim().toUpperCase();
                if (id.equals("")) {
                    JOptionPane.showMessageDialog(this, "ID cannot be empty.");
                    return;
                }
                if (disasterBST.search(id) != null) {
                    JOptionPane.showMessageDialog(this, "Disaster ID already exists!");
                    return;
                }
                int sev = Integer.parseInt(tfSeverity.getText().trim());
                int aff = Integer.parseInt(tfAffected.getText().trim());
                if (sev < 1 || sev > 10) {
                    JOptionPane.showMessageDialog(this, "Severity must be between 1 and 10.");
                    return;
                }

                disaster d = new disaster(id, (String) cbType.getSelectedItem(),
                        tfCountry.getText().trim(), tfLocation.getText().trim(),
                        sev, aff, "Pending", tfDate.getText().trim());
                disasterList[count] = d;
                count++;
                actionStack.push(new ActionStack.ActionRecord("ADD", d, null));
                saveAndRefresh();
                statusLabel.setText(" Added " + id + " and enqueued to Dispatch Queue.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input. Check severity and affected numbers.");
            }
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a disaster row first.");
            return;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        int idx = findIndexById(id);
        if (idx >= 0) {
            int confirm = JOptionPane.showConfirmDialog(this, "Delete " + id + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                disaster target = disasterList[idx];
                removeAtIndex(idx);
                actionStack.push(new ActionStack.ActionRecord("DELETE", target, target.getStatus()));
                saveAndRefresh();
                statusLabel.setText(" Deleted " + id + ".");
            }
        }
    }

    private void dispatchNextFromQueue() {
        disaster next = dispatchQueue.dequeue();
        if (next == null) {
            JOptionPane.showMessageDialog(this, "No pending disasters in the dispatch queue.");
            return;
        }
        String prev = next.getStatus();
        next.setStatus("Dispatched");
        actionStack.push(new ActionStack.ActionRecord("DISPATCH", next, prev));
        saveAndRefresh();
        JOptionPane.showMessageDialog(this, "Dispatched rescue team to:\n" + next.toString());
        statusLabel.setText(" Dispatched " + next.getId() + " (FIFO Queue).");
    }

    private void markSelectedResolved() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a disaster row first.");
            return;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        disaster target = disasterBST.search(id);
        if (target != null) {
            String prev = target.getStatus();
            target.setStatus("Resolved");
            actionStack.push(new ActionStack.ActionRecord("RESOLVE", target, prev));
            saveAndRefresh();
            statusLabel.setText(" Marked " + id + " as Resolved.");
        }
    }

    private void undoLastAction() {
        ActionStack.ActionRecord last = actionStack.pop();
        if (last == null) {
            JOptionPane.showMessageDialog(this, "Nothing to undo.");
            return;
        }
        if (last.actionType.equals("ADD")) {
            int idx = findIndexById(last.item.getId());
            if (idx >= 0) removeAtIndex(idx);
        } else if (last.actionType.equals("DELETE")) {
            if (count < MAX_RECORDS) {
                disasterList[count] = last.item;
                count++;
            }
        } else if (last.actionType.equals("DISPATCH") || last.actionType.equals("RESOLVE")) {
            last.item.setStatus(last.previousStatus);
        }
        saveAndRefresh();
        statusLabel.setText(" Undid action: " + last.toString());
    }

    private void bstLookupDialog() {
        String id = JOptionPane.showInputDialog(this, "Enter Disaster ID for BST Lookup (e.g., D103):");
        if (id == null || id.trim().equals("")) return;
        disaster found = disasterBST.search(id.trim());
        if (found != null) {
            JOptionPane.showMessageDialog(this,
                    "Found in BST:\nID: " + found.getId()
                    + "\nType: " + found.getType()
                    + "\nLocation: " + found.getLocation() + ", " + found.getCountry()
                    + "\nSeverity: " + found.getSeverity() + "/10"
                    + "\nAffected: " + found.getAffectedPeople()
                    + "\nStatus: " + found.getStatus()
                    + "\nDate: " + found.getDate(),
                    "BST Search Result", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "ID '" + id + "' not found in BST.");
        }
    }

    private void exportReport() {
    	//save any changes to input file
    	FileManager.saveDisasters(disasterList, count);
    	
    	
        boolean ok = FileManager.exportReport(disasterList, count, "disastera_report.txt");
        if (ok) {
            JOptionPane.showMessageDialog(this, "Report saved to disastera_report.txt");
            statusLabel.setText(" Exported disastera_report.txt");
        } else {
            JOptionPane.showMessageDialog(this, "Failed to export report.");
        }
    }

    public static void main(String[] args) {
        DisasteraApplication app = new DisasteraApplication();
        app.setVisible(true);
    }
}
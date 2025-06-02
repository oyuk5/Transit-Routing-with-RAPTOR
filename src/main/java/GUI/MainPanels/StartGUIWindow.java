package GUI.MainPanels;

import java.io.File;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;

import DB.DBManager;
import DB.ProcessZip.ZipToDatabase;
import DB.schema.GTFSDatabaseCreator;

public class StartGUIWindow {
    private JLabel statusLabel;
    private boolean isDataLoaded = false;
    private GTFSDatabaseCreator gtfsDatabaseCreator;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            StartGUIWindow startGUI = new StartGUIWindow();
            startGUI.initComponents();

        });

    }

    private void initComponents() {

        JFrame frame = new JFrame("Upload GTFS file");
        frame.setSize(300, 200);
        frame.setMinimumSize(frame.getSize());
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel mainPanel = new JPanel();

        JPanel isOfflinePanel = new JPanel();
        JRadioButton offline = new JRadioButton("offline");
        JRadioButton online = new JRadioButton("online");

        offline.setSelected(true);

        ButtonGroup group = new ButtonGroup();
        group.add(offline);
        group.add(online);

        isOfflinePanel.add(offline);
        isOfflinePanel.add(online);
        mainPanel.add(isOfflinePanel);

        mainPanel.add(Box.createVerticalStrut(10));

        JPanel gtfsPanel = new JPanel();
        gtfsPanel.setLayout(new BoxLayout(gtfsPanel, BoxLayout.Y_AXIS));
        gtfsPanel.setBorder(BorderFactory.createTitledBorder("GTFS Data Import"));

        JButton importButton = new JButton("Import GTFS Data");
        importButton.addActionListener(e -> importGTFSData(gtfsPanel));
        gtfsPanel.add(importButton);

        statusLabel = new JLabel("No GTFS data loaded");
        gtfsPanel.add(Box.createVerticalStrut(5));
        gtfsPanel.add(statusLabel);

        mainPanel.add(gtfsPanel);

        mainPanel.add(Box.createVerticalStrut(10));

        JButton continueButton = new JButton("Continue to map");
        continueButton.addActionListener(e -> {
            if (isDataLoaded) {
                MapWindow mapWindow = new MapWindow();
                mapWindow.initGUI(online.isSelected());
                frame.dispose();
            } else {
                showError(gtfsPanel, "GTFS data has not been imported yet. Please import it first");

            }
        });
        mainPanel.add(continueButton);

        frame.add(mainPanel);
        frame.setVisible(true);

    }

    private void importGTFSData(JPanel parentPanel) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select GTFS Data File");
        fileChooser.setFileFilter(new FileNameExtensionFilter("ZIP files", "zip"));
        fileChooser.setCurrentDirectory(new File("."));
        int result = fileChooser.showOpenDialog(parentPanel);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            statusLabel.setText("Importing GTFS data...");

            try {
                DBManager db = new DBManager();
                db.clearDataInAllTables();
                gtfsDatabaseCreator = new GTFSDatabaseCreator();
                try {
                    gtfsDatabaseCreator.createAllTables();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                new ZipToDatabase(selectedFile.getAbsolutePath());
                SwingUtilities.invokeLater(() -> {
                    statusLabel.setText("GTFS data imported successfully!");
                    JOptionPane.showMessageDialog(parentPanel,
                            "GTFS data has been successfully imported.",
                            "Import Successful",
                            JOptionPane.INFORMATION_MESSAGE);
                    isDataLoaded = true;
                    try {
                    } catch (Exception e) {
                        e.printStackTrace();
                        JOptionPane.showMessageDialog(null, "Failed to initialize RaptorBuild: " + e.getMessage(),
                                "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                });
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> {
                    statusLabel.setText("Failed to import GTFS data");
                    showError(parentPanel, "Failed to import GTFS data: " + ex.getMessage());
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    statusLabel.setText("Failed to import GTFS data");
                    showError(parentPanel, "NonSQL error: " + e.getMessage());
                });
            }

        }
    }

    private void showError(JPanel parent, String message) {
        JOptionPane.showMessageDialog(parent,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}

package GUI;

import businesslogic.SelectionPolicy;
import businesslogic.SimulationManager;
import log.LogWriter;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class SimulationFrame extends JFrame {
    private JTextField txtMaxServers;
    private JTextField txtNumberOfTasks;
    private JTextField txtMaxSimulationTime;
    private JTextField txtMinArrivalTime;
    private JTextField txtMaxArrivalTime;
    private JTextField txtMinServiceTime;
    private JTextField txtMaxServiceTime;
    private JComboBox<SelectionPolicy> comboPolicy;
    private JButton startButton;
    private JTextArea logArea;

    public SimulationFrame() {
        super("Simulation");
        setSize(600, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel configPanel = new JPanel(new GridLayout(10, 2, 5, 5));
        configPanel.setBorder(BorderFactory.createTitledBorder("Inputs"));

        configPanel.add(new JLabel("Q:"));
        txtMaxServers = new JTextField("2");
        configPanel.add(txtMaxServers);

        configPanel.add(new JLabel("N:"));
        txtNumberOfTasks = new JTextField("4");
        configPanel.add(txtNumberOfTasks);

        configPanel.add(new JLabel("MAX_SIMULATION:"));
        txtMaxSimulationTime = new JTextField("60");
        configPanel.add(txtMaxSimulationTime);

        configPanel.add(new JLabel("MIN_ARRIVAL:"));
        txtMinArrivalTime = new JTextField("2");
        configPanel.add(txtMinArrivalTime);

        configPanel.add(new JLabel("MAX_ARRIVAL:"));
        txtMaxArrivalTime = new JTextField("30");
        configPanel.add(txtMaxArrivalTime);

        configPanel.add(new JLabel("MIN_SERVICE:"));
        txtMinServiceTime = new JTextField("2");
        configPanel.add(txtMinServiceTime);

        configPanel.add(new JLabel("MAX_SERVICE:"));
        txtMaxServiceTime = new JTextField("4");
        configPanel.add(txtMaxServiceTime);

        configPanel.add(new JLabel("POLICY:"));
        comboPolicy = new JComboBox<>(SelectionPolicy.values());
        configPanel.add(comboPolicy);

        configPanel.add(new JLabel("LOG FILE:"));
        JButton selectLogFileButton = new JButton("SELECT");
        selectLogFileButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                LogWriter.initializeFromUserChoice(SimulationFrame.this);
            }
        });
        configPanel.add(selectLogFileButton);

        add(configPanel, BorderLayout.NORTH);


        logArea = new JTextArea();
        logArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("SIMULATION EXTRACT:"));
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        startButton = new JButton("START");
        buttonPanel.add(startButton);
        add(buttonPanel, BorderLayout.SOUTH);

        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startSimulation();
            }
        });
    }

    private void startSimulation() {
        try {
            int maxServers = Integer.parseInt(txtMaxServers.getText());
            int numberOfTasks = Integer.parseInt(txtNumberOfTasks.getText());
            int maxSimulationTime = Integer.parseInt(txtMaxSimulationTime.getText());
            int minArrivalTime = Integer.parseInt(txtMinArrivalTime.getText());
            int maxArrivalTime = Integer.parseInt(txtMaxArrivalTime.getText());
            int minServiceTime = Integer.parseInt(txtMinServiceTime.getText());
            int maxServiceTime = Integer.parseInt(txtMaxServiceTime.getText());
            SelectionPolicy policy = (SelectionPolicy) comboPolicy.getSelectedItem();

            logArea.setText("");

            SimulationManager manager = new SimulationManager(
                    maxServers, numberOfTasks, maxSimulationTime,
                    minArrivalTime, maxArrivalTime,
                    minServiceTime, maxServiceTime,
                    policy, logArea
            );
            Thread simulationThread = new Thread(manager);
            simulationThread.start();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid Input", "ERROR", JOptionPane.ERROR_MESSAGE);
        }
    }
}

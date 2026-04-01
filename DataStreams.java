import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

public class DataStreams extends JFrame {
    private JTextArea originalTextArea;
    private JTextArea filteredTextArea;
    private JTextField searchField;
    private JButton loadButton;
    private JButton searchButton;
    private JButton quitButton;
    private Path loadedFile;

    public DataStreams() {
        setTitle("File Search GUI");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Top panel for controls
        JPanel topPanel = new JPanel();
        loadButton = new JButton("Load File");
        searchButton = new JButton("Search");
        searchButton.setEnabled(false);
        quitButton = new JButton("Quit");
        searchField = new JTextField(20);
        topPanel.add(loadButton);
        topPanel.add(new JLabel("Search String:"));
        topPanel.add(searchField);
        topPanel.add(searchButton);
        topPanel.add(quitButton);
        add(topPanel, BorderLayout.NORTH);

        originalTextArea = new JTextArea();
        filteredTextArea = new JTextArea();
        JScrollPane leftScroll = new JScrollPane(originalTextArea);
        JScrollPane rightScroll = new JScrollPane(filteredTextArea);
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftScroll, rightScroll);
        splitPane.setResizeWeight(0.5);
        add(splitPane, BorderLayout.CENTER);

        // Event listeners
        loadButton.addActionListener(e -> loadFile());
        searchButton.addActionListener(e -> searchFile());
        quitButton.addActionListener(e -> System.exit(0));

        pack();
        setVisible(true);
    }

    private void loadFile() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            loadedFile = chooser.getSelectedFile().toPath();
            try {
                List<String> lines = Files.readAllLines(loadedFile);
                originalTextArea.setText(String.join("\n", lines));
                searchButton.setEnabled(true);
                filteredTextArea.setText("");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error loading file: " + ex.getMessage());
            }
        }
    }

    private void searchFile() {
        String searchString = searchField.getText();
        if (searchString.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a search string.");
            return;
        }
        try (var lines = Files.lines(loadedFile)) {
            List<String> filteredLines = lines
                    .filter(line -> line.contains(searchString))
                    .collect(Collectors.toList());
            filteredTextArea.setText(String.join("\n", filteredLines));
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error searching file: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(DataStreams::new);
    }
}

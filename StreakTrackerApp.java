import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import javax.swing.*;

public class StreakTrackerApp extends JFrame {
    private int totalDays;
    private boolean[] completedDays;
    private JButton[] dayButtons;
    private JLabel streakLabel;
    private JLabel totalLabel;
    private JPanel gridPanel;
    private final String DATA_FILE = "streak_data.txt";
    
    // Colors similar to GitHub
    private final Color EMPTY_COLOR = new Color(235, 237, 240);
    private final Color COMPLETED_COLOR = new Color(216, 17, 89); // Red for completed
    private final Color HOVER_COLOR = new Color(155, 233, 168);
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Use default look and feel
        }
        
        SwingUtilities.invokeLater(() -> {
            // Ask user for number of days
            String input = JOptionPane.showInputDialog(
                null, 
                "How many days do you want to track?\n(Recommended: 30, 90, 365)",
                "Streak Tracker Setup",
                JOptionPane.QUESTION_MESSAGE
            );
            
            int days = 30; // default
            try {
                if (input != null && !input.trim().isEmpty()) {
                    days = Integer.parseInt(input.trim());
                    if (days < 1 || days > 1000) {
                        days = 30;
                        JOptionPane.showMessageDialog(null, "Invalid input. Using 30 days default.");
                    }
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Invalid input. Using 30 days default.");
            }
            
            new StreakTrackerApp(days).setVisible(true);
        });
    }
    
    public StreakTrackerApp(int totalDays) {
        this.totalDays = totalDays;
        this.completedDays = new boolean[totalDays];
        this.dayButtons = new JButton[totalDays];
        
        loadData();
        initializeUI();
    }
    
    private void initializeUI() {
        setTitle("🔥 Personal Streak Tracker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBackground(Color.WHITE);
        
        // Main panel with padding
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);
        
        // Header panel
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Grid panel
        gridPanel = createGridPanel();
        JScrollPane scrollPane = new JScrollPane(gridPanel);
        scrollPane.setBorder(null);
        scrollPane.setBackground(Color.WHITE);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Control panel
        JPanel controlPanel = createControlPanel();
        mainPanel.add(controlPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // Set size based on grid
        int cols = calculateColumns();
        int rows = (int) Math.ceil((double) totalDays / cols);
        int width = Math.min(cols * 25 + 100, 1200);
        int height = Math.min(rows * 25 + 200, 800);
        setSize(width, height);
        setLocationRelativeTo(null);
        
        updateStreakDisplay();
    }
    
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        // Title
        JLabel titleLabel = new JLabel("Personal Streak Tracker", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(36, 41, 46));
        
        // Streak info
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 5));
        statsPanel.setBackground(Color.WHITE);
        
        streakLabel = new JLabel("🔥 Current Streak: 0 days");
        streakLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        streakLabel.setForeground(new Color(216, 17, 89));
        
        totalLabel = new JLabel("📊 Total: 0/" + totalDays + " days");
        totalLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        totalLabel.setForeground(new Color(88, 96, 105));
        
        statsPanel.add(streakLabel);
        statsPanel.add(totalLabel);
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(statsPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createGridPanel() {
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(Color.WHITE);
        
        // Calculate grid dimensions
        int cols = calculateColumns();
        int rows = (int) Math.ceil((double) totalDays / cols);
        
        JPanel grid = new JPanel(new GridLayout(rows, cols, 2, 2));
        grid.setBackground(Color.WHITE);
        grid.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Create day buttons
        for (int i = 0; i < totalDays; i++) {
            JButton dayButton = new JButton();
            dayButton.setPreferredSize(new Dimension(20, 20));
            dayButton.setBorder(BorderFactory.createLineBorder(new Color(225, 228, 232), 1));
            dayButton.setBackground(EMPTY_COLOR);
            dayButton.setOpaque(true);
            dayButton.setFocusPainted(false);
            dayButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            // Tooltip
            dayButton.setToolTipText("Day " + (i + 1) + (completedDays[i] ? " - Completed ✓" : " - Click to mark complete"));
            
            // Hover effect
            final int index = i;
            dayButton.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (!completedDays[index]) {
                        dayButton.setBackground(HOVER_COLOR);
                    }
                }
                
                @Override
                public void mouseExited(MouseEvent e) {
                    dayButton.setBackground(completedDays[index] ? COMPLETED_COLOR : EMPTY_COLOR);
                }
            });
            
            // Click action
            dayButton.addActionListener(e -> toggleDay(index));
            
            dayButtons[i] = dayButton;
            grid.add(dayButton);
            
            // Update button appearance
            updateButtonAppearance(i);
        }
        
        // Fill empty slots if needed
        int totalSlots = rows * cols;
        for (int i = totalDays; i < totalSlots; i++) {
            JPanel emptyPanel = new JPanel();
            emptyPanel.setBackground(Color.WHITE);
            grid.add(emptyPanel);
        }
        
        container.add(grid, BorderLayout.CENTER);
        return container;
    }
    
    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        
        // Reset button
        JButton resetButton = new JButton("🗑️ Reset All");
        styleControlButton(resetButton, new Color(220, 53, 69));
        resetButton.addActionListener(e -> resetAll());
        
        // Mark today button
        JButton markTodayButton = new JButton("✅ Mark Today");
        styleControlButton(markTodayButton, new Color(40, 167, 69));
        markTodayButton.addActionListener(e -> markToday());
        
        // Info button
        JButton infoButton = new JButton("ℹ️ Info");
        styleControlButton(infoButton, new Color(108, 117, 125));
        infoButton.addActionListener(e -> showInfo());
        
        panel.add(markTodayButton);
        panel.add(resetButton);
        panel.add(infoButton);
        
        return panel;
    }
    
    private void styleControlButton(JButton button, Color bgColor) {
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
    
    private int calculateColumns() {
        if (totalDays <= 30) return Math.min(totalDays, 10);
        if (totalDays <= 90) return 15;
        if (totalDays <= 180) return 20;
        return 25; // For yearly view
    }
    
    private void toggleDay(int dayIndex) {
        completedDays[dayIndex] = !completedDays[dayIndex];
        updateButtonAppearance(dayIndex);
        updateStreakDisplay();
        saveData();
    }
    
    private void updateButtonAppearance(int dayIndex) {
        JButton button = dayButtons[dayIndex];
        if (completedDays[dayIndex]) {
            button.setBackground(COMPLETED_COLOR);
            button.setToolTipText("Day " + (dayIndex + 1) + " - Completed ✓ (Click to unmark)");
        } else {
            button.setBackground(EMPTY_COLOR);
            button.setToolTipText("Day " + (dayIndex + 1) + " - Click to mark complete");
        }
    }
    
    private void updateStreakDisplay() {
        int currentStreak = calculateCurrentStreak();
        int totalCompleted = 0;
        
        for (boolean completed : completedDays) {
            if (completed) totalCompleted++;
        }
        
        streakLabel.setText("🔥 Current Streak: " + currentStreak + " days");
        totalLabel.setText("📊 Total: " + totalCompleted + "/" + totalDays + " days");
    }
    
    private int calculateCurrentStreak() {
        int streak = 0;
        // Calculate from the end (most recent days)
        for (int i = totalDays - 1; i >= 0; i--) {
            if (completedDays[i]) {
                streak++;
            } else {
                break;
            }
        }
        return streak;
    }
    
    private void markToday() {
        // Mark the last uncompleted day as today
        for (int i = 0; i < totalDays; i++) {
            if (!completedDays[i]) {
                toggleDay(i);
                break;
            }
        }
    }
    
    private void resetAll() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to reset all progress?\nThis action cannot be undone.",
            "Confirm Reset",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            for (int i = 0; i < totalDays; i++) {
                completedDays[i] = false;
                updateButtonAppearance(i);
            }
            updateStreakDisplay();
            saveData();
            JOptionPane.showMessageDialog(this, "Progress reset! Time to start a new streak! 🚀");
        }
    }
    
    private void showInfo() {
        String message = "Personal Streak Tracker\n\n" +
                "📅 Total Days: " + totalDays + "\n" +
                "✅ Click any square to mark that day complete\n" +
                "🔥 Your streak counts consecutive completed days from the end\n" +
                "💾 Your progress is automatically saved\n\n" +
                "Keep building your streak! 💪";
        
        JOptionPane.showMessageDialog(this, message, "How to Use", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void saveData() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_FILE))) {
            writer.println(totalDays);
            for (boolean completed : completedDays) {
                writer.println(completed);
            }
        } catch (IOException e) {
            System.err.println("Error saving data: " + e.getMessage());
        }
    }
    
    private void loadData() {
        try (BufferedReader reader = new BufferedReader(new FileReader(DATA_FILE))) {
            int savedDays = Integer.parseInt(reader.readLine());
            if (savedDays == totalDays) {
                for (int i = 0; i < totalDays; i++) {
                    completedDays[i] = Boolean.parseBoolean(reader.readLine());
                }
            }
        } catch (IOException | NumberFormatException e) {
            // File doesn't exist or is corrupted, start fresh
            Arrays.fill(completedDays, false);
        }
    }
}

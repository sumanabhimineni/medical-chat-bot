import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.*;


public class MedicalChatbotApp {
    private JFrame frame;
    private JTextArea chatArea;
    private JTextField inputField;
    private JButton sendButton;
    private JPanel buttonPanel;
    private JScrollPane scrollPane;

    // Medical knowledge base
    private static final Map<String, Condition> conditions = new HashMap<>();
    private static final Map<String, List<String>> symptomToConditions = new HashMap<>();

    static {
    // Initialize conditions and symptoms
    addCondition("Common Cold", 
        new String[]{"Runny nose", "Sneezing", "Sore throat", "Cough", "Mild fever"},
        "Rest, drink fluids, over-the-counter cold medicine");
        
    addCondition("Influenza (Flu)", 
        new String[]{"High fever", "Muscle aches", "Fatigue", "Dry cough", "Headache", "Chills"},
        "Antiviral medications, rest, fluids, pain relievers");
        
    addCondition("Migraine", 
        new String[]{"Severe headache", "Nausea", "Sensitivity to light", "Aura"},
        "Pain relievers, triptans, rest in dark room");
        
    addCondition("Allergic Rhinitis", 
        new String[]{"Sneezing", "Itchy eyes", "Runny nose", "Nasal congestion"},
        "Antihistamines, nasal sprays, avoid allergens");
        
    addCondition("Gastroenteritis", 
        new String[]{"Diarrhea", "Nausea", "Vomiting", "Stomach cramps", "Low-grade fever"},
        "Hydration, bland diet, rest");
        
    // Additional conditions and symptoms
    addCondition("Pneumonia", 
        new String[]{"Cough", "Shortness of breath", "Chest pain", "Fatigue", "Fever", "Chills"},
        "Antibiotics (for bacterial pneumonia), rest, fluids, fever relievers");
        
    addCondition("Asthma", 
        new String[]{"Wheezing", "Shortness of breath", "Chest tightness", "Coughing (especially at night or early morning)"},
        "Inhalers (bronchodilators), corticosteroids, avoid triggers");
        
    addCondition("Chickenpox", 
        new String[]{"Itchy rash", "Fever", "Fatigue", "Loss of appetite"},
        "Antihistamines for itching, antiviral medications (for severe cases), calamine lotion");
        
    addCondition("Sinusitis", 
        new String[]{"Facial pain/pressure", "Nasal congestion", "Cough", "Post-nasal drip", "Headache"},
        "Decongestants, nasal saline spray, antibiotics (if bacterial infection)"); 
        
    addCondition("Urinary Tract Infection (UTI)", 
        new String[]{"Painful urination", "Frequent urination", "Cloudy urine", "Lower abdominal pain", "Fever"},
        "Antibiotics, pain relievers, plenty of fluids");
        
    addCondition("Hypertension", 
        new String[]{"Headaches", "Shortness of breath", "Nosebleeds", "Fatigue", "Chest pain (in severe cases)"},
        "Blood pressure medication, lifestyle changes (diet, exercise)");
        
    addCondition("Diabetes", 
        new String[]{"Frequent urination", "Excessive thirst", "Fatigue", "Blurry vision", "Slow-healing wounds"},
        "Insulin therapy, blood sugar management, healthy diet and exercise");
        
    addCondition("Anxiety", 
        new String[]{"Nervousness", "Restlessness", "Fatigue", "Rapid heartbeat", "Sweating", "Difficulty concentrating"},
        "Cognitive behavioral therapy (CBT), medications (antidepressants or benzodiazepines), relaxation techniques");
        
    addCondition("Depression", 
        new String[]{"Persistent sadness", "Loss of interest in activities", "Fatigue", "Sleep disturbances", "Changes in appetite"},
        "Therapy (CBT), antidepressant medications, exercise, social support");
}

    private static void addCondition(String name, String[] symptoms, String treatment) {
        Condition condition = new Condition(name, symptoms, treatment);
        conditions.put(name.toLowerCase(), condition);
        
        for (String symptom : symptoms) {
            symptomToConditions.putIfAbsent(symptom.toLowerCase(), new ArrayList<>());
            symptomToConditions.get(symptom.toLowerCase()).add(name);
        }
    }

    public MedicalChatbotApp() {
        createGUI();
    }

    private void createGUI() {
        // Set up main frame
        frame = new JFrame("Medical Diagnosis Chatbot");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 500);
        frame.setLayout(new BorderLayout());

        // Chat area
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        scrollPane = new JScrollPane(chatArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Input panel
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        
        inputField = new JTextField();
        inputField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        inputField.addActionListener(e -> processInput());
        
        sendButton = new JButton("Send");
        sendButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        sendButton.addActionListener(e -> processInput());
        
        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);

        // Button panel for symptom selection
        buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JScrollPane buttonScroll = new JScrollPane(buttonPanel);
        buttonScroll.setPreferredSize(new Dimension(200, 0));

        // Add components to frame
        frame.add(scrollPane, BorderLayout.CENTER);
        frame.add(inputPanel, BorderLayout.SOUTH);
        frame.add(buttonScroll, BorderLayout.EAST);

        // Initial message
        displayMessage("Medical Chatbot", "Hello! I can help you identify possible medical conditions based on your symptoms.\n\n" +
                      "You can either:\n" +
                      "1. Tell me how you're feeling\n" +
                      "2. Select symptoms from the list\n" +
                      "3. Ask about a specific condition");

        updateSymptomButtons();

        frame.setVisible(true);
    }

    private void processInput() {
        String input = inputField.getText().trim().toLowerCase();
        if (input.isEmpty()) return;
        
        displayMessage("You", input);
        inputField.setText("");
        
        if (input.equals("exit") || input.equals("quit")) {
            displayMessage("Chatbot", "Goodbye! Feel better soon!");
            frame.dispose();
            return;
        }
        
        // Check if asking about a specific condition
        for (String condition : conditions.keySet()) {
            if (input.contains(condition)) {
                displayConditionInfo(conditions.get(condition));
                return;
            }
        }
        
        // Check for symptoms in input
        List<String> matchedSymptoms = new ArrayList<>();
        for (String symptom : symptomToConditions.keySet()) {
            if (input.contains(symptom)) {
                matchedSymptoms.add(symptom);
            }
        }
        
        if (!matchedSymptoms.isEmpty()) {
            analyzeSymptoms(matchedSymptoms);
        } else {
            displayMessage("Chatbot ", "I'm not sure I understand. Could you describe your symptoms more specifically?\n" +
                           "For example: 'I have headache and fever' or 'My stomach hurts'");
        }
    }

    private void analyzeSymptoms(List<String> symptomList) {
        // Find conditions that match the most symptoms
        Map<String, Integer> conditionMatches = new HashMap<>();
        
        for (String symptom : symptomList) {
            for (String condition : symptomToConditions.get(symptom)) {
                conditionMatches.put(condition, conditionMatches.getOrDefault(condition, 0) + 1);
            }
        }
        
        if (conditionMatches.isEmpty()) {
            displayMessage("Chatbot", "I couldn't find any conditions matching those symptoms.");
            return;
        }
        
        // Sort by most matching symptoms
        List<Map.Entry<String, Integer>> sortedConditions = new ArrayList<>(conditionMatches.entrySet());
        sortedConditions.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));
        
        // Display possible conditions
        StringBuilder response = new StringBuilder("Based on your symptoms, possible conditions:\n\n");
        
        for (int i = 0; i < Math.min(3, sortedConditions.size()); i++) {
            String conditionName = sortedConditions.get(i).getKey();
            Condition condition = conditions.get(conditionName.toLowerCase());
            
            response.append(i+1).append(". ").append(conditionName).append("\n");
            response.append("   Common Symptoms: ").append(String.join(", ", condition.symptoms)).append("\n");
            response.append("   Suggested Treatment: ").append(condition.treatment).append("\n\n");
        }
        
        response.append("Would you like more information about any of these?");
        displayMessage("Chatbot", response.toString());
    }

    private void displayConditionInfo(Condition condition) {
        String info = "Condition: " + condition.name + "\n\n" +
                      "Common Symptoms:\n- " + String.join("\n- ", condition.symptoms) + "\n\n" +
                      "Suggested Treatment:\n" + condition.treatment + "\n\n" +
                      "If symptoms persist or worsen, please consult a doctor.";
        displayMessage("Chatbot", info);
    }

    private void updateSymptomButtons() {
        buttonPanel.removeAll();
        
        JLabel label = new JLabel("Select Symptoms:");
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        buttonPanel.add(label);
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        // Get all unique symptoms
        Set<String> allSymptoms = new TreeSet<>(symptomToConditions.keySet());
        
        for (String symptom : allSymptoms) {
            JButton button = new JButton(symptom);
            button.setFont(new Font("SansSerif", Font.PLAIN, 12));
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, button.getPreferredSize().height));
            button.addActionListener(e -> {
                displayMessage("You", "I have " + symptom);
                analyzeSymptoms(Collections.singletonList(symptom.toLowerCase()));
            });
            buttonPanel.add(button);
            buttonPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        }
        
        buttonPanel.revalidate();
        buttonPanel.repaint();
    }

    private void displayMessage(String sender, String message) {
        chatArea.append(sender + ": " + message + "\n\n");
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new MedicalChatbotApp();
        });
    }

    static class Condition {
        String name;
        String[] symptoms;
        String treatment;

        public Condition(String name, String[] symptoms, String treatment) {
            this.name = name;
            this.symptoms = symptoms;
            this.treatment = treatment;
        }
    }
}
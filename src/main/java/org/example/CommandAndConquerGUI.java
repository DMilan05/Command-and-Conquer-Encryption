package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class CommandAndConquerGUI {

    private JFrame frame;
    private JTextArea textArea;
    private JTextField keyField;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                CommandAndConquerGUI window = new CommandAndConquerGUI();
                window.frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public CommandAndConquerGUI() {
        initialize();
    }

    private void initialize() {
        frame = new JFrame();
        frame.setTitle(">>> EVA UPLINK TERMINAL <<<");
        frame.setBounds(100, 100, 700, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setBackground(Color.BLACK);
        frame.getContentPane().setLayout(new BorderLayout(10, 10));

        Font terminalFont = new Font("Monospaced", Font.BOLD, 14);
        Color terminalGreen = new Color(0, 255, 0);

        // Felső panel (kulcs megadása)
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBackground(Color.BLACK);

        JLabel keyLabel = new JLabel(">>> ENGEDÉLYKÓD (KULCS): ");
        keyLabel.setForeground(terminalGreen);
        keyLabel.setFont(terminalFont);

        keyField = new JTextField("TIBERIUM");
        keyField.setBackground(Color.DARK_GRAY);
        keyField.setForeground(terminalGreen);
        keyField.setFont(terminalFont);
        keyField.setCaretColor(terminalGreen);

        topPanel.add(keyLabel, BorderLayout.WEST);
        topPanel.add(keyField, BorderLayout.CENTER);
        frame.getContentPane().add(topPanel, BorderLayout.NORTH);

        // Középső panel (szövegmező)
        textArea = new JTextArea();
        textArea.setBackground(Color.BLACK);
        textArea.setForeground(terminalGreen);
        textArea.setFont(terminalFont);
        textArea.setCaretColor(terminalGreen);
        textArea.setLineWrap(true);
        textArea.setText(">>> RENDSZER FELÁLLÍTVA...\n>>> VÁROM A PARANCSOT!\n\n(Ide írd a titkosítandó vagy visszafejtendő szöveget...)");

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(terminalGreen));
        frame.getContentPane().add(scrollPane, BorderLayout.CENTER);

        // Alsó panel (gombok)
        JPanel bottomPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        bottomPanel.setBackground(Color.BLACK);

        JButton btnEncrypt = createTerminalButton("TITKOSÍTÁS (ENCRYPT)", terminalGreen, terminalFont);
        JButton btnDecrypt = createTerminalButton("VISSZAFEJTÉS (DECRYPT)", terminalGreen, terminalFont);

        bottomPanel.add(btnEncrypt);
        bottomPanel.add(btnDecrypt);
        frame.getContentPane().add(bottomPanel, BorderLayout.SOUTH);

        // Eseménykezelők
        btnEncrypt.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String text = textArea.getText();
                String key = keyField.getText();

                if (key.isEmpty()) {
                    textArea.setText(">>> HIBA: AZ ENGEDÉLYKÓD NEM LEHET ÜRES!");
                    return;
                }

                if (text.startsWith(">>> TITKOSÍTOTT ADATFOLYAM:")) {
                    return;
                }

                String encrypted = encryptCustomXOR(text, key);
                textArea.setText(">>> TITKOSÍTOTT ADATFOLYAM:\n\n" + encrypted);
            }
        });

        btnDecrypt.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String text = textArea.getText();
                String key = keyField.getText();

                if (key.isEmpty()) {
                    textArea.setText(">>> HIBA: AZ ENGEDÉLYKÓD NEM LEHET ÜRES!");
                    return;
                }

                try {
                    String cleanText = text.replace(">>> TITKOSÍTOTT ADATFOLYAM:\n\n", "").trim();
                    String decrypted = decryptCustomXOR(cleanText, key);
                    textArea.setText(">>> VISSZAFEJTETT JELENTÉS:\n\n" + decrypted);
                } catch (Exception ex) {
                    textArea.setText(">>> HIBA A VISSZAFEJTÉS SORÁN. HIBÁS KÓD VAGY ADAT!");
                }
            }
        });
    }

    private JButton createTerminalButton(String text, Color color, Font font) {
        JButton btn = new JButton(text);
        btn.setBackground(Color.DARK_GRAY);
        btn.setForeground(color);
        btn.setFont(font);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(color));
        return btn;
    }

    // Titkosító és visszafejtő metódusok

    public static String encryptCustomXOR(String text, String key) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char textChar = text.charAt(i);
            char keyChar = key.charAt(i % key.length());
            int xorResult = textChar ^ keyChar;
            result.append(String.format("%04x", xorResult));
        }
        return result.toString().toUpperCase();
    }

    public static String decryptCustomXOR(String hexText, String key) {
        StringBuilder result = new StringBuilder();
        hexText = hexText.replaceAll("\\s+", "");

        for (int i = 0; i < hexText.length(); i += 4) {
            String hexChunk = hexText.substring(i, i + 4);
            char textChar = (char) Integer.parseInt(hexChunk, 16);
            char keyChar = key.charAt((i / 4) % key.length());
            result.append((char) (textChar ^ keyChar));
        }
        return result.toString();
    }
}
package org.example;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

public class CommandAndConquerCrypto {

    private static final String INPUT_FILE = "mission_briefing.txt";
    private static final String ENCRYPTED_FILE = "encrypted_orders.dat";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("==========================================");
        System.out.println(">>> EVA SYSTEM ONLINE");
        System.out.println(">>> GLOBAL DEFENSE INITIATIVE TERMINAL");
        System.out.println("==========================================\n");

        System.out.print(">>> KEREM AZ ENGEDELYKODOT (TITKOSITASI KULCS): ");
        String secretKey = scanner.nextLine();

        if (secretKey == null || secretKey.trim().isEmpty()) {
            System.out.println(">>> HIBA: Az engedelykod nem lehet ures! Megszakitas...");
            return;
        }

        try {
            createBriefingIfNotExists();

            System.out.println("\n>>> FÁJL BEOLVASÁSA: " + INPUT_FILE);
            String rawData = readFile(INPUT_FILE);
            System.out.println("[Eredeti adat]: " + rawData);

            System.out.println(">>> TITKOSITAS FOLYAMATBAN...");
            String encryptedData = encryptCustomXOR(rawData, secretKey);

            writeFile(ENCRYPTED_FILE, encryptedData);
            System.out.println(">>> ADATOK MENTVE: " + ENCRYPTED_FILE);

            System.out.println("\n>>> BIZTONSAGI ELLENORZES: VISSZAFEJTÉS TESZTELÉSE...");
            String interceptedData = readFile(ENCRYPTED_FILE);
            String decryptedData = decryptCustomXOR(interceptedData, secretKey);
            System.out.println("[Visszafejtett adat]: " + decryptedData);

            System.out.println("\n>>> KÜLDETÉS PARAMÉTEREK BIZTOSÍTVA. KILÉPÉS...");

        } catch (Exception e) {
            System.out.println("\n>>> RENDSZERHIBA: Végzetes hiba lépett fel!");
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }

    // Fájlkezelő metódusok

    private static String readFile(String fileName) throws IOException {
        return new String(Files.readAllBytes(Paths.get(fileName)), StandardCharsets.UTF_8);
    }

    private static void writeFile(String fileName, String content) throws IOException {
        Files.write(Paths.get(fileName), content.getBytes(StandardCharsets.UTF_8));
    }

    private static void createBriefingIfNotExists() throws IOException {
        Path path = Paths.get(INPUT_FILE);
        if (!Files.exists(path)) {
            String defaultMission = "Célpont: Nod Tiberium finomító. Visszaszámlálás: 10 perc.";
            Files.write(path, defaultMission.getBytes(StandardCharsets.UTF_8));
        }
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
        if (hexText == null || hexText.isEmpty()) return "";

        hexText = hexText.replaceAll("\\s+", "");

        if (hexText.length() % 4 != 0) {
            return ">>> KÓD-HIBA: A fájl megsérült, vagy hibás formátumú!";
        }

        StringBuilder result = new StringBuilder();
        for (int i = 0; i < hexText.length(); i += 4) {
            String hexChunk = hexText.substring(i, i + 4);
            char textChar = (char) Integer.parseInt(hexChunk, 16);
            char keyChar = key.charAt((i / 4) % key.length());
            result.append((char) (textChar ^ keyChar));
        }
        return result.toString();
    }
}
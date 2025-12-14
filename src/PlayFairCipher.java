import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;

public class PlayFairCipher {
    private final char[][] keyTable = new char[5][5];
    private final String key;

    private static final char PADDING_CHAR = 'X';

    private static final char ALTERNATE_PADDING_CHAR = 'Z';

    public PlayFairCipher(String key) {
        this.key = key;
        generateKeyTable();
    }


    private void generateKeyTable() {
        String processedKey = key.toUpperCase().replaceAll("[^A-Z]", "");

        processedKey = processedKey.replace('J', 'I');

        Set<Character> keySet = new LinkedHashSet<>();
        for (char c : processedKey.toCharArray()) {
            keySet.add(c);
        }

        for (char c = 'A'; c <= 'Z'; c++) {
            if (c != 'J') {
                keySet.add(c);
            }
        }

        Character[] keyArray = keySet.toArray(new Character[0]);
        for (int i = 0; i < 25; i++) {
            keyTable[i / 5][i % 5] = keyArray[i];
        }
    }

    public void displayKeyTable() {
        System.out.println("\n Tabla Playfair (5x5):");
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                System.out.print(keyTable[i][j] + " ");
            }
            System.out.println();
        }
        System.out.println("-------------------------");
    }

    private int[] findCharPosition(char c) {
        if (c == 'J') c = 'I';

        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                if (keyTable[i][j] == c) {
                    return new int[]{i, j};
                }
            }
        }
        return null;
    }


    public ArrayList<String> preprocessText(String plaintext) {
        String cleanText = plaintext.toUpperCase()
                .replaceAll("[^A-Z]", "")
                .replace('J', 'I');

        ArrayList<String> digraphs = new ArrayList<>();
        int i = 0;
        while (i < cleanText.length()) {
            char char1 = cleanText.charAt(i);
            char char2;

            if (i + 1 < cleanText.length()) {
                char2 = cleanText.charAt(i + 1);

                if (char1 == char2) {
                    char insertChar = (char1 == PADDING_CHAR) ? ALTERNATE_PADDING_CHAR : PADDING_CHAR;
                    digraphs.add("" + char1 + insertChar);
                    i++;
                } else {
                    digraphs.add("" + char1 + char2);
                    i += 2;
                }
            } else {
                char pad = (char1 == PADDING_CHAR) ? ALTERNATE_PADDING_CHAR : PADDING_CHAR;
                digraphs.add("" + char1 + pad);
                i++;
            }
        }
        return digraphs;
    }


    private String processDigraph(String digraph, boolean encryptMode) {
        char c1 = digraph.charAt(0);
        char c2 = digraph.charAt(1);

        int[] p1 = findCharPosition(c1);
        int[] p2 = findCharPosition(c2);

        assert p1 != null;
        int r1 = p1[0], c1_idx = p1[1];
        assert p2 != null;
        int r2 = p2[0], c2_idx = p2[1];

        int shift = encryptMode ? 1 : -1;

        if (r1 == r2) {
            char newC1 = keyTable[r1][(c1_idx + shift + 5) % 5];
            char newC2 = keyTable[r2][(c2_idx + shift + 5) % 5];
            return "" + newC1 + newC2;
        }

        else if (c1_idx == c2_idx) {
            char newC1 = keyTable[(r1 + shift + 5) % 5][c1_idx];
            char newC2 = keyTable[(r2 + shift + 5) % 5][c2_idx];
            return "" + newC1 + newC2;
        }

        else {
            char newC1 = keyTable[r1][c2_idx];
            char newC2 = keyTable[r2][c1_idx];
            return "" + newC1 + newC2;
        }
    }

    public String encrypt(String plaintext) {
        ArrayList<String> digraphs = preprocessText(plaintext);
        System.out.println("🔎 Digrame preprocesate: " + String.join(" ", digraphs));

        StringBuilder ciphertext = new StringBuilder();
        for (String digraph : digraphs) {
            ciphertext.append(processDigraph(digraph, true));
        }
        return ciphertext.toString();
    }

    public String decrypt(String ciphertext) {
        if (ciphertext.length() % 2 != 0) {
            throw new IllegalArgumentException("Criptotextul este invalid (lungime impară).");
        }

        ArrayList<String> digraphs = new ArrayList<>();
        for (int i = 0; i < ciphertext.length(); i += 2) {
            digraphs.add(ciphertext.substring(i, i + 2));
        }

        StringBuilder plaintext = new StringBuilder();
        for (String digraph : digraphs) {
            plaintext.append(processDigraph(digraph, false));
        }

        return plaintext.toString();
    }
}
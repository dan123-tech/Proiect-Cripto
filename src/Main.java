import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Playfair Cipher Implementation (Java)");
        System.out.println("----------------------------------------");

        System.out.print("Introduceți cheia cifrului (ex: PLAYFAIR): ");
        String key = scanner.nextLine();

        PlayFairCipher cipher = new PlayFairCipher(key);
        cipher.displayKeyTable();

        System.out.print("Alegeți modul (encrypt/decrypt): ");
        String mode = scanner.nextLine().toLowerCase();

        System.out.print("Introduceți mesajul (text clar/criptotext): ");
        String message = scanner.nextLine();

        String result = "";

        try {
            if (mode.startsWith("e")) {
                result = cipher.encrypt(message);
                System.out.println("\n Criptotext: " + result);

                String decryptedCheck = cipher.decrypt(result);
                System.out.println("⏪ Decriptare pentru verificare: " + decryptedCheck);

            } else if (mode.startsWith("d")) {
                result = cipher.decrypt(message);
                System.out.println("\n Text Decriptat (cu caractere de padding/separare): " + result);
            } else {
                System.out.println("Modul ales este invalid. Vă rugăm să alegeți 'encrypt' sau 'decrypt'.");
            }
        } catch (Exception e) {
            System.err.println("Eroare în timpul procesării: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }
}
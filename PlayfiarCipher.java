import java.util.*;

class PlayfiarCipher {
    // Convert string to lowercase
    static void toLowerCase(StringBuilder plain) {
        for (int i = 0; i < plain.length(); i++) {
            if (plain.charAt(i) >= 'A' && plain.charAt(i) <= 'Z')
                plain.setCharAt(i, (char)(plain.charAt(i) + 32));
        }
    }

    // Remove spaces
    static void removeSpaces(StringBuilder plain) {
        StringBuilder temp = new StringBuilder();
        for (int i = 0; i < plain.length(); i++) {
            if (plain.charAt(i) != ' ') {
                temp.append(plain.charAt(i));
            }
        }
        plain.setLength(0);
        plain.append(temp);
    }

    // Generate 5x5 key matrix
    static void generateKeyTable(StringBuilder key, char[][] keyT) {
        int n = key.length();
        int[] hash = new int[26];  // 0 means char not used, 1 means used, 2 means reserved for key chars

        for (int i = 0; i < n; i++) {
            if (key.charAt(i) != 'j')
                hash[key.charAt(i) - 'a'] = 2;
        }
        hash['j' - 'a'] = 1; // j excluded

        int i = 0, j = 0;
        for (int k = 0; k < n; k++) {
            if (hash[key.charAt(k) - 'a'] == 2) {
                hash[key.charAt(k) - 'a'] = 1;
                keyT[i][j++] = key.charAt(k);
                if (j == 5) {
                    i++;
                    j = 0;
                }
            }
        }

        for (int k = 0; k < 26; k++) {
            if (hash[k] == 0) {
                keyT[i][j++] = (char)(k + 'a');
                if (j == 5) {
                    i++;
                    j = 0;
                }
            }
        }
    }

    // Search character positions in matrix
    static void search(char[][] keyT, char a, char b, int[] arr) {
        if (a == 'j') a = 'i';
        if (b == 'j') b = 'i';

        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                if (keyT[i][j] == a) {
                    arr[0] = i;
                    arr[1] = j;
                } else if (keyT[i][j] == b) {
                    arr[2] = i;
                    arr[3] = j;
                }
            }
        }
    }

    // Prepare plaintext (add 'x' if odd length)
    static int prepare(StringBuilder str) {
        for (int i = 0; i < str.length() - 1; i += 2) {
            if (str.charAt(i) == str.charAt(i + 1)) {
                str.insert(i + 1, 'x');  // insert 'x' between same letters in a pair
            }
        }
        if (str.length() % 2 != 0) {
            str.append('x');
        }
        return str.length();
    }

    // Encrypt function
    static void encrypt(StringBuilder str, char[][] keyT) {
        int[] arr = new int[4];
        for (int i = 0; i < str.length(); i += 2) {
            search(keyT, str.charAt(i), str.charAt(i + 1), arr);

            if (arr[0] == arr[2]) {
                // Same row
                str.setCharAt(i, keyT[arr[0]][(arr[1] + 1) % 5]);
                str.setCharAt(i + 1, keyT[arr[0]][(arr[3] + 1) % 5]);
            } else if (arr[1] == arr[3]) {
                // Same column
                str.setCharAt(i, keyT[(arr[0] + 1) % 5][arr[1]]);
                str.setCharAt(i + 1, keyT[(arr[2] + 1) % 5][arr[1]]);
            } else {
                // Rectangle
                str.setCharAt(i, keyT[arr[0]][arr[3]]);
                str.setCharAt(i + 1, keyT[arr[2]][arr[1]]);
            }
        }
    }

    // Decrypt function (reverse of encrypt)
    static void decrypt(StringBuilder str, char[][] keyT) {
        int[] arr = new int[4];
        for (int i = 0; i < str.length(); i += 2) {
            search(keyT, str.charAt(i), str.charAt(i + 1), arr);

            if (arr[0] == arr[2]) {
                // Same row
                str.setCharAt(i, keyT[arr[0]][(arr[1] + 4) % 5]);  // +4 same as -1 mod 5
                str.setCharAt(i + 1, keyT[arr[0]][(arr[3] + 4) % 5]);
            } else if (arr[1] == arr[3]) {
                // Same column
                str.setCharAt(i, keyT[(arr[0] + 4) % 5][arr[1]]);
                str.setCharAt(i + 1, keyT[(arr[2] + 4) % 5][arr[1]]);
            } else {
                // Rectangle
                str.setCharAt(i, keyT[arr[0]][arr[3]]);
                str.setCharAt(i + 1, keyT[arr[2]][arr[1]]);
            }
        }
    }

    // Display 5x5 key matrix
    static void displayKeyTable(char[][] keyT) {
        System.out.println("\n5x5 Key Matrix:");
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                System.out.print(keyT[i][j] + " ");
            }
            System.out.println();
        }
        System.out.println();
    }

    // Encrypt using Playfair Cipher
    static void encryptByPlayfairCipher(StringBuilder str, StringBuilder key) {
        char[][] keyT = new char[5][5];
        removeSpaces(key);
        toLowerCase(key);
        toLowerCase(str);
        removeSpaces(str);
        prepare(str);
        generateKeyTable(key, keyT);

        displayKeyTable(keyT);

        encrypt(str, keyT);

        System.out.println("Cipher text: " + str);

        // Decrypt to verify
        decrypt(str, keyT);
        System.out.println("Decrypted text: " + str);
    }

    public static void main(String[] args) {
        Scanner src = new Scanner(System.in);
        StringBuilder key = new StringBuilder("vesit");

        System.out.print("Enter Your Plain text: ");
        StringBuilder str = new StringBuilder(src.nextLine());

        System.out.println("Key text: " + key);
        System.out.println("Plain text: " + str);

        encryptByPlayfairCipher(str, key);

        src.close();
    }
}
package com.mycompany.quickchat.part1;

import java.util.Scanner;

public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static String currentUser = "";

    public static void main(String[] args) {

        // --- registration ---
        String fn = readString("Enter First Name: ");
        String ln = readString("Enter Last Name: ");
        Login login = new Login(fn, ln);

        String username, password, cell;

        while (true) {
            username = readString("Enter Username (must contain _ and <=5 chars): ");
            if (login.checkUserName(username)) {
                System.out.println("Username successfully captured.");
                break;
            }
            System.out.println("Username is not correctly formatted; please ensure that your username contains an underscore and is no more than five characters in length.");
        }

        while (true) {
            password = readString("Enter Password: ");
            if (login.checkPasswordComplexity(password)) {
                System.out.println("Password successfully captured.");
                break;
            }
            System.out.println("Password is not correctly formatted; please ensure that the password contains at least eight characters, a capital letter, a number, and a special character.");
        }

        while (true) {
            cell = readString("Cell (+27...): ");
            if (login.checkCellPhoneNumber(cell)) {
                System.out.println("Cell number successfully captured.");
                break;
            }
            System.out.println("Cell number is incorrectly formatted or does not contain an international code; please correct the number and try again.");
        }

        login.registerUser(username, password, cell);
        System.out.println("\nUser registered successfully.\n-----------------------------------");

        // --- login ---
        String uLogin = readString("Enter Username to LOGIN: ");
        String pLogin = readString("Enter Password to LOGIN: ");
        boolean success = login.loginUser(uLogin, pLogin);
        System.out.println(login.returnLoginStatus(uLogin, pLogin));

        currentUser = fn + " " + ln;

        if (success) runMenu();
    }

    // main menu with the extra Part 3 option
    private static void runMenu() {
        while (true) {
            System.out.println("\nWelcome to QuickChat.");
            System.out.println("1) Send Messages");
            System.out.println("2) Show recently sent messages");
            System.out.println("3) Stored Messages");
            System.out.println("4) Quit");

            int choice = readInt("Choose an option: ", 1, 4);
            switch (choice) {
                case 1: sendMessages(); break;
                case 2: System.out.println("Coming Soon."); break;
                case 3: storedMessagesMenu(); break;
                case 4: System.out.println("Goodbye!"); return;
            }
        }
    }

    // ask for count, then loop for each msg
    private static void sendMessages() {
        int count = readPositiveInt("How many messages do you wish to enter? ");
        Message lastMsg = null;

        for (int i = 0; i < count; i++) {
            System.out.println("\n--- Message " + (i + 1) + " of " + count + " ---");

            String recipient;
            while (true) {
                recipient = readString("Recipient cell number (e.g. +27718693002): ").trim();
                Message temp = new Message(i, recipient, "test");
                if (temp.checkRecipientCell()) break;
                System.out.println("Cell phone number incorrectly formatted or does not contain an international code.");
            }

            String text;
            while (true) {
                text = readString("Message text: ");
                Message temp = new Message(i, recipient, text);
                if (temp.checkMessageLength()) break;
                if (text.trim().isEmpty()) System.out.println("Message cannot be empty.");
                else System.out.println("Message exceeds 250 characters by " + (text.length() - 250) + "; please reduce the size.");
            }

            Message msg = new Message(i, recipient, text);
            msg.setSender(currentUser);
            System.out.println("\n" + msg.getDetails());

            System.out.println("\n1) Send Message");
            System.out.println("2) Store Message");
            System.out.println("3) Disregard Message");
            int action = readInt("Choose: ", 1, 3);

            System.out.println(msg.SentMessage(action));
            MessageStorage.addMessage(msg);
            lastMsg = msg;
        }

        if (lastMsg != null) {
            System.out.println("\nTotal messages sent: " + lastMsg.returnTotalMessagess());
        }
    }

    // sub menu for Part 3
    private static void storedMessagesMenu() {
        while (true) {
            System.out.println("\n--- Stored Messages ---");
            System.out.println("1) Display sender & recipient");
            System.out.println("2) Display longest message");
            System.out.println("3) Search by message ID");
            System.out.println("4) Search by recipient");
            System.out.println("5) Delete by message hash");
            System.out.println("6) Display full report");
            System.out.println("7) Back to main menu");

            int choice = readInt("Choose: ", 1, 7);
            switch (choice) {
                case 1: System.out.println(MessageStorage.displaySenderAndRecipient()); break;
                case 2: System.out.println(MessageStorage.displayLongestMessage());      break;
                case 3: System.out.println(MessageStorage.searchByMessageId(readString("Enter message ID: "))); break;
                case 4: System.out.println(MessageStorage.searchByRecipient(readString("Enter recipient: ")));  break;
                case 5: System.out.println(MessageStorage.deleteByHash(readString("Enter message hash: ")));    break;
                case 6: System.out.println(MessageStorage.displayReport());              break;
                case 7: return;
            }
        }
    }

    // ---- input helpers ----
    private static String readString(String prompt) {
        System.out.print(prompt);
        return sc.nextLine();
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int v = Integer.parseInt(sc.nextLine());
                if (v >= min && v <= max) return v;
                System.out.println("Enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input.");
            }
        }
    }

    private static int readPositiveInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int v = Integer.parseInt(sc.nextLine());
                if (v > 0) return v;
                System.out.println("Enter a positive number.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input.");
            }
        }
    }
}
package com.mycompany.login;

import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    // Global in-memory storage log to track sent messages across runtime loops
    private static final ArrayList<Message> sentMessagesLog = new ArrayList<>();

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        Login authSystem = new Login();

        System.out.println("=== SYSTEM INITIALIZATION ===");
        System.out.print("Simulate user sign-up setup? (yes/no): ");
        String setupChoice = input.nextLine();

        if (setupChoice.equalsIgnoreCase("yes")) {
            authSystem.registerUser("johndoe123", "P@ssword1", "+27123456789");
            System.out.println("Default login credentials created: user: johndoe123 | pass: P@ssword1");
        }

        System.out.println("\n=== AUTHENTICATION ACCESS LOG ===");
        boolean authenticated = false;
        
        // Loop continuously until login validation clears successfully
        while (!authenticated) {
            System.out.print("Enter Username: ");
            String user = input.nextLine();
            System.out.print("Enter Password: ");
            String pass = input.nextLine();

            authenticated = authSystem.loginUser(user, pass);
            if (!authenticated) {
                System.out.println("Access Denied. Invalid credentials. Please try again.");
            }
        }

        // Welcome banner message requirement
        System.out.println("\nWelcome to QuickChat.");

        // Capture allocation parameters safely
        int targetMessageCount = 0;
        while (true) {
            try {
                System.out.print("Please enter the total number of messages you wish to enter: ");
                targetMessageCount = Integer.parseInt(input.nextLine());
                if (targetMessageCount > 0) {
                    break;
                }
                System.out.println("Please enter a value greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid number format. Please enter an integer.");
            }
        }

        boolean applicationRunning = true;
        int messagesProcessedCounter = 0; 

        // Primary application operational loop logic
        while (applicationRunning) {
            System.out.println("\n=== MAIN MENU ===");
            System.out.println("1) Send Messages");
            System.out.println("2) Show recently sent messages");
            System.out.println("3) Quit");
            System.out.print("Choose an option: ");
            
            String menuChoice = input.nextLine();

            switch (menuChoice) {
                case "1":
                    // Check allocation constraints before letting user type inputs
                    if (messagesProcessedCounter >= targetMessageCount) {
                        System.out.println("Allocation limit reached. You cannot enter more than the set number of messages.");
                        break;
                    }

                    System.out.println("\n--- Message Entry Slot " + (messagesProcessedCounter + 1) + " of " + targetMessageCount + " ---");
                    
                    System.out.print("Enter Recipient Cell Number (e.g., +27718693002): ");
                    String cellInput = input.nextLine();
                    
                    System.out.print("Enter Message (Max 250 characters): ");
                    String contentInput = input.nextLine();

                    // Instantiate message class object footprint
                    Message activeMsg = new Message(messagesProcessedCounter, cellInput, contentInput);

                    String cellValidation = activeMsg.checkRecipientCell();
                    String lengthValidation = activeMsg.validateMessageLength();

                    System.out.println("Status: " + cellValidation);
                    System.out.println("Length check: " + lengthValidation);

                    // Stop operational run execution cleanly if length rules are breached
                    if (!lengthValidation.equals("Message ready to send")) {
                        System.out.println("Please enter a message of less than 250 characters.");
                        break;
                    }

                    System.out.println("Message ID generated: " + activeMsg.getMessageID());
                    System.out.println("Message Hash: " + activeMsg.getMessageHash());

                    // Choice Selection Sub-Menu processing
                    System.out.println("\nChoose an option for this message:");
                    System.out.println("1 - Send Message");
                    System.out.println("2 - Disregard Message");
                    System.out.println("3 - Store Message to send later");
                    System.out.print("Selection: ");
                    String actionChoice = input.nextLine();

                    if (actionChoice.equals("1")) {
                        activeMsg.setSendStatus("Sent Message");
                        sentMessagesLog.add(activeMsg);
                        System.out.println("Message successfully sent.");
                        
                        // Display message metadata receipt summary format output
                        System.out.println("\n--- Message Summary Receipt ---");
                        System.out.println(activeMsg.getMessageID() + ", " + 
                                           activeMsg.getMessageHash() + ", " + 
                                           activeMsg.getRecipientCell() + ", " + 
                                           activeMsg.getMessageContent());
                        
                    } else if (actionChoice.equals("2")) {
                        activeMsg.setSendStatus("Disregarded");
                        System.out.println("Press 0 to delete the message.");
                    } else if (actionChoice.equals("3")) {
                        activeMsg.setSendStatus("Stored");
                        System.out.println("Message successfully stored.");
                        storeMessageInJson(activeMsg);
                    } else {
                        System.out.println("Invalid selection. Message skipped.");
                    }

                    // Increment loop counter tracking variables
                    messagesProcessedCounter++;
                    break;

                case "2":
                    System.out.println("Coming Soon.");
                    break;

                case "3":
                    applicationRunning = false;
                    System.out.println("Exiting application.");
                    System.out.println("Total messages sent successfully during session: " + returnTotalMessages());
                    break;

                default:
                    System.out.println("Invalid option selection. Please enter 1, 2, or 3.");
                    break;
            }
        }
        input.close();
    }

    public static int returnTotalMessages() {
        return sentMessagesLog.size();
    }

    private static void storeMessageInJson(Message msg) {
        System.out.println("\n--- Storing Message to JSON File ---");
        String jsonOutput = "{\n"
                + "  \"messageID\": \"\"" + msg.getMessageID() + "\"\",\n"
                + "  \"messageHash\": \"\"" + msg.getMessageHash() + "\"\",\n"
                + "  \"recipient\": \"\"" + msg.getRecipientCell() + "\"\",\n"
                + "  \"message\": \"\"" + msg.getMessageContent() + "\"\"\n"
                + "}";
        System.out.println(jsonOutput);
        System.out.println("Message successfully stored in JSON.");
    }
}
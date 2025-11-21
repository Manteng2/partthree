/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.part3;

import javax.swing.JOptionPane;
import java.io.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Pattern;

public class Part3 {
    private static boolean isLoggedIn = false;
    private static String currentUser = "";

    // --- User Management ---
    private static class User {
        private String firstName;
        private String lastName;
        private String cellPhone;
        private String username;
        private String password;

        public User(String firstName, String lastName, String cellPhone, String username, String password) {
            this.firstName = firstName;
            this.lastName = lastName;
            this.cellPhone = cellPhone;
            this.username = username;
            this.password = password;
        }

        public String getUsername() { return username; }
        public String getPassword() { return password; }

        @Override
        public String toString() {
            return "User Details:\n" +
                   "First Name: " + firstName + "\n" +
                   "Last Name: " + lastName + "\n" +
                   "Cell Phone: " + cellPhone + "\n" +
                   "Username: " + username;
        }
    }

    private static ArrayList<User> users = new ArrayList<>();

    // --- Message Management ---
    private static class Message {
        private String messageID;
        private String recipient;
        private String message;
        private String hash;
        private String flag;

        public Message() {}
        
        public Message(String messageID, String recipient, String message, String hash, String flag) {
            this.messageID = messageID;
            this.recipient = recipient;
            this.message = message;
            this.hash = hash;
            this.flag = flag;
        }

        // Required methods from specification
        public boolean checkMessageID() {
            return messageID != null && messageID.length() <= 10;
        }

        public boolean checkRecipientCell() {
            if (recipient == null) return false;
            
            // Remove spaces and hyphens for validation
            String cleanNumber = recipient.replaceAll("[\\s-]+", "");
            
            // Check if it starts with + (international code)
            if (!cleanNumber.startsWith("+")) {
                return false;
            }
            
            // Remove the + and check if the remaining digits are between 8-12 characters
            String digitsOnly = cleanNumber.substring(1); // Remove the +
            
            // Check if all characters after + are digits
            if (!digitsOnly.matches("\\d+")) {
                return false;
            }
            
            // Total length including + should be between 10-14 characters
            // (1 for + and 9-13 for digits - typical international numbers)
            int totalLength = cleanNumber.length();
            return totalLength >= 10 && totalLength <= 14;
        }

        public String createMessagesHash() {
            if (messageID == null || message == null) return "";
            
            String firstTwoNumbers = messageID.length() >= 2 ? messageID.substring(0, 2) : messageID;
            
            // Extract first and last words
            String[] words = message.split("\\s+");
            String firstWord = words.length > 0 ? words[0].replaceAll("[^a-zA-Z]", "") : "";
            String lastWord = words.length > 1 ? words[words.length - 1].replaceAll("[^a-zA-Z]", "") : firstWord;
            
            return firstTwoNumbers + ":" + messageID + ":" + firstWord.toUpperCase() + lastWord.toUpperCase();
        }

        public String sentMessage() {
            String[] options = {"Send Message", "Disregard Message", "Store Message"};
            int choice = JOptionPane.showOptionDialog(null,
                "Choose an option for the message:",
                "Message Options",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]);

            switch (choice) {
                case 0: 
                    this.flag = "Sent";
                    return "Message successfully sent.";
                case 1: 
                    this.flag = "Disregard";
                    return "Message disregarded.";
                case 2: 
                    this.flag = "Stored";
                    return "Message successfully stored.";
                default: 
                    return "Operation cancelled.";
            }
        }

        public String printMessages() {
            return String.format("MessageID: %s\nMessage Hash: %s\nRecipient: %s\nMessage: %s\nFlag: %s",
                messageID, hash, recipient, message, flag);
        }

        // Getters
        public String getMessageID() { return messageID; }
        public String getRecipient() { return recipient; }
        public String getMessage() { return message; }
        public String getHash() { return hash; }
        public String getFlag() { return flag; }

        // Setters
        public void setMessageID(String messageID) { this.messageID = messageID; }
        public void setRecipient(String recipient) { this.recipient = recipient; }
        public void setMessage(String message) { this.message = message; }
        public void setHash(String hash) { this.hash = hash; }
        public void setFlag(String flag) { this.flag = flag; }
    }

    // Part 3 Arrays
    private static final List<Message> sentMessages = new CopyOnWriteArrayList<>();
    private static final List<Message> disregardedMessages = new CopyOnWriteArrayList<>();
    private static final List<Message> storedMessages = new CopyOnWriteArrayList<>();
    private static final Set<String> messageHashes = ConcurrentHashMap.newKeySet();
    private static final Set<String> messageIDs = ConcurrentHashMap.newKeySet();
    
    private static int maxMessages = 0;
    private static int messagesSent = 0;
    private static final String STORED_MESSAGES_FILE = "stored_messages.json";

    public static void main(String[] args) {
        displayWelcomeMessage();
        
        // Load stored messages from JSON file
        loadStoredMessagesFromJSON();
        
        // Populate with test data for Part 3
        populateTestData();
        
        boolean running = true;
        while (running) {
            if (!isLoggedIn) {
                running = runRegistrationLoginSystem();
            } else {
                running = runMainApplication();
            }
        }
        showMessageDialog("Exiting QuickChat. Goodbye!", "Goodbye");
    }

    private static void displayWelcomeMessage() {
        showMessageDialog("Welcome to QuickChat", "QuickChat");
    }

    private static boolean runRegistrationLoginSystem() {
        while (true) {
            String[] options = {"Register", "Login", "Exit"};
            int choice = showOptionDialog(
                "QuickChat - Registration/Login System\n\nPlease choose an option:",
                "Registration/Login",
                options
            );

            switch (choice) {
                case 0: 
                    registerUser();
                    break;
                case 1: 
                    loginUser();
                    if (isLoggedIn) return true;
                    break;
                case 2: 
                    return false;
                default:
                    return false;
            }
        }
    }

    private static boolean runMainApplication() {
        while (true) {
            String[] options = {"Send Messages", "Show recently sent messages", "Advanced Features", "Quit"};
            int choice = showOptionDialog(
                "QuickChat Main Menu\n\nWelcome " + currentUser + "!\nPlease choose an option:",
                "QuickChat Main Menu",
                options
            );

            switch (choice) {
                case 0: 
                    sendMessagesFlow();
                    break;
                case 1: 
                    showMessageDialog("Coming Soon.", "Feature in Development");
                    break;
                case 2:
                    runAdvancedFeatures();
                    break;
                case 3: 
                    isLoggedIn = false;
                    currentUser = "";
                    return false;
            }
        }
    }

    // PART 3: ADVANCED FEATURES
    private static void runAdvancedFeatures() {
        while (true) {
            String[] options = {
                "Display sender/recipient of all sent messages",
                "Display longest sent message", 
                "Search for message by ID",
                "Search messages by recipient",
                "Delete message by hash",
                "Display full report",
                "Run Unit Tests",
                "Back to Main Menu"
            };
            
            int choice = showOptionDialog(
                "Advanced Features Menu\n\nChoose an option:",
                "Advanced Features",
                options
            );
            
            switch (choice) {
                case 0:
                    displaySendersAndRecipients();
                    break;
                case 1:
                    displayLongestMessage();
                    break;
                case 2:
                    String searchID = showInputDialog("Enter Message ID to search:", "Search by ID");
                    if (searchID != null) searchMessageByID(searchID);
                    break;
                case 3:
                    String recipient = showInputDialog("Enter recipient to search:", "Search by Recipient");
                    if (recipient != null) searchMessagesByRecipient(recipient);
                    break;
                case 4:
                    String hash = showInputDialog("Enter message hash to delete:", "Delete by Hash");
                    if (hash != null) deleteMessageByHash(hash);
                    break;
                case 5:
                    displayFullReport();
                    break;
                case 6:
                    runUnitTests();
                    break;
                case 7:
                    return;
                default:
                    break;
            }
        }
    }

    // Part 3 Feature 2a: Display sender and recipient of all sent messages
    private static void displaySendersAndRecipients() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Senders and Recipients of Sent Messages ===\n\n");
        
        if (sentMessages.isEmpty()) {
            sb.append("No sent messages found.\n");
        } else {
            for (Message msg : sentMessages) {
                sb.append("Recipient: ").append(msg.getRecipient()).append("\n");
            }
        }
        
        showMessageDialog(sb.toString(), "Sent Messages");
    }

    // Part 3 Feature 2b: Display the longest sent message
    private static void displayLongestMessage() {
        Message longestMessage = null;
        for (Message msg : sentMessages) {
            if (longestMessage == null || msg.getMessage().length() > longestMessage.getMessage().length()) {
                longestMessage = msg;
            }
        }
        
        if (longestMessage != null) {
            String result = "=== Longest Sent Message ===\n\n" +
                           "Recipient: " + longestMessage.getRecipient() + "\n" +
                           "Message: " + longestMessage.getMessage() + "\n" +
                           "Length: " + longestMessage.getMessage().length() + " characters";
            showMessageDialog(result, "Longest Message");
        } else {
            showMessageDialog("No sent messages found.", "Longest Message");
        }
    }

    // Part 3 Feature 2c: Search for a message ID and display corresponding recipient and message
    private static void searchMessageByID(String messageID) {
        StringBuilder result = new StringBuilder();
        result.append("=== Search Results for Message ID: ").append(messageID).append(" ===\n\n");
        boolean found = false;
        
        // Search in all message arrays
        for (Message msg : sentMessages) {
            if (msg.getMessageID().equals(messageID)) {
                result.append("Recipient: ").append(msg.getRecipient()).append("\n")
                      .append("Message: ").append(msg.getMessage()).append("\n")
                      .append("Flag: ").append(msg.getFlag()).append("\n---\n");
                found = true;
            }
        }
        
        for (Message msg : storedMessages) {
            if (msg.getMessageID().equals(messageID)) {
                result.append("Recipient: ").append(msg.getRecipient()).append("\n")
                      .append("Message: ").append(msg.getMessage()).append("\n")
                      .append("Flag: ").append(msg.getFlag()).append("\n---\n");
                found = true;
            }
        }
        
        for (Message msg : disregardedMessages) {
            if (msg.getMessageID().equals(messageID)) {
                result.append("Recipient: ").append(msg.getRecipient()).append("\n")
                      .append("Message: ").append(msg.getMessage()).append("\n")
                      .append("Flag: ").append(msg.getFlag()).append("\n---\n");
                found = true;
            }
        }
        
        if (!found) {
            result.append("No message found with ID: ").append(messageID);
        }
        showMessageDialog(result.toString(), "Search Results");
    }

    // Part 3 Feature 2d: Search for all messages sent to a particular recipient
    private static void searchMessagesByRecipient(String recipient) {
        StringBuilder result = new StringBuilder();
        result.append("=== Messages for Recipient: ").append(recipient).append(" ===\n\n");
        boolean found = false;
        
        // Search in all message arrays
        for (Message msg : sentMessages) {
            if (msg.getRecipient().equals(recipient)) {
                result.append("Message: ").append(msg.getMessage()).append("\n")
                      .append("Flag: ").append(msg.getFlag()).append("\n---\n");
                found = true;
            }
        }
        
        for (Message msg : storedMessages) {
            if (msg.getRecipient().equals(recipient)) {
                result.append("Message: ").append(msg.getMessage()).append("\n")
                      .append("Flag: ").append(msg.getFlag()).append("\n---\n");
                found = true;
            }
        }
        
        for (Message msg : disregardedMessages) {
            if (msg.getRecipient().equals(recipient)) {
                result.append("Message: ").append(msg.getMessage()).append("\n")
                      .append("Flag: ").append(msg.getFlag()).append("\n---\n");
                found = true;
            }
        }
        
        if (!found) {
            result.append("No messages found for recipient: ").append(recipient);
        }
        showMessageDialog(result.toString(), "Search Results");
    }

    // Part 3 Feature 2e: Delete a message using the message hash
    private static void deleteMessageByHash(String hash) {
        boolean deleted = false;
        Message deletedMessage = null;
        
        // Search and delete from sent messages
        Iterator<Message> iterator = sentMessages.iterator();
        while (iterator.hasNext()) {
            Message msg = iterator.next();
            if (msg.getHash().equals(hash)) {
                deletedMessage = msg;
                iterator.remove();
                messageHashes.remove(hash);
                deleted = true;
                break;
            }
        }
        
        // Search and delete from stored messages
        if (!deleted) {
            iterator = storedMessages.iterator();
            while (iterator.hasNext()) {
                Message msg = iterator.next();
                if (msg.getHash().equals(hash)) {
                    deletedMessage = msg;
                    iterator.remove();
                    messageHashes.remove(hash);
                    deleted = true;
                    break;
                }
            }
        }
        
        // Search and delete from disregarded messages
        if (!deleted) {
            iterator = disregardedMessages.iterator();
            while (iterator.hasNext()) {
                Message msg = iterator.next();
                if (msg.getHash().equals(hash)) {
                    deletedMessage = msg;
                    iterator.remove();
                    messageHashes.remove(hash);
                    deleted = true;
                    break;
                }
            }
        }
        
        if (deleted && deletedMessage != null) {
            showMessageDialog("Message \"" + deletedMessage.getMessage() + "\" successfully deleted.", "Delete Successful");
        } else {
            showMessageDialog("No message found with hash: " + hash, "Delete Failed");
        }
    }

    // Part 3 Feature 2f: Display a report that lists full details of all sent messages
    private static void displayFullReport() {
        StringBuilder report = new StringBuilder();
        report.append("=== Full Sent Messages Report ===\n\n");
        report.append("Total Sent Messages: ").append(sentMessages.size()).append("\n");
        report.append("----------------------------------------\n\n");
        
        for (Message msg : sentMessages) {
            report.append("Message Hash: ").append(msg.getHash()).append("\n")
                  .append("Recipient: ").append(msg.getRecipient()).append("\n")
                  .append("Message: ").append(msg.getMessage()).append("\n")
                  .append("Message ID: ").append(msg.getMessageID()).append("\n")
                  .append("----------------------------------------\n");
        }
        
        showMessageDialog(report.toString(), "Full Report");
    }

    // Part 3: Populate with test data
    private static void populateTestData() {
        // Test Data Message 1
        Message msg1 = new Message("1234567890", "+2783457896", "Did you get the cake?", "12:1234567890:DIDCAKE", "Sent");
        sentMessages.add(msg1);
        messageHashes.add(msg1.getHash());
        messageIDs.add(msg1.getMessageID());
        
        // Test Data Message 2
        Message msg2 = new Message("2345678901", "+27838884567", "Where are you? You are late! I have asked you to be on time.", "23:2345678901:WHERETIME", "Stored");
        storedMessages.add(msg2);
        messageHashes.add(msg2.getHash());
        messageIDs.add(msg2.getMessageID());
        
        // Test Data Message 3
        Message msg3 = new Message("3456789012", "+27838484567", "Yohoooo, I am at your gate.", "34:3456789012:YOHOOGATE", "Disregard");
        disregardedMessages.add(msg3);
        messageHashes.add(msg3.getHash());
        messageIDs.add(msg3.getMessageID());
        
        // Test Data Message 4
        Message msg4 = new Message("4567890123", "0838884567", "It is dinner time!", "45:4567890123:ITTIME", "Sent");
        sentMessages.add(msg4);
        messageHashes.add(msg4.getHash());
        messageIDs.add(msg4.getMessageID());
        
        // Test Data Message 5
        Message msg5 = new Message("5678901234", "+27838884567", "Ok, I am leaving without you.", "56:5678901234:OKYOU", "Stored");
        storedMessages.add(msg5);
        messageHashes.add(msg5.getHash());
        messageIDs.add(msg5.getMessageID());
    }

    // Part 3: Load stored messages from JSON file (REPLACED VERSION)
    private static void loadStoredMessagesFromJSON() {
        try {
            File file = new File(STORED_MESSAGES_FILE);
            if (!file.exists()) return;
            
            Scanner scanner = new Scanner(file);
            StringBuilder jsonContent = new StringBuilder();
            while (scanner.hasNextLine()) {
                jsonContent.append(scanner.nextLine());
            }
            scanner.close();
            
            String content = jsonContent.toString().trim();
            if (content.startsWith("[") && content.endsWith("]")) {
                content = content.substring(1, content.length() - 1);
                String[] messages = content.split("},\\s*\\{");
                
                for (String msg : messages) {
                    if (!msg.startsWith("{")) msg = "{" + msg;
                    if (!msg.endsWith("}")) msg = msg + "}";
                    
                    // Simple parsing without JSON library
                    String messageID = extractValue(msg, "messageID");
                    String recipient = extractValue(msg, "recipient");
                    String messageText = extractValue(msg, "message");
                    String hash = extractValue(msg, "hash");
                    
                    if (!messageID.isEmpty()) {
                        Message message = new Message(messageID, recipient, messageText, hash, "Stored");
                        storedMessages.add(message);
                        messageHashes.add(message.getHash());
                        messageIDs.add(message.getMessageID());
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading stored messages: " + e.getMessage());
        }
    }

    // Part 3: Store message to JSON file (REPLACED VERSION)
    private static void storeMessageToJSON(Message message) {
        try {
            File file = new File(STORED_MESSAGES_FILE);
            StringBuilder jsonContent = new StringBuilder();
            
            if (file.exists()) {
                Scanner scanner = new Scanner(file);
                while (scanner.hasNextLine()) {
                    jsonContent.append(scanner.nextLine());
                }
                scanner.close();
            }
            
            // Simple JSON formatting without external library
            String jsonMessage = String.format(
                "{\"messageID\":\"%s\",\"recipient\":\"%s\",\"message\":\"%s\",\"hash\":\"%s\"}",
                message.getMessageID(),
                message.getRecipient(),
                message.getMessage().replace("\"", "\\\""),
                message.getHash()
            );
            
            FileWriter writer = new FileWriter(file);
            if (jsonContent.length() > 0) {
                // Remove last bracket and add new message
                String content = jsonContent.toString().trim();
                if (content.endsWith("]")) {
                    content = content.substring(0, content.length() - 1);
                    if (!content.endsWith("[")) {
                        content += ",";
                    }
                }
                writer.write(content + jsonMessage + "]");
            } else {
                writer.write("[" + jsonMessage + "]");
            }
            writer.close();
            
            showMessageDialog("Message successfully stored to JSON file.", "Message Stored");
        } catch (IOException e) {
            showMessageDialog("Error storing message to JSON: " + e.getMessage(), "Storage Error");
        }
    }

    // NEW HELPER METHOD for JSON parsing
    private static String extractValue(String json, String key) {
        String pattern = "\"" + key + "\":\"(.*?)\"";
        java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher m = p.matcher(json);
        if (m.find()) {
            return m.group(1).replace("\\\"", "\"");
        }
        return "";
    }

    // Part 3: Unit Tests
    private static void runUnitTests() {
        StringBuilder testResults = new StringBuilder();
        testResults.append("=== UNIT TEST RESULTS ===\n\n");
        
        // Test 1: Sent Messages array correctly populated
        testResults.append("Test 1: Sent Messages Array Population\n");
        testResults.append(testSentMessagesArray()).append("\n\n");
        
        // Test 2: Display the longest Message
        testResults.append("Test 2: Longest Message\n");
        testResults.append(testLongestMessage()).append("\n\n");
        
        // Test 3: Search for messageID
        testResults.append("Test 3: Search by Message ID\n");
        testResults.append(testSearchMessageByID()).append("\n\n");
        
        // Test 4: Search all messages for recipient
        testResults.append("Test 4: Search by Recipient\n");
        testResults.append(testSearchMessagesByRecipient()).append("\n\n");
        
        // Test 5: Delete message by hash
        testResults.append("Test 5: Delete by Hash\n");
        testResults.append(testDeleteMessageByHash()).append("\n");
        
        showMessageDialog(testResults.toString(), "Unit Test Results");
    }
    
    private static String testSentMessagesArray() {
        boolean hasCakeMessage = false;
        boolean hasDinnerMessage = false;
        
        for (Message msg : sentMessages) {
            if (msg.getMessage().contains("cake")) hasCakeMessage = true;
            if (msg.getMessage().contains("dinner")) hasDinnerMessage = true;
        }
        
        return "Expected: Contains 'Did you get the cake?' and 'It is dinner time!'\n" +
               "Result: " + (hasCakeMessage && hasDinnerMessage ? "PASS" : "FAIL");
    }
    
    private static String testLongestMessage() {
        Message longest = null;
        for (Message msg : sentMessages) {
            if (longest == null || msg.getMessage().length() > longest.getMessage().length()) {
                longest = msg;
            }
        }
        
        String expected = "Where are you? You are late! I have asked you to be on time.";
        boolean passed = longest != null && longest.getMessage().contains("Where are you?");
        
        return "Expected: '" + expected + "'\n" +
               "Actual: '" + (longest != null ? longest.getMessage() : "No message") + "'\n" +
               "Result: " + (passed ? "PASS" : "FAIL");
    }
    
    private static String testSearchMessageByID() {
        // Test searching for message 4
        boolean found = false;
        for (Message msg : sentMessages) {
            if (msg.getMessageID().equals("4567890123") && msg.getMessage().contains("dinner")) {
                found = true;
                break;
            }
        }
        return "Search for Message ID '4567890123': " + (found ? "PASS" : "FAIL");
    }
    
    private static String testSearchMessagesByRecipient() {
        int count = 0;
        for (Message msg : storedMessages) {
            if (msg.getRecipient().equals("+27838884567")) {
                count++;
            }
        }
        return "Search for recipient '+27838884567': Found " + count + " messages (Expected: 2) - " + 
               (count == 2 ? "PASS" : "FAIL");
    }
    
    private static String testDeleteMessageByHash() {
        if (!storedMessages.isEmpty()) {
            String testHash = storedMessages.get(0).getHash();
            int initialSize = storedMessages.size();
            deleteMessageByHash(testHash);
            return "Delete by hash test: " + (storedMessages.size() < initialSize ? "PASS" : "FAIL");
        }
        return "Delete by hash test: FAIL (No messages to test)";
    }

    // Original Part 2 methods (unchanged)
    private static void sendMessagesFlow() {
        if (maxMessages == 0) {
            setMessageLimit();
        }

        while (messagesSent < maxMessages) {
            String progress = "Sending Message " + (messagesSent + 1) + " of " + maxMessages;
            showMessageDialog(progress, "Message Progress");
            
            Message message = createMessage();
            
            if (message != null) {
                String result = message.sentMessage();
                showMessageDialog(result, "Message Status");
                
                if (result.equals("Message successfully sent.")) {
                    sentMessages.add(message);
                    messageHashes.add(message.getHash());
                    messageIDs.add(message.getMessageID());
                    messagesSent++;
                    displayMessageDetails(message);
                } else if (result.equals("Message successfully stored.")) {
                    storedMessages.add(message);
                    messageHashes.add(message.getHash());
                    messageIDs.add(message.getMessageID());
                    storeMessageToJSON(message);
                } else if (result.equals("Message disregarded.")) {
                    disregardedMessages.add(message);
                    messageHashes.add(message.getHash());
                    messageIDs.add(message.getMessageID());
                }
            } else {
                break; // User cancelled message creation
            }
        }
        
        displayTotalMessages();
        // Reset for next session
        maxMessages = 0;
        messagesSent = 0;
    }

    private static void setMessageLimit() {
        while (true) {
            String input = showInputDialog("How many messages do you wish to send?", "Message Limit");
            if (input == null) {
                maxMessages = 0;
                return; // User cancelled
            }
            
            try {
                maxMessages = Integer.parseInt(input.trim());
                if (maxMessages > 0) {
                    break;
                } else {
                    showMessageDialog("Please enter a positive number.", "Invalid Input");
                }
            } catch (NumberFormatException e) {
                showMessageDialog("Invalid input. Please enter a number.", "Invalid Input");
            }
        }
    }

    private static Message createMessage() {
        Message message = new Message();
        
        // Generate Message ID
        String messageID = generateMessageID();
        message.setMessageID(messageID);
        
        // Get Recipient
        String recipient = getRecipientInput();
        if (recipient == null) return null;
        message.setRecipient(recipient);
        
        // Get Message
        String messageText = getMessageInput();
        if (messageText == null) return null;
        message.setMessage(messageText);
        
        // Generate Hash
        String hash = message.createMessagesHash();
        message.setHash(hash);
        
        return message;
    }

    private static String generateMessageID() {
        Random random = new Random();
        long id = 1000000000L + (long)(random.nextDouble() * 9000000000L);
        return String.valueOf(id);
    }

    private static String getRecipientInput() {
        while (true) {
            String recipient = showInputDialog(
                "Enter recipient cell number:\n\nRequirements:\n- Must start with '+' (international code)\n- Must contain only digits after '+'\n- Total length including '+' should be 10-14 characters\n\nExamples:\n- +2773893002 (South Africa)\n- +441234567890 (UK)\n- +11234567890 (USA)",
                "Recipient Information"
            );
            
            if (recipient == null) return null; // User cancelled
            
            Message tempMessage = new Message();
            tempMessage.setRecipient(recipient.trim());
            
            if (tempMessage.checkRecipientCell()) {
                showMessageDialog("Cell phone number successfully captured.", "Success");
                return recipient.trim();
            } else {
                showMessageDialog(
                    "Cell phone number is incorrectly formatted.\n\nPlease ensure:\n- Starts with '+' followed by country code\n- Contains only digits after '+'\n- Total length 10-14 characters including '+'\n- Examples: +2773893002, +441234567890",
                    "Invalid Phone Number"
                );
            }
        }
    }

    private static String getMessageInput() {
        while (true) {
            String messageText = showInputDialog(
                "Enter your message:\n\nMaximum 250 characters allowed.",
                "Compose Message"
            );
            
            if (messageText == null) return null; // User cancelled
            
            if (messageText.length() <= 250) {
                showMessageDialog("Message ready to send.", "Success");
                return messageText;
            } else {
                int excess = messageText.length() - 250;
                showMessageDialog(
                    "Message exceeds 250 characters by " + excess + " characters.\n\nPlease reduce the message size.",
                    "Message Too Long"
                );
            }
        }
    }

    private static void displayMessageDetails(Message message) {
        String details = message.printMessages();
        showMessageDialog(details, "Message Sent Successfully");
    }

    private static void displayTotalMessages() {
        int total = sentMessages.size();
        String message = "Total messages sent in this session: " + total;
        showMessageDialog(message, "Session Summary");
    }

    private static void registerUser() {
        showMessageDialog("User Registration", "Registration");
        
        String firstName = showInputDialog("Enter your first name:", "First Name");
        if (firstName == null) return;
        
        String lastName = showInputDialog("Enter your last name:", "Last Name");
        if (lastName == null) return;
        
        String cellPhone = getValidatedPhoneInput();
        if (cellPhone == null) return;
        
        String username = getValidatedUsernameInput();
        if (username == null) return;
        
        String password = getValidatedPasswordInput();
        if (password == null) return;
        
        users.add(new User(firstName, lastName, cellPhone, username, password));
        showMessageDialog("Registration successful! You can now login.", "Registration Complete");
    }

    private static String getValidatedPhoneInput() {
        while (true) {
            String cellPhone = showInputDialog(
                "Enter your cell phone:\n\nFormat: XXX-XXX-XXXX\nExample: 123-456-7890",
                "Phone Number"
            );
            if (cellPhone == null) return null;
            
            if (Pattern.matches("^\\d{3}-\\d{3}-\\d{4}$", cellPhone.trim())) {
                return cellPhone.trim();
            } else {
                showMessageDialog(
                    "Invalid phone number format.\n\nPlease use: XXX-XXX-XXXX\nExample: 123-456-7890",
                    "Invalid Format"
                );
            }
        }
    }

    private static String getValidatedUsernameInput() {
        while (true) {
            String username = showInputDialog(
                "Enter a username:\n\nMust contain at least one underscore (_)",
                "Username"
            );
            if (username == null) return null;
            
            if (Pattern.matches(".*_.*", username.trim())) {
                return username.trim();
            } else {
                showMessageDialog(
                    "Username must contain at least one underscore (_).\n\nExample: john_doe, user_name123",
                    "Invalid Username"
                );
            }
        }
    }

    private static String getValidatedPasswordInput() {
        while (true) {
            String password = showInputDialog(
                "Enter a password:\n\nRequirements:\n- Minimum 8 characters\n- At least one uppercase letter\n- At least one lowercase letter\n- At least one number",
                "Password"
            );
            if (password == null) return null;
            
            if (Pattern.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$", password)) {
                return password;
            } else {
                showMessageDialog(
                    "Password does not meet requirements.\n\nPlease ensure:\n- Minimum 8 characters\n- At least one uppercase letter (A-Z)\n- At least one lowercase letter (a-z)\n- At least one number (0-9)",
                    "Invalid Password"
                );
            }
        }
    }

    private static void loginUser() {
        if (users.isEmpty()) {
            showMessageDialog("No users registered yet. Please register first.", "No Users");
            return;
        }
        
        String username = showInputDialog("Enter your username:", "Login");
        if (username == null) return;
        
        String password = showInputDialog("Enter your password:", "Login");
        if (password == null) return;
        
        for (User user : users) {
            if (user.getUsername().equals(username.trim()) && user.getPassword().equals(password)) {
                showMessageDialog("Login successful!\n\nWelcome to QuickChat, " + username + "!", "Login Successful");
                isLoggedIn = true;
                currentUser = username.trim();
                return;
            }
        }
        
        showMessageDialog("Invalid username or password. Please try again.", "Login Failed");
    }

    // GUI Helper Methods
    private static void showMessageDialog(String message, String title) {
        JOptionPane.showMessageDialog(null, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private static String showInputDialog(String message, String title) {
        return JOptionPane.showInputDialog(null, message, title, JOptionPane.QUESTION_MESSAGE);
    }

    private static int showOptionDialog(String message, String title, String[] options) {
        return JOptionPane.showOptionDialog(
            null,
            message,
            title,
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null,
            options,
            options[0]
        );
    }
}
package com.mycompany.quickchat.part1;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class MessageStorage {

    // the five arrays the brief wants
    private static final List<Message> sentMessages = new ArrayList<>();
    private static final List<Message> disregardedMessages = new ArrayList<>();
    private static final List<Message> storedMessages = new ArrayList<>();
    private static final List<String> messageHashes = new ArrayList<>();
    private static final List<String> messageIds = new ArrayList<>();

    private static final String JSON_FILE = "storedMessages.json";
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    // load whatever is already in the json file when app starts
    static {
        loadStoredMessagesFromJson();
    }

    // dump msg into the right list based on its flag
    public static void addMessage(Message msg) {
        switch (msg.getFlag()) {
            case "Sent":
                sentMessages.add(msg);
                messageHashes.add(msg.getHash());
                messageIds.add(msg.getMessageId());
                break;
            case "Disregard":
                disregardedMessages.add(msg);
                break;
            case "Stored":
                storedMessages.add(msg);
                storeMessageToJson(msg);
                break;
        }
    }

    // save to json, but don't add duplicates (same id)
    public static void storeMessageToJson(Message msg) {
        boolean exists = storedMessages.stream()
                .anyMatch(m -> m.getMessageId().equals(msg.getMessageId()));
        if (!exists) storedMessages.add(msg);

        try (Writer w = new FileWriter(JSON_FILE)) {
            gson.toJson(storedMessages, w);
        } catch (IOException e) {
            System.err.println("JSON write error: " + e.getMessage());
        }
    }

    // read json into the stored list
    private static void loadStoredMessagesFromJson() {
        File f = new File(JSON_FILE);
        if (!f.exists()) return;

        try (Reader r = new FileReader(f)) {
            Type t = new TypeToken<ArrayList<Message>>() {}.getType();
            List<Message> loaded = gson.fromJson(r, t);
            if (loaded != null) {
                storedMessages.clear();
                storedMessages.addAll(loaded);
            }
        } catch (IOException e) {
            System.err.println("JSON read error: " + e.getMessage());
        }
    }

    // (a) who sent, who received
    public static String displaySenderAndRecipient() {
        StringBuilder sb = new StringBuilder();
        for (Message m : storedMessages) {
            sb.append("Sender: ").append(m.getSender())
              .append(" | Recipient: ").append(m.getRecipient())
              .append("\n");
        }
        return sb.toString();
    }

    // (b) longest msg by char count
    public static String displayLongestMessage() {
        if (storedMessages.isEmpty()) return "No stored messages.";
        Message longest = storedMessages.get(0);
        for (Message m : storedMessages) {
            if (m.getMessageText().length() > longest.getMessageText().length()) {
                longest = m;
            }
        }
        return longest.getMessageText();
    }

    // (c) search by id, show recipient + msg
    public static String searchByMessageId(String id) {
        for (Message m : storedMessages) {
            if (m.getMessageId().equals(id)) {
                return "Recipient: " + m.getRecipient() + "\nMessage: " + m.getMessageText();
            }
        }
        return "Message not found.";
    }

    // (d) all msgs for one recipient
    public static String searchByRecipient(String recipient) {
        StringBuilder sb = new StringBuilder();
        for (Message m : storedMessages) {
            if (m.getRecipient().equals(recipient)) {
                sb.append(m.getMessageText()).append("\n");
            }
        }
        return sb.length() == 0 ? "No messages found for this recipient." : sb.toString();
    }

    // (e) delete by hash, then rewrite the json
    public static String deleteByHash(String hash) {
        Message target = null;
        for (Message m : storedMessages) {
            if (m.getHash().equals(hash)) {
                target = m;
                break;
            }
        }
        if (target == null) return "Message with hash " + hash + " not found.";

        storedMessages.remove(target);
        try (Writer w = new FileWriter(JSON_FILE)) {
            gson.toJson(storedMessages, w);
        } catch (IOException e) {
            System.err.println("JSON write error: " + e.getMessage());
        }
        return "Message: \"" + target.getMessageText() + "\" successfully deleted.";
    }

    // (f) full report - hash, recipient, msg per entry
    public static String displayReport() {
        StringBuilder sb = new StringBuilder("--- Stored Messages Report ---\n");
        for (Message m : storedMessages) {
            sb.append("Message Hash: ").append(m.getHash()).append("\n")
              .append("Recipient: ").append(m.getRecipient()).append("\n")
              .append("Message: ").append(m.getMessageText()).append("\n")
              .append("-----------------------------\n");
        }
        return sb.toString();
    }

    // getters used by tests
    public static List<Message> getSentMessages()        { return sentMessages; }
    public static List<Message> getDisregardedMessages() { return disregardedMessages; }
    public static List<Message> getStoredMessages()      { return storedMessages; }
    public static List<String>  getMessageHashes()       { return messageHashes; }
    public static List<String>  getMessageIds()          { return messageIds; }

    // wipe everything - handy for tests
    public static void clearAll() {
        sentMessages.clear();
        disregardedMessages.clear();
        storedMessages.clear();
        messageHashes.clear();
        messageIds.clear();
        new File(JSON_FILE).delete();
    }
}
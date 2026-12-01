package com.mycompany.quickchat.part1;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Message {

    private String messageId;
    private int messageNumber;
    private String recipient;
    private String messageText;
    private String flag;
    private String sender;
    private String hash;

    // keep all sent msgs + running count here (static = survives across objects)
    private static final List<Message> allSentMessages = new ArrayList<>();
    private static int totalSentMessages = 0;

    // normal constructor - id and hash auto-generated
    public Message(int messageNumber, String recipient, String messageText) {
        this.messageNumber = messageNumber;
        this.recipient = recipient;
        this.messageText = messageText;
        this.messageId = generateMessageId();
        this.hash = createMessageHash();
    }

    // overload for tests where I need a specific id
    public Message(int messageNumber, String recipient, String messageText, String messageId) {
        this.messageNumber = messageNumber;
        this.recipient = recipient;
        this.messageText = messageText;
        this.messageId = messageId;
        this.hash = createMessageHash();
    }

    // id must be max 10 chars
    public boolean checkMessageID() {
        return messageId != null && messageId.length() <= 10;
    }

    // SA number: +27 then exactly 9 digits
    // regex adapted from Part 1 brief requirement (international code + 9 digits)
    public boolean checkRecipientCell() {
        return recipient != null && recipient.matches("^\\+27[0-9]{9}$");
    }

    // first 2 digits of id : msg number : first+last word, all uppercase
    public String createMessageHash() {
        String firstTwo = messageId.substring(0, 2);
        String firstWord = "";
        String lastWord = "";
        String[] words = messageText.trim().split("\\s+");
        if (words.length > 0) {
            firstWord = words[0];
            lastWord = words[words.length - 1];
        }
        return (firstTwo + ":" + messageNumber + ":" + firstWord + lastWord).toUpperCase();
    }

    // 1=send 2=store 3=discard, returns the right message per brief
    public String SentMessage(int choice) {
        switch (choice) {
            case 1:
                this.flag = "Sent";
                allSentMessages.add(this);
                totalSentMessages++;
                return "Message successfully sent.";
            case 2:
                this.flag = "Stored";
                return "Message successfully stored.";
            case 3:
                this.flag = "Disregard";
                return "Press 0 to delete the message.";
            default:
                return "Invalid choice.";
        }
    }

    // dump every sent msg (mainly for tests)
    public String printMessages() {
        StringBuilder sb = new StringBuilder();
        for (Message m : allSentMessages) {
            sb.append(m.getDetails()).append("\n");
        }
        return sb.toString();
    }

    // just return the counter
    public int returnTotalMessagess() {
        return totalSentMessages;
    }

    // write this msg into the json file
    public void storeMessage() {
        MessageStorage.storeMessageToJson(this);
    }

    // random 10 digit id
    private String generateMessageId() {
        Random rand = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10; i++) sb.append(rand.nextInt(10));
        return sb.toString();
    }

    // <250 check for the message body
    public boolean checkMessageLength() {
        return messageText != null && messageText.length() <= 250;
    }

    public String getMessageId()        { return messageId; }
    public int    getMessageNumber()    { return messageNumber; }
    public String getRecipient()        { return recipient; }
    public String getMessageText()      { return messageText; }
    public String getFlag()             { return flag; }
    public void   setFlag(String flag)  { this.flag = flag; }
    public String getSender()           { return sender; }
    public void   setSender(String s)   { this.sender = s; }
    public String getHash()             { return hash; }

    // order matters for the brief: ID, hash, recipient, message
    public String getDetails() {
        return "Message ID: " + messageId + "\n" +
               "Message Hash: " + hash + "\n" +
               "Recipient: " + recipient + "\n" +
               "Message: " + messageText;
    }
}
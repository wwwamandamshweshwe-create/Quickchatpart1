package com.mycompany.quickchat.part1;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class MessageStorageTest {

    private Message msg1, msg2, msg3, msg4, msg5;

    @Before
    public void setUp() {
        MessageStorage.clearAll();

        // msg1 - Sent
        msg1 = new Message(0, "+27834557896", "Did you get the cake?");
        msg1.setSender("Developer");
        msg1.setFlag("Sent");
        MessageStorage.addMessage(msg1);

        // msg2 - Stored
        msg2 = new Message(1, "+27838884567", "Where are you? You are late! I have asked you to be on time.");
        msg2.setSender("Developer");
        msg2.setFlag("Stored");
        MessageStorage.addMessage(msg2);

        // msg3 - Disregard
        msg3 = new Message(2, "+27834484567", "Yohoooo, I am at your gate.");
        msg3.setSender("Developer");
        msg3.setFlag("Disregard");
        MessageStorage.addMessage(msg3);

        // msg4 - Sent (using exact ID from test data)
        msg4 = new Message(3, "0838884567", "It is dinner time !", "0838884567");
        msg4.setSender("Developer");
        msg4.setFlag("Sent");
        MessageStorage.addMessage(msg4);

        // msg5 - Stored
        msg5 = new Message(4, "+27838884567", "Ok, I am leaving without you.");
        msg5.setSender("Developer");
        msg5.setFlag("Stored");
        MessageStorage.addMessage(msg5);
    }

    @Test
    public void testSentMessagesArrayCorrectlyPopulated() {
        assertEquals("Did you get the cake?", MessageStorage.getSentMessages().get(0).getMessageText());
        assertEquals("It is dinner time !",  MessageStorage.getSentMessages().get(1).getMessageText());
    }

    @Test
    public void testDisplayLongestMessage() {
        assertEquals("Where are you? You are late! I have asked you to be on time.",
                MessageStorage.displayLongestMessage());
    }

    @Test
    public void testSearchByMessageId() {
        // MUST USE assertEquals exact string
        String expected = "Recipient: 0838884567\nMessage: It is dinner time !";
        assertEquals(expected, MessageStorage.searchByMessageId("0838884567"));
    }

    @Test
    public void testSearchByRecipient() {
        // MUST USE assertEquals exact string
        String expected = "Where are you? You are late! I have asked you to be on time.\n" +
                          "Ok, I am leaving without you.\n";
        assertEquals(expected, MessageStorage.searchByRecipient("+27838884567"));
    }

    @Test
    public void testDeleteByHash() {
        String expected = "Message: \"Where are you? You are late! I have asked you to be on time.\" successfully deleted.";
        assertEquals(expected, MessageStorage.deleteByHash(msg2.getHash()));
    }

    @Test
    public void testDisplayReport() {
        // MUST USE assertEquals with exact formatting
        String expected = "--- Stored Messages Report ---\n" +
                          "Message Hash: " + msg2.getHash() + "\n" +
                          "Recipient: +27838884567\n" +
                          "Message: Where are you? You are late! I have asked you to be on time.\n" +
                          "-----------------------------\n" +
                          "Message Hash: " + msg5.getHash() + "\n" +
                          "Recipient: +27838884567\n" +
                          "Message: Ok, I am leaving without you.\n" +
                          "-----------------------------\n";
        assertEquals(expected, MessageStorage.displayReport());
    }
}
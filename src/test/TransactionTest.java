package test;

import main.Transaction;
import org.junit.Test;

import static org.junit.Assert.assertTrue;

public class TransactionTest {
    @Test
    public void testDescriptionShowsTimestampTypeAndAmount() {
        Transaction transaction = new Transaction("Deposit", 12.50);

        String description = transaction.toString();

        assertTrue(description.contains(transaction.getTimestamp().toString()));
        assertTrue(description.contains("Deposit"));
        assertTrue(description.contains(String.format("$%.2f", 12.50)));
    }
}
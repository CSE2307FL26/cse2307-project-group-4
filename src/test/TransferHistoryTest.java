
package test;

import main.BankAccount;
import main.Transaction;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import java.util.List;

public class TransferHistoryTest {

    @Test
    public void testSuccessfulTransferHistory() {
        BankAccount sender = new BankAccount();
        BankAccount receiver = new BankAccount();

        sender.deposit(200);
        sender.transfer(50, receiver);

        List<Transaction> senderHistory =
                sender.getTransactionHistory();

        List<Transaction> receiverHistory =
                receiver.getTransactionHistory();

        assertEquals(2, senderHistory.size());
        assertEquals("Outgoing Transfer",
                     senderHistory.get(1).getType());
        assertEquals(50.0,
                     senderHistory.get(1).getAmount(), 0.01);

        assertEquals(1, receiverHistory.size());
        assertEquals("Incoming Transfer",
                     receiverHistory.get(0).getType());
        assertEquals(50.0,
                     receiverHistory.get(0).getAmount(), 0.01);

        assertEquals(150.0, sender.getBalance(), 0.01);
        assertEquals(50.0, receiver.getBalance(), 0.01);
    }

    @Test
    public void testFailedTransferNotRecorded() {
        BankAccount sender = new BankAccount();
        BankAccount receiver = new BankAccount();

        sender.deposit(25);

        assertThrows(IllegalArgumentException.class,
                () -> sender.transfer(50, receiver));

        assertEquals(1, sender.getTransactionHistory().size());
        assertTrue(receiver.getTransactionHistory().isEmpty());
        assertEquals(25.0, sender.getBalance(), 0.01);
        assertEquals(0.0, receiver.getBalance(), 0.01);
    }

    @Test
    public void testClosedDestinationDoesNotReceiveTransfer() {
        BankAccount sender = new BankAccount();
        BankAccount receiver = new BankAccount();

        sender.deposit(100);
        receiver.close();

        assertThrows(IllegalArgumentException.class,
                () -> sender.transfer(25, receiver));

        assertEquals(100.0, sender.getBalance(), 0.01);
        assertEquals(0.0, receiver.getBalance(), 0.01);
        assertEquals(1, sender.getTransactionHistory().size());
        assertTrue(receiver.getTransactionHistory().isEmpty());
    }

    @Test
    public void testCannotTransferToSameAccount() {
        BankAccount account = new BankAccount();
        account.deposit(100);

        assertThrows(IllegalArgumentException.class,
                () -> account.transfer(25, account));

        assertEquals(100.0, account.getBalance(), 0.01);
        assertEquals(1, account.getTransactionHistory().size());
    }
}

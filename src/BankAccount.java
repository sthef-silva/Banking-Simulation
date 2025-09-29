/*  Name: Sthefanny Silva   
    Course: CNT 4714 Fall 2025      Assignment title: Project 2 Silva, Sthefanny  
    Project 2 – Synchronized/Cooperating Threads – A  Banking Simulation 
     Due Date: September 28, 2025 
*/ 

package src;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.Condition;

// --------- Shared Resource ------------ 
final class BankAccount {
    final String name;
    // await/signals semantics
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition fundsAvailable = lock.newCondition();
    private long balance; // store in cents to avoid FP

    BankAccount(String name) { this.name = name; this.balance = 0; }

    ReentrantLock lock() { return lock; }
    Condition fundsAvailable() { return fundsAvailable; }

    long balanceCents() {
        lock.lock();
        try { return balance; } finally { lock.unlock(); }
    }

    // waiting withdrawers afterwards
    void depositCents(long amount) {
        lock.lock();
        try {
            balance += amount;
            fundsAvailable.signalAll(); // wake all waiting withdrawals
        } finally { lock.unlock(); }
    }

    // check used by transfer 
    boolean tryWithdrawCents(long amount) {
        lock.lock();
        try {
            if (balance >= amount) { balance -= amount; return true; }
            return false;
        } finally { lock.unlock(); }
    }

    // wait until enough funds
    void awaitFunds(long needed) throws InterruptedException {
        lock.lock();
        try {
            while (balance < needed) fundsAvailable.await();
        } finally { lock.unlock(); }
    }
}

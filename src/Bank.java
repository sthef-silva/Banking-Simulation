/*  Name: Sthefanny Silva   
    Course: CNT 4714 Fall 2025      Assignment title: Project 2 Silva, Sthefanny  
    Project 2 – Synchronized/Cooperating Threads – A  Banking Simulation 
     Due Date: September 28, 2025 
*/ 

package src;
import java.util.Random;
import java.util.Arrays;
import java.util.Comparator;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;


// --------- Bank Coordinator ------------ 
final class Bank {
    final BankAccount[] accounts;
    final AtomicInteger txnNo = new AtomicInteger(1);
    final FlaggedCsvLogger logger;
    final Random rnd = new Random();

    Bank(String... names) {
        accounts = new BankAccount[names.length];
        for (int i = 0; i < names.length; i++) accounts[i] = new BankAccount(names[i]);
        logger = new FlaggedCsvLogger("transactions.csv");
    }

    // random agent selection
    BankAccount randomAccount() { return accounts[new Random().nextInt(accounts.length)]; }

    // console helpers
    static String dollars(long cents) { return String.format("$%,d.%02d", cents/100, Math.abs(cents%100)); }

    void printLine(String s) { System.out.println(s); }

    // --------- deposit ------------ 
    void doDeposit(BankAccount acct, long amountCents, String agentName) {
        acct.depositCents(amountCents);
        int n = txnNo.getAndIncrement();
        boolean flagged = (amountCents > 45000);
        if (flagged) logger.flag("DEPOSIT", acct.name, amountCents, n);
        printLine(String.format("%s deposits %s into %s  -> balance %s    [%d]%s",
                agentName, dollars(amountCents), acct.name, dollars(acct.balanceCents()), n,
                flagged ? "  **FLAGGED**" : ""));
    }

    // --------- withdrawal ------------ 
    void doWithdrawal(BankAccount acct, long amountCents, String agentName) throws InterruptedException {
        // fast path
        if (!acct.tryWithdrawCents(amountCents)) {
            // block until funds
            acct.awaitFunds(amountCents);
            // then withdraw (must succeed now)
            acct.tryWithdrawCents(amountCents);
        }
        int n = txnNo.getAndIncrement();
        boolean flagged = (amountCents > 9000);
        if (flagged) logger.flag("WITHDRAW", acct.name, amountCents, n);
        printLine(String.format("%s withdraws %s from %s -> balance %s   [%d]%s",
                agentName, dollars(amountCents), acct.name, dollars(acct.balanceCents()), n,
                flagged ? "  **FLAGGED**" : ""));
    }

    // --------- transfer ------------ 
    void tryTransfer(BankAccount from, BankAccount to, long amountCents, String agentName) {
        if (from == to) return; // ignore self-transfer
        BankAccount a = from.name.compareTo(to.name) <= 0 ? from : to;
        BankAccount b = (a == from) ? to : from;

        // non-blocking: tryLock both; if fail, release & retry later (caller controls sleep/retry)
        if (!a.lock().tryLock()) return;
        try {
            if (!b.lock().tryLock()) return;
            try {
                if (from.balanceCents() >= amountCents) {
                    // withdraw from 'from' and deposit to 'to' under both locks
                    from.tryWithdrawCents(amountCents);
                    to.depositCents(amountCents);
                    int n = txnNo.getAndIncrement();
                    printLine(String.format("%s transfers %s from %s -> %s | balances: %s=%s, %s=%s  [%d]",
                            agentName, dollars(amountCents), from.name, to.name,
                            from.name, dollars(from.balanceCents()), to.name, dollars(to.balanceCents()), n));
                } // else abort silently (per spec)
            } finally { b.lock().unlock(); }
        } finally { a.lock().unlock(); }
    }

    // --------- audit ------------ 
void tryAudit(String agentName) {
    // collect locks for all accounts
    ReentrantLock[] locks = new ReentrantLock[accounts.length];
    for (int i = 0; i < accounts.length; i++) locks[i] = accounts[i].lock();

    // sort by identity for a global order (avoids deadlock)
    Arrays.sort(locks, Comparator.comparingInt(System::identityHashCode));

    // try to acquire all; if any fail, release what we grabbed and bail
    int acquired = 0;
    for (; acquired < locks.length; acquired++) {
        if (!locks[acquired].tryLock()) {
            for (int j = acquired - 1; j >= 0; j--) locks[j].unlock();
            return;
        }
    }

    try {
        //produce consistent snapshot
        StringBuilder sb = new StringBuilder();
        sb.append(agentName).append(" =================\n");
        sb.append("AUDIT begins...\n");

        long total = 0;
        for (BankAccount a : accounts) {
            long bal = a.balanceCents();
            total += bal;
            sb.append("   ").append(a.name)
              .append(" balance = ").append(Bank.dollars(bal))
              .append("\n");
        }
        sb.append("   TOTAL balance across accounts = ")
          .append(Bank.dollars(total)).append("\n");
        sb.append("   Transactions since start = ").append(txnNo.get() - 1).append("\n");
        sb.append("AUDIT complete.\n");
        sb.append(agentName).append(" =================\n");
        printLine(sb.toString());
    } finally {
        for (int i = locks.length - 1; i >= 0; i--) locks[i].unlock();
        }
    }
}




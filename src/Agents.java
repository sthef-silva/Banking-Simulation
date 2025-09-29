/*  Name: Sthefanny Silva   
    Course: CNT 4714 Fall 2025      Assignment title: Project 2 Silva, Sthefanny  
    Project 2 – Synchronized/Cooperating Threads – A  Banking Simulation 
     Due Date: September 28, 2025 
*/ 

package src;
import java.util.Random;

// --------- Agent Base ------------ 
abstract class Agent implements Runnable {
    protected final Bank bank;
    protected final String name;
    protected final Random rnd = new Random();

    Agent(Bank bank, String name) { this.bank = bank; this.name = name; }

    abstract void step() throws Exception;
    abstract int maxSleepMs();

    public final void run() {
        try {
            while (true) {
                try { step(); } catch (Exception ignored) {}
                Thread.sleep(rnd.nextInt(maxSleepMs() + 1));
            }
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}

// 1. depositor agent
final class Depositor extends Agent {
    Depositor(Bank b, int id) { super(b, "Agent DT" + id); }
    void step() {
        BankAccount a = bank.randomAccount();
        long amt = (1 + rnd.nextInt(600)) * 100L; // $1..$600
        bank.doDeposit(a, amt, name);
    }
    int maxSleepMs() { return 120; }
}

// 2. withdrawal agent
final class Withdrawer extends Agent {
    Withdrawer(Bank b, int id) { super(b, "Agent WT" + id); }
    void step() throws Exception {
        BankAccount a = bank.randomAccount();
        long amt = (1 + rnd.nextInt(99)) * 100L; // $1..$99
        bank.doWithdrawal(a, amt, name);
    }
    int maxSleepMs() { return 60; }
}

//3. transfer agent
final class Transferer extends Agent {
    Transferer(Bank b, int id) { super(b, "Agent XF" + id); }
    void step() {
        BankAccount from = bank.accounts[rnd.nextInt(bank.accounts.length)];
        BankAccount to   = bank.accounts[rnd.nextInt(bank.accounts.length)];
        long amt = (1 + rnd.nextInt(99)) * 100L; // keep modest to avoid growth
        bank.tryTransfer(from, to, amt, name);
    }
    int maxSleepMs() { return 250; }
}

//4. internal audit agent
final class InternalAuditor extends Agent {
    InternalAuditor(Bank b) { super(b, "=================INTERNAL AUDITOR"); }
    void step() { bank.tryAudit(name); }
    int maxSleepMs() { return 900; }
}

//5. U.S. Department of the Treasury agent
final class TreasuryAuditor extends Agent {
    TreasuryAuditor(Bank b) { super(b, "=================US TREASURY AUDITOR"); }
    void step() { bank.tryAudit(name); }
    int maxSleepMs() { return 1600; }
}

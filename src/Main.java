/*  Name: Sthefanny Silva   
    Course: CNT 4714 Fall 2025      Assignment title: Project 2 Silva, Sthefanny  
    Project 2 – Synchronized/Cooperating Threads – A  Banking Simulation 
     Due Date: September 28, 2025 
*/ 

package src;
import java.util.concurrent.*;

public class Main {
    public static void main(String[] args) {
        // two accounts on startup
        Bank bank = new Bank("Acct A", "Acct B");

        //Use fixedthreadpool
        ExecutorService pool = Executors.newFixedThreadPool(19); /*total concurrent agents */

        // 5 depositors
        for (int i = 1; i <= 5; i++) pool.submit(new Depositor(bank, i));
        // 10 withdrawers
        for (int i = 1; i <= 10; i++) pool.submit(new Withdrawer(bank, i));
        // 2 transfers
        for (int i = 1; i <= 2; i++) pool.submit(new Transferer(bank, i));
        // 1 internal agent
        pool.submit(new InternalAuditor(bank));
        // 1 treasury agent
        pool.submit(new TreasuryAuditor(bank));

        // let it run; in your screenshots/redirect, CTRL C to kill when you have 750+ txns
    }
}


/*  Name: Sthefanny Silva   
    Course: CNT 4714 Fall 2025      Assignment title: Project 2 Silva, Sthefanny  
    Project 2 – Synchronized/Cooperating Threads – A  Banking Simulation 
     Due Date: September 28, 2025 
*/ 

package src;
import java.io.Closeable;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


final class FlaggedCsvLogger implements Closeable {
    private final PrintWriter out;
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss");

    FlaggedCsvLogger(String path) {
        try {
            boolean newFile = !(new java.io.File(path)).exists();
            out = new PrintWriter(new FileWriter(path, true), true);
            if (newFile) out.println("timestamp,txn_no,type,account,amount_cents");
        } catch (IOException e) { throw new RuntimeException(e); }
    }

    synchronized void flag(String type, String account, long amountCents, int txnNo) {
        out.printf("%s,%d,%s,%s,%d%n", LocalDateTime.now().format(fmt), txnNo, type, account, amountCents);
    }

    public void close() { out.close(); }
}

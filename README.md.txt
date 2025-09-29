# CNT 4714 – Project 2: Banking Simulation

**Author:** Sthefanny Silva  
**Course:** CNT 4714 – Fall 2025  
**Assignment:** Project 2 – Synchronized/Cooperating Threads – A Banking Simulation  
**Due:** September 28, 2025  


## Description

This program simulates a **multi-threaded banking system** where multiple types of agents operate on shared accounts:

- **5 Depositors**: perform non-blocking deposits ($1–$600)  
- **10 Withdrawers**: perform blocking withdrawals ($1–$99, wait until funds available)  
- **2 Transferers**: perform atomic transfers ($1–$99, never block if insufficient funds)  
- **1 Internal Auditor**: periodically audits all accounts, ensuring no interleaving with other agents  
- **1 U.S. Treasury Auditor**: performs less frequent audits  

**Synchronization:**  
- Uses `ReentrantLock` and `Condition` (no `synchronized`).  
- Prevents race conditions and deadlock (lock ordering for transfers).  

**Flagged Transactions:**  
- Deposits **>$450** and withdrawals **>$90** are flagged and logged to `transactions.csv`.  
- Console output also shows `**FLAGGED**` markers.  

**Audits:**  
- Acquire all account locks simultaneously.  
- Print a snapshot of all balances, total funds, and transaction count.  
- No agent operations interleave during an audit.  


## How to Build

From the project root (folder containing `src` and `bin`):

### Windows (PowerShell)
```powershell
javac -d bin src\*.java

## How to Run
java -cp bin src.Main > run_output.txt

### Starting Fresh (clear outputs)
Remove-Item -ErrorAction SilentlyContinue run_output.txt, transactions.csv
java -cp bin src.Main > run_output.txt
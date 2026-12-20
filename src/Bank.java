import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Банк: хранит счета, выполняет операции, ведёт журнал.
 *
 * При переводе локи двух счетов берутся в порядке возрастания id,
 * чтобы избежать дедлока. Все изменения баланса — под монитором счёта.
 */
public class Bank {
    public final List<Account> accs = new ArrayList<>();
    public final ConcurrentLinkedQueue<String> log = new ConcurrentLinkedQueue<>();
    public final AtomicInteger okCnt = new AtomicInteger(0);
    public final AtomicInteger failCnt = new AtomicInteger(0);

    public Bank(int n, long initBal) {
        for (int i = 0; i < n; i++) {
            accs.add(new Account(i, initBal));
        }
    }

    // Пополнение счёта.
    public void deposit(int id, long amt) {
        Account a = accs.get(id);

        synchronized (a) {
            a.setBal(a.getBal() + amt);
            log.add("DEP id=" + id + " amt=" + amt);
            okCnt.incrementAndGet();
        }
    }

    // Снятие. Возвращает false, если денег не хватает.
    public boolean withdraw(int id, long amt) {
        Account a = accs.get(id);
        synchronized (a) {
            if (a.getBal() < amt) {
                failCnt.incrementAndGet();
                return false;
            }
            a.setBal(a.getBal() - amt);
            log.add("WDR id=" + id + " amt=" + amt);
            okCnt.incrementAndGet();
            return true;}
    }

    // Перевод между счетами. Возвращает false, если не хватило денег
    // или если from == to.
    public boolean transfer(int fromId, int toId, long amt) {
        if (fromId == toId) {
            failCnt.incrementAndGet();
            return false;}
        Account a = accs.get(fromId);
        Account b = accs.get(toId);
        Account first, second;
        if (a.id < b.id) {
            first = a;
            second = b;
        } else {
            first = b;
            second = a;

        }

        synchronized (first) {
            synchronized (second) {
                if (a.getBal() < amt) {
                    failCnt.incrementAndGet();
                    return false;
                }
                a.setBal(a.getBal() - amt);
                b.setBal(b.getBal() + amt);
                log.add("TRF " + fromId + "->" + toId + " amt=" + amt);
                okCnt.incrementAndGet();
                return true;
            }
        }

    }
    public long totalBal() {
        long sum = 0;
        for (Account a : accs) {
            sum += a.getBal();
        }
        return sum;
    }
}

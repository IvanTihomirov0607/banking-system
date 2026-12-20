/**
 * Один банковский счёт.
 * Все операции с балансом синхронизированы по этому объекту.
 */
public class Account {
    public final int id;
    private long bal;

    public Account(int id, long bal) {
        this.id = id;
        this.bal = bal;
    }

    public synchronized long getBal() {
        return bal;}

    public synchronized void setBal(long b) {
        bal = b;
    }
}

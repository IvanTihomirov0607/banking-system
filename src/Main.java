import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

/**
 * Демо: тысячи параллельных переводов между счетами.
 */
public class Main {
    public static void main(String[] args) throws Exception {
        int nAcc = 100;         // количество счетов
        int nThr = 8;           // количество потоков
        int nOps = 10000;       // количество попыток перевода
        long initBal = 10000;   // начальный баланс каждого счёта

        Bank bank = new Bank(nAcc, initBal);
        long sum0 = bank.totalBal();

        System.out.println("Счетов:         " + nAcc);
        System.out.println("Потоков:        " + nThr);
        System.out.println("Попыток:        " + nOps);
        System.out.println("Нач. баланс:    " + initBal);
        System.out.println("Сумма до:       " + sum0);
        System.out.println();

        ExecutorService pool = Executors.newFixedThreadPool(nThr);
        int perThr = nOps / nThr;

        for (int t = 0; t < nThr; t++)
        {
            pool.submit(() -> {
                for (int i = 0; i < perThr; i++) {
                    int from = ThreadLocalRandom.current().nextInt(nAcc);
                    int to = ThreadLocalRandom.current().nextInt(nAcc);
                    long amt = ThreadLocalRandom.current().nextLong(1, 1000);
                    bank.transfer(from, to, amt);

                }
            });
        }

        pool.shutdown();
        if (!pool.awaitTermination(1, TimeUnit.MINUTES)) {
            pool.shutdownNow();

        }

        long sum1 = bank.totalBal();
        System.out.println("=== Отчёт ===");
        System.out.println("Успешных:       " + bank.okCnt.get());
        System.out.println("Отклонённых:    " + bank.failCnt.get());
        System.out.println("Записей в логе: " + bank.log.size());
        System.out.println("Сумма после:    " + sum1);
        System.out.println("Сумма сохранена: " + (sum0 == sum1));

        boolean noNeg = true;
        for (Account a : bank.accs) {

            if (a.getBal() < 0) {
                noNeg = false;
                System.out.println("ОТРИЦАТЕЛЬНЫЙ: id=" + a.id + " bal=" + a.getBal());
            }
        }
        System.out.println("Без отрицательных: " + noNeg);

        System.out.println();
        System.out.println("=== Проверка deposit/withdraw ===");
        long b0 = bank.accs.get(0).getBal();
        bank.deposit(0, 500);
        System.out.println("счёт 0 после deposit 500: " + bank.accs.get(0).getBal() + " (было " + b0 + ")");
        boolean w1 = bank.withdraw(0, 200);
        System.out.println("withdraw 200 -> " + w1 + ", счёт 0: " + bank.accs.get(0).getBal());
        boolean w2 = bank.withdraw(0, 99999999);
        System.out.println("withdraw 99999999 -> " + w2 + " (должно быть false)");}
}

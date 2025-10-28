import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

public class BankAccount {
    private final ReentrantLock lock = new ReentrantLock();
    private final String accountNumber;
    private double balance;

    public BankAccount(String accountNumber, double initialBalance) {
        this.accountNumber = accountNumber;
        this.balance = initialBalance;
    }

    /**
     * Выполняет перевод денег на другой счет с защитой от deadlock
     */
    public boolean transfer(BankAccount to, double amount) {
        boolean thisLocked = false;
        boolean toLocked = false;
        try {
            // Попытка получить lock этого счета
            thisLocked = lock.tryLock(1, TimeUnit.SECONDS);
            if (!thisLocked) {
                System.out.printf("[%s] Не удалось захватить лок для %s%n", Thread.currentThread().getName(), this.accountNumber);
                return false;
            }

            // Попытка получить lock другого счета
            toLocked = to.lock.tryLock(1, TimeUnit.SECONDS);
            if (!toLocked) {
                System.out.printf("[%s] Не удалось захватить лок для %s, откат %s%n", Thread.currentThread().getName(), to.accountNumber, this.accountNumber);
                return false;
            }

            // Обе блокировки получены
            if (this.balance < amount) {
                System.out.printf("[%s] Недостаточно средств на %s для перевода %.2f%n", Thread.currentThread().getName(), this.accountNumber, amount);
                return false;
            }

            this.balance -= amount;
            to.balance += amount;

            System.out.printf("[%s] Успешный перевод %.2f от %s -> %s%n", Thread.currentThread().getName(), amount, this.accountNumber, to.accountNumber);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.printf("[%s] Прерывание при попытке получить лок: %s%n", Thread.currentThread().getName(), e.getMessage());
            return false;
        } finally {
            // Освобождаем в обратном порядке только если захватили
            if (toLocked) {
                to.lock.unlock();
            }
            if (thisLocked) {
                lock.unlock();
            }
        }
    }

    public double getBalance() {
        lock.lock();
        try {
            return balance;
        } finally {
            lock.unlock();
        }
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    @Override
    public String toString() {
        return String.format("Account[%s]: %.2f", accountNumber, getBalance());
    }
}

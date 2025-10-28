# Лабораторная работа: ReentrantLock и Condition Variables
Проект содержит полное решение лабораторной работы (задания 1-4).

## Файлы
- BankAccount.java
- BankTransferTest.java
- BoundedQueue.java
- BoundedQueueTest.java
- ThreadSafeCache.java
- CachePerformanceTest.java
- FairnessComparison.java
- README.md
- .gitignore

## Как скомпилировать и запустить (командная строка)
1. Перейдите в папку с исходниками:
   ```
   cd src
   ```
2. Скомпилируйте все файлы:
   ```
   javac *.java
   ```
3. Запустите нужный тест, например:
   ```
   java BankTransferTest
   java BoundedQueueTest
   java CachePerformanceTest
   java FairnessComparison
   ```

## GitHub: как запушить репозиторий
1. Инициализируйте локальный репозиторий и добавьте файлы:
   ```
   cd /path/to/lab8_reentrantlock_lab
   git init
   git add .
   git commit -m "Lab: ReentrantLock and Condition Variables - complete"
   ```
2. Создайте репозиторий на GitHub (через веб-интерфейс) и затем:
   ```
   git remote add origin https://github.com/<your-username>/<repo-name>.git
   git branch -M main
   git push -u origin main
   ```
3. Если у вас настроен SSH, можно использовать ssh URL вместо https.

## Короткие пояснения к реализации
- **BankAccount.transfer**: использует `tryLock(timeout)` для предотвращения deadlock. Локи освобождаются в `finally` в обратном порядке.
- **BoundedQueue**: реализована через `ReentrantLock` и два `Condition` — `notFull` и `notEmpty`.
- **ThreadSafeCache**: использует `ReadWriteLock` и реализует `computeIfAbsent` с double-checked locking.
- **FairnessComparison**: демонстрация fair vs non-fair поведения `ReentrantLock`.

## Контрольные вопросы — краткие ответы
1. ReentrantLock даёт больше гибкости (tryLock, lockInterruptibly, fairness), `synchronized` встроен в JVM.
2. Всегда освобождать lock в `finally`, иначе возможен deadlock и ресурсы будут удерживаться.
3. `tryLock()` помогает избежать взаимной блокировки — если не удалось захватить второй лок, можно отпустить первый и повторить/отказаться.
4. Два `Condition` позволяют отдельным группам потоков ждать и быть уведомленными независимо.
5. `while` защищает от ложных пробуждений и от того, что условие изменилось между wakeup и выполнением кода.
6. ReadWriteLock позволяет множеству читателей одновременно читать, повышая производительность при превалировании чтений.
7. Double-checked locking уменьшает количество времени, когда нужен write-lock, сохраняя корректность.
8. Fair режим стоит использовать, когда важно предотвратить starvation и обеспечить предсказуемость.
9. Если забыть unlock(), другие потоки навсегда заблокируются ожидая - потенциальный deadlock.
10. Выбор: `synchronized` для простоты; `ReentrantLock` — когда нужна гибкость/timeout/fairness/condition.

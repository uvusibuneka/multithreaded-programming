https://habr.com/ru/companies/infopulse/articles/418705/
https://ru.wikipedia.org/wiki/%D0%A4%D1%8C%D1%8E%D1%82%D0%B5%D0%BA%D1%81

**Futex (fast userspace mutex)**
- низкоуровневый примитив синхронизации
- был создан для блокировок без многократных обращений к ядру(минимизурует их, но в случае FUTEX_WAIT все-таки обращаемся)
  
До изобретения футекса каждая блокировка происходила с частым использованием системного вызова. Что в условиях большой работы неоправданно грузит ядро

Та же реализация условных переменных подразумевает, что в ситуации с использованием системных вызовов нам придется осуществлять некий spinloop и получать неоправданную нагрузку

Реализация pthread_cond, pthread_mutex и синхронизации в Java реализована на FUTEX

### **Почему futex экономит обращения к ядру**

- Классический mutex без futex часто делает **системный вызов при каждом захвате**, даже если мьютекс свободен.
    
- Futex пытается сначала решить всё **в userspace**, используя атомарные операции на переменной.
    
- Только если мьютекс занят, происходит переход в kernelspace (`FUTEX_WAIT`), чтобы поток мог "уснуть".
    

То есть **userspace = быстрые операции без ядра**, а **kernelspace = дорогие операции, доступ к системным ресурсам**.```

    // Возможные состояния:
    // 0 — свободен
    // 1 — занят, нет ожидающих
    // 2 — занят, есть ожидающие
    
    |Термин|Смысл|
|---|---|
|`memory_order_release`|Все предыдущие операции "видны другим потокам" перед записью|
|`memory_order_acquire`|Все последующие операции "будут выполняться после чтения"|
|`compare_exchange_strong`|Атомарно: «если текущее значение = ожидаемое, поменять на новое»|
#include <iostream>
#include <atomic>
#include <linux/futex.h>
#include <sys/syscall.h>
#include <unistd.h>
#include <errno.h>
#include <climits>

// обертка для системного вызова futex
int futex_wait(std::atomic<int>* addr, int expected) {
    return syscall(SYS_futex, reinterpret_cast<int*>(addr),
                   FUTEX_WAIT, expected, nullptr, nullptr, 0);
}

int futex_wake(std::atomic<int>* addr, int count) {
    return syscall(SYS_futex, reinterpret_cast<int*>(addr),
                   FUTEX_WAKE, count, nullptr, nullptr, 0);
}

// Простейший мьютекс на футексе
class FutexMutex {
    std::atomic<int> state{0}; // 0 = unlocked, 1 = locked

public:
    void lock() {
        int expected = 0;
        // пробуем захватить мьютекс атомарно
        if (!state.compare_exchange_strong(expected, 1, std::memory_order_acquire)) {
            // если не получилось — блокируемся
            for (;;) {
                expected = 0;
                if (state.compare_exchange_strong(expected, 1, std::memory_order_acquire))
                    return; // получилось захватить
                // ждем пока освободят
                futex_wait(&state, 1);
            }
        }
    }

    void unlock() {
        state.store(0, std::memory_order_release);
        futex_wake(&state, 1); // разбудить одного ожидающего
    }
};






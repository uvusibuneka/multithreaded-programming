
---

# POSIX API
## 1. Заголовки

```c
#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <pthread.h>
#include <errno.h>
#include <signal.h>
```

---

## 2. Потоки и синхронизация

### 2.1 Мьютекс

- **Создание и инициализация**
    

```c
pthread_mutex_t mutex = PTHREAD_MUTEX_INITIALIZER; 
```

- **Захват**
    

```c
pthread_mutex_lock(&mutex);
```

- **Освобождение**
    

```c
pthread_mutex_unlock(&mutex);
```

### 2.2 Условные переменные

- **Создание и инициализация**
    

```c
pthread_cond_t cond = PTHREAD_COND_INITIALIZER;
```

- **Ожидание**
    

```c
pthread_cond_wait(&cond, &mutex);
```

- **Сигнал одному потоку**
    

```c
pthread_cond_signal(&cond);
```

- **Сигнал всем потокам**
    

```c
pthread_cond_broadcast(&cond);
```

---

## 3. Сигналы

- **Установка обработчика сигнала**
    

```c
void handler(int sig) {
    printf("Signal %d received!\n", sig);
}
signal(SIGINT, handler);
```

- **Посылка сигнала процессу**
    

```c
kill(getpid(), SIGINT);
```

- **Посылка сигналов самим потокам не поддерживается напрямую POSIX (используется для процессов)**
    
- **raise** — посылает сигнал текущему процессу
    

```c
raise(SIGINT);
```

---

## 4. Полный пример с потоками, мьютексами, условной переменной, сигналами и broadcast

```c
#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <pthread.h>
#include <signal.h>

pthread_mutex_t mutex = PTHREAD_MUTEX_INITIALIZER;
pthread_cond_t cond = PTHREAD_COND_INITIALIZER;
int ready = 0;

void handler(int sig) {
    printf("Signal %d received!\n", sig);
}

// Поток, который ждет события
void* worker(void* arg) {
    pthread_mutex_lock(&mutex);
    while (!ready) {
        printf("Thread %ld waiting...\n", (long)arg);
        pthread_cond_wait(&cond, &mutex);
    }
    printf("Thread %ld proceeding!\n", (long)arg);
    pthread_mutex_unlock(&mutex);
    return NULL;
}

// Поток, который сигналит всем
void* broadcaster(void* arg) {
    sleep(2); // имитация работы
    pthread_mutex_lock(&mutex);
    ready = 1;
    printf("Broadcasting to all threads!\n");
    pthread_cond_broadcast(&cond); // сигнал всем
    pthread_mutex_unlock(&mutex);
    return NULL;
}

int main() {
    signal(SIGINT, handler); // обработчик сигнала
    pthread_t threads[3];
    pthread_t broad;

    for (long i = 0; i < 3; i++) {
        pthread_create(&threads[i], NULL, worker, (void*)i);
    }

    pthread_create(&broad, NULL, broadcaster, NULL);

    sleep(1);
    printf("Sending SIGINT to self\n");
    raise(SIGINT); // сигнал самому процессу

    for (int i = 0; i < 3; i++)
        pthread_join(threads[i], NULL);
    pthread_join(broad, NULL);

    pthread_mutex_destroy(&mutex);
    pthread_cond_destroy(&cond);
    return 0;
}
```

**Что здесь происходит:**

1. Потоки ждут с помощью `pthread_cond_wait`.
    
2. Поток-броадкастер меняет `ready = 1` и посылает `pthread_cond_broadcast`, разбуждая все потоки.
    
3. Пример использования `signal` и `raise` для обработки сигналов.
    
4. Все используется вместе: мьютексы, условные переменные, broadcast, signal.
    

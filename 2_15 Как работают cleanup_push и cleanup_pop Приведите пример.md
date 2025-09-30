В POSIX pthreads есть макросы **`pthread_cleanup_push`** и **`pthread_cleanup_pop`**, которые позволяют **автоматически выполнять очистку ресурсов при выходе потока**, например, если поток отменяется через `pthread_cancel` или выходит с помощью `pthread_exit`.
```cpp
#include <pthread.h>
#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>

pthread_mutex_t mutex = PTHREAD_MUTEX_INITIALIZER;

void cleanup(void *arg) {
    pthread_mutex_unlock(&mutex);
    printf("Cleanup: mutex unlocked\n");
}

void* worker(void *arg) {
    pthread_mutex_lock(&mutex);
    printf("Thread: mutex locked\n");

    // Регистрируем cleanup-функцию
    pthread_cleanup_push(cleanup, NULL);

    // Имитируем долгую работу
    for (int i = 0; i < 5; i++) {
        printf("Thread working %d\n", i);
        sleep(1);
    }

    // Снимаем регистрацию cleanup, вызываем её
    pthread_cleanup_pop(1);

    return NULL;
}

int main() {
    pthread_t thread;
    pthread_create(&thread, NULL, worker, NULL);

    sleep(2);
    pthread_cancel(thread); // отменяем поток через 2 секунды

    pthread_join(thread, NULL);
    printf("Main finished\n");
    return 0;
}

```
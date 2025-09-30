36. Что такое deadlock с использование fork, pthread_at_fork? Опишите этот случай
    
Структура mutex в glibc задается своим состоянием, tid потока владельца, вот примерная структура (для понимания нужны только два поля, на остальное забей)

/* Упрощённый/вырванный фрагмент из glibc (struct __pthread_mutex_s) */
struct __pthread_mutex_s
{
  int __lock __LOCK_ALIGNMENT;      /* futex word: основное поле состояния */
  unsigned int __count;             /* счётчик рекурсии (для recursive mutex) */
  int __owner;                      /* tid владельца (или специальные константы) */
#if !__PTHREAD_MUTEX_NUSERS_AFTER_KIND
  unsigned int __nusers;            /* число пользователей (оптимизация) */
#endif
  /* KIND (тип мьютекса) находится здесь для бинарной совместимости */
  int __kind;
  /* для robust mutex'ов: список/связки для ядра/обработки "умершего" владельца */
  struct { struct __pthread_mutex_s *next; } __list;
  /* и ещё поля/расширения (elision bits, pi state и т.д.) */
};


при захвате происходит атомарное выставление, что-то типо atomic_cmpxchg(&__lock, 0, my_tid) и если лок не занят, то такая  CAS операция возвращает 1

Предположим, что наш код выглядит вот так:

```
#include <unistd.h>
#include <stdio.h>
#include <pthread.h>
#include <sys/wait.h>

pthread_mutex_t lock = PTHREAD_MUTEX_INITIALIZER;	

void* T1(void *arg){
	pthread_mutex_lock(&lock);
	sleep(5);
	pthread_mutex_unlock(&lock);
	return NULL;
}

void* T2(void *){
	sleep(1);
	pid_t pid = fork;
	if(pid == 0){
		if(pthread_mutex_lock(&lock))
			pthread_mutex_unlock(&lock);
		else:
			perror("Error");
	}else{
		waitpid(pid, NULL, 0);

	}
	return NULL;
}

int main(){

	pthread_t t1, t2;
	pthread_create(&t1, NULL, T1, NULL);
	pthread_create(&t2, NULL, T2, NULL);
	pthread_join(&t1, NULL);
	pthread_join(&t2, NULL);
	return 0;
}

```

```

/* safe_atfork.c
   Пример использования pthread_atfork для безопасного fork() в многопоточном процессе.
   Компиляция: gcc -pthread safe_atfork.c -o safe_atfork
*/

#define _GNU_SOURCE
#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <pthread.h>
#include <sys/wait.h>

/* глобальные mutex'ы, которые мы считаем "общими ресурсами" */
static pthread_mutex_t m1 = PTHREAD_MUTEX_INITIALIZER;
static pthread_mutex_t m2 = PTHREAD_MUTEX_INITIALIZER;

/* atfork handlers: prepare должен захватить все нужные mutex'ы,
   parent/child должны их освободить (или реинициализировать при необходимости). */

/* Важное замечание: захватывать mutex'ы нужно в одном и том же порядке
   везде, чтобы не получить deadlock между prepare-хендлерами. */
static void atfork_prepare(void)
{
    /* захватываем в порядке m1 -> m2 */
    pthread_mutex_lock(&m1);
    pthread_mutex_lock(&m2);
}

static void atfork_parent(void)
{
    /* освобождаем в том же порядке, в котором захватывали */
    pthread_mutex_unlock(&m2);
    pthread_mutex_unlock(&m1);
}

static void atfork_child(void)
{
    /* в дочернем тоже освобождаем */
    /* в более сложных случаях можно pthread_mutex_destroy/init */
    pthread_mutex_unlock(&m2);
    pthread_mutex_unlock(&m1);
}

/* поток, который держит m1 на время fork иллюстрации; T1 захватывает m1 и спит */
void *thread_holding_mutex(void *arg)
{
    (void)arg;
    puts("[T1] пытаюсь захватить m1");
    pthread_mutex_lock(&m1);
    puts("[T1] m1 захвачен, сплю 6s");
    sleep(6);
    puts("[T1] отпускаю m1");
    pthread_mutex_unlock(&m1);
    return NULL;
}

/* поток, который вызывает fork() — он регистрирован в main после pthread_atfork */
void *thread_doing_fork(void *arg)
{
    (void)arg;
    sleep(1); /* даём T1 время захватить m1 */
    puts("[T2] вызываю fork()");
    pid_t pid = fork();
    if (pid < 0) {
        perror("fork");
        return NULL;
    }
    if (pid == 0) {
        /* child: безопасно использовать m1/m2 (они были захвачены prepare и отпущены в child) */
        puts("[child] в child: пытаюсь захватить m1");
        if (pthread_mutex_lock(&m1) != 0) {
            perror("[child] pthread_mutex_lock m1");
            _exit(1);
        }
        puts("[child] успешно захватил m1");
        pthread_mutex_unlock(&m1);
        _exit(0);
    } else {
        /* parent */
        waitpid(pid, NULL, 0);
        puts("[T2 parent] child завершился");
    }
    return NULL;
}

int main(void)
{
    /* регистрируем atfork-хендлеры ДО создания потоков */
    if (pthread_atfork(atfork_prepare, atfork_parent, atfork_child) != 0) {
        perror("pthread_atfork");
        return 1;
    }

    pthread_t t1, t2;
    if (pthread_create(&t1, NULL, thread_holding_mutex, NULL) != 0) {
        perror("pthread_create t1");
        return 1;
    }
    if (pthread_create(&t2, NULL, thread_doing_fork, NULL) != 0) {
        perror("pthread_create t2");
        return 1;
    }

    pthread_join(t1, NULL);
    pthread_join(t2, NULL);

    puts("main: done");
    return 0;
}

```
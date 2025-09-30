Механизмы IPC. Приведите основные механизмы IPC используемые в современ- ных ОС 5. ![[Pasted image 20250929160357.png]]


pipe

shrmem

queue

messages

socket

file


Pipe
Механизм для передачи  байтов между процессами

Бывают двух видов - Анонимные и Именнованые

Анонимные - создаются методом pipe, могут передавать данные ТОЛЬКО между родительским и дочерним процессом, не имеют имени

```c
#include <unistd.h>
#include <stdio.h>

int main(){
	int pipefd[2]; // pipefd[0] чтение pipedf[1] - запись
	if(pipe(pipefd) == -1)
		return 1;
	
	pid_t pid = fork();
	
	if(pid == 0){
		close(pipefd[1]); //закрываем запись
		char buf[100];
		read(pipedf[0], buf, sizeof(buf));
		printf("Child read: %s\n", buf);
		close(pipedf[0])
	}
	else{
		close(pipefd[0]);
		const char *msg = "Hello from parent";
		write(pipedf[1], msg, strlen(msg) + 1)
		close(pipedf[1])
	
	}
	
	
	
	return 0;
}
```

Именновые
mkfifo mypipe

#include <fcntl.h>
#include <unistd.h>
#include <stdio.h>

int main() {
    char buf[100];
    
    // Процесс-писатель
    int fd = open("mypipe", O_WRONLY);
    write(fd, "Hello from writer", 18);
    close(fd);

    // Процесс-читатель
    fd = open("mypipe", O_RDONLY);
    read(fd, buf, sizeof(buf));
    printf("Reader got: %s\n", buf);
    close(fd);

    return 0;
}
# В одном терминале читаем
cat < mypipe

# В другом пишем
echo "Hello from terminal" > mypipe
**Особенности:**

- Доступны любому процессу с правами на файл.
    
- Могут существовать в файловой системе как обычные файлы.
    
- Требуют синхронизации: процесс-читатель будет ждать, пока кто-то не откроет pipe для записи.
    

---


Отлично! Продолжаем разбирать IPC досконально, как с pipe. Теперь переходим к **shared memory, message queues, files и sockets** — с объяснением, примерами, плюсами/минусами и особенностями.

---

# 1. **Shared Memory (Разделяемая память)**

### Что это

- Процессы могут **делить один участок памяти** напрямую.
    
- Очень быстрый обмен данными, так как нет копирования через ядро.
    
- Необходима **синхронизация** (mutex/semaphore), иначе будут гонки.
    

---

### Пример на POSIX (`shm_open` + `mmap`)

```c
#include <fcntl.h>
#include <sys/mman.h>
#include <unistd.h>
#include <stdio.h>
#include <string.h>

int main() {
    const char *name = "/my_shm";
    const int SIZE = 4096;

    // Создание shared memory
    int fd = shm_open(name, O_CREAT | O_RDWR, 0666);
    ftruncate(fd, SIZE);

    // Отображение в память
    char *ptr = mmap(0, SIZE, PROT_READ | PROT_WRITE, MAP_SHARED, fd, 0);

    // Запись
    sprintf(ptr, "Hello from shared memory!");

    // Чтение
    printf("Read: %s\n", ptr);

    // Очистка
    munmap(ptr, SIZE);
    shm_unlink(name);

    return 0;
}
```

**Особенности:**

- Очень быстро.
    
- Подходит для больших данных.
    
- Надо использовать mutex/semaphore, если доступ многопроцессный.
    

---

# 2. **Message Queues (Очереди сообщений)**

### Что это

- Позволяет **отправлять структурированные сообщения** между процессами.
    
- UNIX System V (`msgget`, `msgsnd`, `msgrcv`) или POSIX (`mq_open`, `mq_send`, `mq_receive`).
    

---

### Пример POSIX

```c
#include <mqueue.h>
#include <stdio.h>
#include <string.h>

int main() {
    mqd_t mq;
    struct mq_attr attr;
    char buffer[1024];

    attr.mq_flags = 0;
    attr.mq_maxmsg = 10;
    attr.mq_msgsize = 1024;

    mq = mq_open("/myqueue", O_CREAT | O_RDWR, 0644, &attr);

    // Отправка
    mq_send(mq, "Hello queue", 11, 0);

    // Получение
    mq_receive(mq, buffer, 1024, NULL);
    printf("Received: %s\n", buffer);

    mq_close(mq);
    mq_unlink("/myqueue");
    return 0;
}
```

**Особенности:**

- Сообщения структурированы, можно приоритизировать.
    
- Менее быстрый, чем shared memory.
    
- Легче синхронизировать, нет гонок, как в shared memory.
    

---

# 3. **Files (Файлы)**

### Что это

- Процессы обмениваются данными через **файлы на диске**.
    
- Можно добавлять блокировки (`flock`, `fcntl`) для синхронизации.
    

---

### Пример

```c
#include <fcntl.h>
#include <unistd.h>
#include <stdio.h>

int main() {
    int fd = open("ipc_file.txt", O_CREAT | O_RDWR, 0666);
    write(fd, "Hello file IPC", 14);
    lseek(fd, 0, SEEK_SET);

    char buf[20];
    read(fd, buf, 14);
    buf[14] = '\0';
    printf("Read: %s\n", buf);

    close(fd);
    return 0;
}
```

**Особенности:**

- Очень простой механизм.
    
- Подходит для персистентного хранения.
    
    
    - **Неперсистентные механизмы** (например, _анонимный pipe_, _shared memory_ без `shm_open`, _сокеты_):
    
    - живут только пока процессы открыты и используют их;
        
    - как только процессы завершаются — объект исчезает.
        
- **Персистентные механизмы** (например, _файлы_ на диске, _named pipes/FIFO_, _POSIX shared memory с именем_):
    
    - существуют в файловой системе или в системных таблицах даже после завершения процесса;
        
    - могут быть повторно использованы другими процессами позже.
- Медленный по сравнению с pipe или shared memory.
    

---

# 4. **Sockets (Сокеты)**

### Что это

- Универсальный IPC, работает **локально (UNIX domain)** и **по сети (INET sockets)**.
    
- Позволяет двустороннюю передачу, потоковую или пакетную.
    

---

### Пример UNIX domain socket

**Сервер:**

```c
#include <sys/socket.h>
#include <sys/un.h>
#include <unistd.h>
#include <stdio.h>

int main() {
    int sockfd = socket(AF_UNIX, SOCK_STREAM, 0);
    struct sockaddr_un addr;
    addr.sun_family = AF_UNIX;
    strcpy(addr.sun_path, "/tmp/mysocket");
    bind(sockfd, (struct sockaddr*)&addr, sizeof(addr));
    listen(sockfd, 5);

    int client = accept(sockfd, NULL, NULL);
    char buf[100];
    read(client, buf, 100);
    printf("Server got: %s\n", buf);

    close(client);
    close(sockfd);
    unlink("/tmp/mysocket");
    return 0;
}
```

**Клиент:**

```c
#include <sys/socket.h>
#include <sys/un.h>
#include <unistd.h>
#include <stdio.h>

int main() {
    int sockfd = socket(AF_UNIX, SOCK_STREAM, 0);
    struct sockaddr_un addr;
    addr.sun_family = AF_UNIX;
    strcpy(addr.sun_path, "/tmp/mysocket");

    connect(sockfd, (struct sockaddr*)&addr, sizeof(addr));
    write(sockfd, "Hello socket", 12);
    close(sockfd);
    return 0;
}
```

**Особенности:**

- Можно использовать как локально, так и через сеть.
    
- Поддерживает потоковую (TCP) и пакетную (UDP) передачу.
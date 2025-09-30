сleanup_push и cleanup_pop - макуросы на си для выполнения функций пр выходе из блока кода, в случае ошибки или просто return
Ее очень удобно использовать при очистке ресурсов

пример
```
#include <stdio.h>
#include <stdlib.h>

void cleanup_free(void* ptr){
	printf("Освобождаем память");
	free(ptr)
}

int main(){
	
	char* buffer = malloc(100);
	
	if (!buffer) return 1;
	
	cleanup_push(cleanup_free, buffer);
	
	buffer[0] = 'H';
	buffer[1] = 'i';
	buffer[2] = '/0'
	
	print("%s\n", buffer);
	
	cleanup_pop(1); // 1 вызываем функцию очистик, 0 не вызываем
	return 0
}
```
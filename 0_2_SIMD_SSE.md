![[Pasted image 20250928210004.png]]
На изображении показан краткий разбор возможностей и пример использования технологии SSE (Streaming SIMD Extensions) для работы с пакетной обработкой данных на уровне инструкций SIMD в процессорах x86.


В таблице представлены версии SSE и их основные возможности (подписи даны на русском):

- **Версия 1**: Восемь 128-битных регистров для 4 чисел по 32 бит (с плавающей точкой). Это значит, что в каждом регистре можно хранить 4 числа (float) и обрабатывать их параллельно за одну инструкцию.
    
- **Версия 2**: Теперь 2 64-битных числа в регистре. SSE2 расширил типы данных, теперь можно обрабатывать не только 4 float, но и 2 double.
    
- **Версия 3**: Уже 13 инструкций. SSE3 добавил новые инструкции и повысил гибкость.
    
- **Версия 4.1**: 47 инструкций (ускорение видео). Расширило число инструкций, в частности для обработки видео.
    
- **Версия 4.2**: 51 инструкция (операции со строками). Добавлены операции с текстовыми строками.
    
- **Версия 5**: Трехоперандные инструкции. Позволяют указать три регистра-операнда, а не два (т.е. результат не обязательно должен перезаписывать один из исходных регистров).
    



c

`float a[4] = { 300.0, 4.0, 4.0, 12 };
 float b[4] = { 1.5, 2.5, 3.5, 4.5 }; // два массива по 4 числа
 `__asm {  //вставка ассемблерного кода 
 movups xmm0, a   // поместить из a в регистр xmm0 movups - БЕЗ ВЫРАВНИВАНИЯ
 movups xmm1, b   // поместить из b в регистр xmm1   
 mulps xmm0, xmm1 // перемножить пакеты плавающих точек
 movups a, xmm0   // выгрузить результаты из регистра xmm0 по адресам a
  };`

 

Здесь два массива `a` и `b`, по 4 числа с плавающей точкой (тип float).

## Ассемблерный код:

c

`__asm {   movups xmm0, a   // поместить из a в регистр xmm0   movups xmm1, b   // поместить из b в регистр xmm1   mulps xmm0, xmm1 // перемножить пакеты плавающих точек   movups a, xmm0   // выгрузить результаты из регистра xmm0 по адресам a };`

## Разбор строк:

- `movups xmm0, a` – загружает 4 float из массива `a` в 128-битный SIMD-регистр xmm0.
    
- `movups xmm1, b` – аналогично загружает 4 float из массива `b` в xmm1.
    
- `mulps xmm0, xmm1` – перемножает поэлементно содержимое xmm0 и xmm1 (выражение типа: a[i] * b[i] для i=0..3), результат сохраняется в xmm0.
    
- `movups a, xmm0` – выгружает результат обратно в массив `a` (все 4 float одновременно).
    

## Краткое объяснение сути

В примере показано:

- Как с помощью SSE можно выполнить параллельное умножение над четырьмя числами типа float за один проход — это увеличение производительности по сравнению с поэлементным циклом.
    
- Использованы инструкции movups (загрузка/выгрузка массива unaligned — невыравненные данные) и mulps (умножение пакетных чисел с плавающей точкой).
    

Этот пример демонстрирует концепцию SIMD — параллельную обработку данных за счет команд, обрабатывающих сразу несколько элементов в одном регистре, что критично для задач машинного обучения, графики и научных вычислений.

---

**Итог:** На слайде разобраны этапы развития SSE, показаны их ключевые особенности и даны минимальные работающие примеры многопоточной пакетной арифметики на основе SIMD-регистров. Все подписи разъясняют, что именно выполняет каждая инструкция и как это связано с ростом возможностей в разных версиях SSE.image.jpg

1. [https://ppl-ai-file-upload.s3.amazonaws.com/web/direct-files/attachments/images/15489449/b7d9daca-51d1-4062-a1d3-00bd7c3b8524/image.jpg?AWSAccessKeyId=ASIA2F3EMEYEYVVEK5ZA&Signature=xvORBw%2BpDyY0wKFbL%2FQRvORqB8Q%3D&x-amz-security-token=IQoJb3JpZ2luX2VjEDoaCXVzLWVhc3QtMSJHMEUCIQDsS9b4bXCJuSMEda3gNHy8rLyoGXyuKONrl9YPaAB2bwIgFLPKpQ5KuIyja3kJn8KYIUrJgT%2FN2Uj68XZys4eEax4q%2BgQIw%2F%2F%2F%2F%2F%2F%2F%2F%2F%2F%2FARABGgw2OTk3NTMzMDk3MDUiDJykOnPFUrwaQhvptCrOBKnF7BhAH4OOgpmAjJrNydDqRIzSXeKgAPcJ%2FFb9GOd7omefeUnG%2BdlF2NlRwRZSgiGN3YpFdJmV2NvVgJfMx9yTI6QJZ5PsKqK53X94j7vCJE8qCpOInIs63YETFuxICqgwaQ0Glu3qbFaoVeOawTsbK6stBTpBeKv9ZbaZMWxCHdvgqW4aA9JTkHGhS4wIXHgfPO02nD2b2EPIOl1FLjyKE2Fk7oYh6KU0LTtfUVOB8H3gxGddXqjAmDbDPwglRHbru5%2FBbcGScEq%2FZBgM3Ze%2F12YDOwMfK5zuWMbg12u5oLnh6mIihI05UIm1aSyg%2FvOHVBISs6oKc1zeky5OR%2F2TibUxk%2FjBiGzcrmsdGfVD73rX7S1%2FvA4Mc%2FdooXO2EZYjSCaBKuBpe8OBX8FvcdsJZr99tnznc%2BiZ6N9yZqDiqYOR23qv%2B260qoRDe5RqwEtZX0RB1Y%2Fe3svFPZjYLXBeJAfE7GyxTQ%2BVllyYFdFQlS39R5uKewBgSGRRoOsiw2f6bKD%2FQJnnOel9anTNJJKQwC92Nn36VPiSvn9UOKebkGHz2jOkycEazdm4Hk8I%2FRLP%2FV0WiJkVOROKkG%2FvZkcy8DeqKYXDUkENnOkQBubIOMOexdU3QhKlXhSl9r5lW%2BDijdvZ8jcvgUbbnUoeAInZfmdU2jYO6sOyZkBceYCPFCR8kjcCCU510qWBWFUNnpIlssywxUUogwwjGxe3NIzmNLNFt3vY1NskpNwPuVu3gZBOPdA52S8rYynfLK6Axfe5VcvGoXG4QAF6wt2TMODr5cYGOpoBrwUde09TIlVrDVEHXhiooW1R5NkwmYgRmcDdkYABkhehk8NfPhrFuVqKugst8i%2ByykvaRu6nYHs7AF5egIeJUz6TygxJN4P5orRIxyGd18RDGGpjtvlrPxZ6UV6%2BHc75zMgq3aGNXx6I%2Bix2JoZKvRPMFtHCtnAlt%2FTZlcpbA7DPyZeCCTZJOLoRgdGRuS4UGJI6cTWtzEbKPw%3D%3D&Expires=1759083186](https://ppl-ai-file-upload.s3.amazonaws.com/web/direct-files/attachments/images/15489449/b7d9daca-51d1-4062-a1d3-00bd7c3b8524/image.jpg?AWSAccessKeyId=ASIA2F3EMEYEYVVEK5ZA&Signature=xvORBw%2BpDyY0wKFbL%2FQRvORqB8Q%3D&x-amz-security-token=IQoJb3JpZ2luX2VjEDoaCXVzLWVhc3QtMSJHMEUCIQDsS9b4bXCJuSMEda3gNHy8rLyoGXyuKONrl9YPaAB2bwIgFLPKpQ5KuIyja3kJn8KYIUrJgT%2FN2Uj68XZys4eEax4q%2BgQIw%2F%2F%2F%2F%2F%2F%2F%2F%2F%2F%2FARABGgw2OTk3NTMzMDk3MDUiDJykOnPFUrwaQhvptCrOBKnF7BhAH4OOgpmAjJrNydDqRIzSXeKgAPcJ%2FFb9GOd7omefeUnG%2BdlF2NlRwRZSgiGN3YpFdJmV2NvVgJfMx9yTI6QJZ5PsKqK53X94j7vCJE8qCpOInIs63YETFuxICqgwaQ0Glu3qbFaoVeOawTsbK6stBTpBeKv9ZbaZMWxCHdvgqW4aA9JTkHGhS4wIXHgfPO02nD2b2EPIOl1FLjyKE2Fk7oYh6KU0LTtfUVOB8H3gxGddXqjAmDbDPwglRHbru5%2FBbcGScEq%2FZBgM3Ze%2F12YDOwMfK5zuWMbg12u5oLnh6mIihI05UIm1aSyg%2FvOHVBISs6oKc1zeky5OR%2F2TibUxk%2FjBiGzcrmsdGfVD73rX7S1%2FvA4Mc%2FdooXO2EZYjSCaBKuBpe8OBX8FvcdsJZr99tnznc%2BiZ6N9yZqDiqYOR23qv%2B260qoRDe5RqwEtZX0RB1Y%2Fe3svFPZjYLXBeJAfE7GyxTQ%2BVllyYFdFQlS39R5uKewBgSGRRoOsiw2f6bKD%2FQJnnOel9anTNJJKQwC92Nn36VPiSvn9UOKebkGHz2jOkycEazdm4Hk8I%2FRLP%2FV0WiJkVOROKkG%2FvZkcy8DeqKYXDUkENnOkQBubIOMOexdU3QhKlXhSl9r5lW%2BDijdvZ8jcvgUbbnUoeAInZfmdU2jYO6sOyZkBceYCPFCR8kjcCCU510qWBWFUNnpIlssywxUUogwwjGxe3NIzmNLNFt3vY1NskpNwPuVu3gZBOPdA52S8rYynfLK6Axfe5VcvGoXG4QAF6wt2TMODr5cYGOpoBrwUde09TIlVrDVEHXhiooW1R5NkwmYgRmcDdkYABkhehk8NfPhrFuVqKugst8i%2ByykvaRu6nYHs7AF5egIeJUz6TygxJN4P5orRIxyGd18RDGGpjtvlrPxZ6UV6%2BHc75zMgq3aGNXx6I%2Bix2JoZKvRPMFtHCtnAlt%2FTZlcpbA7DPyZeCCTZJOLoRgdGRuS4UGJI6cTWtzEbKPw%3D%3D&Expires=1759083186)
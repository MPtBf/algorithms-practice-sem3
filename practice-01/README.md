# practice-01 — QuickSort: экспериментальная сложность

Замеряем время сортировки и сравниваем с кривыми `N·log₂N` и `N²`.

## Итог

### QuickSort

![Сводный log-log график QuickSort](results/quicksort/benchmark_all.png)

### Arrays.sort

![Сводный log-log график Arrays.sort](results/arrays-sort/benchmark_all.png)

## Сценарии

| Сценарий | Вход | Почему |
|---|---|---|
| `sorted` | `[0..N-1]` | пивот из середины → разбиения сбалансированы |
| `random` | случайные числа (seed = 20261003) | типичный вход, воспроизводимо |
| `worst_case` | перестановка из `WorstCaseBuilder` | пивот = минимум окна → разбиение 0 : N−1 |

## Код

- `Main.quickSort` — схема Хоара, пивот `a[left + (right-left)/2]`;
- `Benchmark` — 30 замеров на N = 2¹⁰…2²³, разогрев 3+10 → CSV. Только для `Main.quickSort` сценарий `worst_case` ограничен размером 2¹⁶ из-за квадратичного роста времени;
- `WorstCaseBuilder` — вход с вырожденными разбиениями (глубина рекурсии ~N);
- `plot.py` — графики: log-log, аппроксимация `t ~ Nᵏ`, нормировка, сводный.

## Запуск

Нужны **JDK 21, Maven, Python 3.10+**.
Все команды выполняются **из корня репозитория** и без комментариев —
так их можно запускать кликом прямо из README в IDE.

Тесты (51 шт.):

```bash
mvn -pl practice-01 test
```

Замеры записываются в `practice-01/results/<BENCHMARK_TYPE>/benchmark_results.csv`, PNG сохраняются рядом. `BENCHMARK_TYPE` задаётся прямо в `Benchmark.java` и `plot.py`: `arrays-sort` для встроенной сортировки или `quicksort` для собственной. Для замеров и графиков укажи одинаковое значение в обоих файлах.

```bash
mvn -pl practice-01 compile exec:exec
```

Графики (зависимости ставятся один раз):

```bash
pip install -r practice-01/requirements.txt
python practice-01/plot.py
```

Общий график сравнения (после замеров обеих сортировок):

```bash
python practice-01/plot.py --compare
```

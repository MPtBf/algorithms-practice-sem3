# Практика по «Алгоритмам и анализу сложности» (Java)

Каждая практика — отдельная папка `practice-NN` и Maven-модуль:

| Практика | Тема | Итог |
|---|---|---|
| [practice-01](practice-01/) | QuickSort: O(n log n) vs O(n²) на замерах | ✅ теория подтверждена, графики в `practice-01/results/` |
| [practice-02](practice-02/) | Сортировки: radix / counting / bucket | ✅ 123 теста |
| [practice-03](practice-03/) | Графы: BFS, Dijkstra, Kruskal, топологическая сортировка | ✅ 25 тестов |
| [practice-04](practice-04/) | ДП: пути на сетке, размен монет, рюкзак 0/1 | ✅ 37 тестов |

## Требования

JDK 21 · Maven · Python 3.10+ (только для графиков)

## Быстрый старт

Все команды выполняются **из корня репозитория**.

Тесты всех практик:

```bash
mvn test
```

Замеры quicksort (пишет CSV в `practice-01/results/`):

```bash
mvn -pl practice-01 compile exec:exec
```

Графики (нужен Python; зависимости ставятся один раз):

```bash
pip install -r practice-01/requirements.txt
python practice-01/plot.py
```

Подробности каждой практики — в её `README.md`.

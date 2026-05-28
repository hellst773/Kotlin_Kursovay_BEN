/**
 * Класс отвечает за весь консольный ввод/вывод приложения.
 * Бизнес-логика и работа с данными в этом классе отсутствуют.
 */
object ConsoleUI {

    // ================================================================
    // Константы форматирования
    // ================================================================

    private val SEPARATOR = "-".repeat(120)

    private val TABLE_HEADER = String.format(
        "%-4s %-20s %-18s %-12s %-6s %-8s %-12s %-22s %-8s",
        "ID", "Модель", "Тип", "Гос.номер", "Год", "Грузп.т", "Статус", "Водитель", "Одометр"
    )

    // ================================================================
    // Главное меню
    // ================================================================

    fun printMenu() {
        println("""
+----------------------------------------------------------+
|       СИСТЕМА УЧЁТА ЭВАКУАЦИОННОЙ ТЕХНИКИ                |
+----------------------------------------------------------+
|  1. Показать все записи                                  |
|  2. Добавить запись                                      |
|  3. Редактировать запись по ID                           |
|  4. Удалить запись                                       |
|  5. Поиск записей                                        |
|  6. Сортировка                                           |
|  7. Статистика (агрегированные показатели)               |
|  8. Фильтр по статусу                                    |
|  9. Сохранить в JSON                                     |
| 10. Сохранить в CSV                                      |
|  0. Выход (с автосохранением)                            |
+----------------------------------------------------------+""")
        print("  Ваш выбор: ")
    }

    // ================================================================
    // Таблица записей
    // ================================================================

    fun printTable(vehicles: List<EvacuationVehicle>) {
        if (vehicles.isEmpty()) {
            println("  Список пуст.")
            return
        }
        println(SEPARATOR)
        println(TABLE_HEADER)
        println(SEPARATOR)
        for (v in vehicles) printRow(v)
        println(SEPARATOR)
        println("  Итого записей: ${vehicles.size}")
    }

    fun printRow(v: EvacuationVehicle) {
        println(
            String.format(
                "%-4d %-20s %-18s %-12s %-6d %-8.1f %-12s %-22s %-8d",
                v.id,
                v.model.take(20),
                v.type.take(18),
                v.licensePlate.take(12),
                v.year,
                v.loadCapacity,
                v.status.displayName.take(12),
                v.driver.take(22),
                v.odometer
            )
        )
    }

    // ================================================================
    // Статистика
    // ================================================================

    fun printStatistics(s: VehicleStatistics) {
        println("\n--- Статистика ---")
        println("  Всего единиц техники : ${s.total}")
        println("  Средний год выпуска  : ${"%.1f".format(s.avgYear)}")
        println("  Средняя грузоп. (т)  : ${"%.2f".format(s.avgLoadCapacity)}")
        println("  Макс. грузоп. (т)    : ${s.maxLoadCapacity}")
        println("  Мин. грузоп. (т)     : ${s.minLoadCapacity}")
        println("  Макс. одометр (км)   : ${s.maxOdometer}")
        println("  Мин. одометр (км)    : ${s.minOdometer}")
        println("  Сумм. одометр (км)   : ${s.sumOdometer}")

        println("  Распределение по статусам:")
        for ((st, cnt) in s.byStatus) println("    ${st.displayName} : $cnt")

        println("  Распределение по типам техники:")
        for ((type, cnt) in s.byType.entries.sortedByDescending { it.value })
            println("    $type : $cnt")
    }

    // ================================================================
    // Примитивы ввода
    // ================================================================

    /** Читает строку, возвращает null при пустом вводе */
    fun readLineSafe(): String? = readLine()?.trim()?.takeIf { it.isNotEmpty() }

    /** Читает Int или null */
    fun readInt(prompt: String): Int? {
        print(prompt)
        return readLineSafe()?.toIntOrNull()
    }

    /** Читает Double или null */
    fun readDouble(prompt: String): Double? {
        print(prompt)
        return readLineSafe()?.toDoubleOrNull()
    }

    /** Читает непустую строку с повтором при пустом вводе */
    fun readString(prompt: String): String {
        while (true) {
            print(prompt)
            val s = readLineSafe()
            if (s != null) return s
            println("  Поле не может быть пустым. Повторите ввод.")
        }
    }

    /** Читает Int в диапазоне min..max с повтором при ошибке */
    fun readIntRange(prompt: String, min: Int, max: Int): Int {
        while (true) {
            val v = readInt(prompt)
            if (v != null && v in min..max) return v
            println("  Введите целое число от $min до $max.")
        }
    }

    /** Читает Double > 0 с повтором при ошибке */
    fun readPositiveDouble(prompt: String): Double {
        while (true) {
            val v = readDouble(prompt)
            if (v != null && v > 0) return v
            println("  Введите положительное число.")
        }
    }

    /** Читает Int >= 0 с повтором при ошибке */
    fun readNonNegativeInt(prompt: String): Int {
        while (true) {
            val v = readInt(prompt)
            if (v != null && v >= 0) return v
            println("  Введите неотрицательное целое число.")
        }
    }

    /** Запрашивает подтверждение (да/нет) */
    fun confirm(prompt: String): Boolean {
        print(prompt)
        return readLineSafe()?.lowercase() == "да"
    }

    /** Печатает сообщение об ошибке */
    fun error(msg: String) = println("  [!] $msg")

    /** Печатает успешное сообщение */
    fun success(msg: String) = println("  ✓ $msg")

    /** Запрос статуса из меню */
    fun readStatus(current: VehicleStatus? = null): VehicleStatus? {
        val hint = if (current != null) "  Статус: 1-Свободен  2-В работе  3-На ТО  (Enter — без изменений)"
                   else                 "  Статус: 1-Свободен  2-В работе  3-На ТО"
        println(hint)
        val prompt = if (current != null) "  Статус [${current.displayName}]: " else "  Выберите статус: "
        return when (readInt(prompt)) {
            1    -> VehicleStatus.FREE
            2    -> VehicleStatus.WORKING
            3    -> VehicleStatus.MAINTENANCE
            else -> current  // null означает «пользователь ничего не ввёл»
        }
    }
}

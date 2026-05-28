class AppController(
    private val repository: VehicleRepository,
    private val ui: ConsoleUI = ConsoleUI
) {

    // ----------------------------------------------------------------
    // 1. Показать все записи
    // ----------------------------------------------------------------

    fun showAll() {
        println()
        ui.printTable(repository.getAll())
    }

    // ----------------------------------------------------------------
    // 2. Добавить запись
    // ----------------------------------------------------------------

    fun addVehicle() {
        println("\n--- Добавление новой записи ---")

        val model        = ui.readString("  Модель/марка           : ")
        val type         = ui.readString("  Тип техники            : ")
        val licensePlate = ui.readString("  Гос. номер             : ")
        val year         = ui.readIntRange("  Год выпуска (1980-2025): ", 1980, 2025)
        val loadCapacity = ui.readPositiveDouble("  Грузоподъёмность (т)   : ")
        val status       = ui.readStatus() ?: VehicleStatus.FREE
        val driver       = ui.readString("  ФИО водителя           : ")
        val odometer     = ui.readNonNegativeInt("  Одометр (км)           : ")

        val vehicle = EvacuationVehicle(
            id           = repository.nextId(),
            model        = model,
            type         = type,
            licensePlate = licensePlate,
            year         = year,
            loadCapacity = loadCapacity,
            status       = status,
            driver       = driver,
            odometer     = odometer
        )
        repository.add(vehicle)
        ui.success("Запись добавлена: ${vehicle.shortInfo()}")
    }

    // ----------------------------------------------------------------
    // 3. Редактировать запись по ID
    // ----------------------------------------------------------------

    fun editVehicle() {
        println("\n--- Редактирование записи ---")
        val id = ui.readInt("  Введите ID записи: ") ?: run {
            ui.error("Некорректный ввод.")
            return
        }
        val old = repository.findById(id) ?: run {
            ui.error("Запись с ID=$id не найдена.")
            return
        }

        println("  Текущие данные:")
        ui.printTable(listOf(old))
        println("  (Для сохранения текущего значения нажмите Enter)")

        fun ask(label: String, current: String): String {
            print("  $label [$current]: ")
            return ui.readLineSafe() ?: current
        }

        val model        = ask("Модель/марка", old.model)
        val type         = ask("Тип техники", old.type)
        val licensePlate = ask("Гос. номер", old.licensePlate)

        val yearStr      = ask("Год выпуска", old.year.toString())
        val year         = yearStr.toIntOrNull()?.takeIf { it in 1980..2025 } ?: old.year

        val lcStr        = ask("Грузоподъёмность т", old.loadCapacity.toString())
        val loadCapacity = lcStr.toDoubleOrNull()?.takeIf { it > 0 } ?: old.loadCapacity

        val status       = ui.readStatus(old.status) ?: old.status

        val driver       = ask("ФИО водителя", old.driver)
        val odomStr      = ask("Одометр км", old.odometer.toString())
        val odometer     = odomStr.toIntOrNull()?.takeIf { it >= 0 } ?: old.odometer

        repository.update(
            old.copy(
                model        = model,
                type         = type,
                licensePlate = licensePlate,
                year         = year,
                loadCapacity = loadCapacity,
                status       = status,
                driver       = driver,
                odometer     = odometer
            )
        )
        ui.success("Запись с ID=$id обновлена.")
    }

    // ----------------------------------------------------------------
    // 4. Удалить запись
    // ----------------------------------------------------------------

    fun deleteVehicle() {
        println("\n--- Удаление записи ---")
        val id = ui.readInt("  Введите ID записи: ") ?: run {
            ui.error("Некорректный ввод.")
            return
        }
        val vehicle = repository.findById(id) ?: run {
            ui.error("Запись с ID=$id не найдена.")
            return
        }

        println("  Будет удалена запись:")
        ui.printTable(listOf(vehicle))

        if (ui.confirm("  Подтвердите удаление (да/нет): ")) {
            repository.delete(id)
            ui.success("Запись с ID=$id удалена.")
        } else {
            println("  Удаление отменено.")
        }
    }

    // ----------------------------------------------------------------
    // 5. Поиск
    // ----------------------------------------------------------------

    fun searchVehicles() {
        println("\n--- Поиск записей ---")
        println("  Поиск по: 1-Модели  2-Типу  3-Водителю  4-Гос.номеру  5-Статусу")
        val field = ui.readInt("  Выберите поле: ") ?: 0
        print("  Введите строку поиска: ")
        val query = ui.readLineSafe() ?: run {
            ui.error("Пустой запрос.")
            return
        }
        val found = repository.search(query, field)
        println("  Найдено записей: ${found.size}")
        ui.printTable(found)
    }

    // ----------------------------------------------------------------
    // 6. Сортировка
    // ----------------------------------------------------------------

    fun sortVehicles() {
        println("\n--- Сортировка ---")
        println("  1-По модели (A-Z)    2-По типу (A-Z)      3-По году (возр)")
        println("  4-По грузоп. (возр)  5-По одометру (возр) 6-По статусу")
        val field = ui.readInt("  Выберите вариант: ") ?: run {
            ui.error("Некорректный ввод.")
            return
        }
        if (field !in 1..6) {
            ui.error("Неверный выбор. Введите число от 1 до 6.")
            return
        }
        repository.sortBy(field)
        ui.success("Данные отсортированы.")
        ui.printTable(repository.getAll())
    }

    // ----------------------------------------------------------------
    // 7. Статистика
    // ----------------------------------------------------------------

    fun showStatistics() {
        if (repository.count() == 0) {
            ui.error("Данных нет.")
            return
        }
        ui.printStatistics(repository.getStatistics())
    }

    // ----------------------------------------------------------------
    // 8. Фильтр по статусу
    // ----------------------------------------------------------------

    fun filterByStatus() {
        println("\n--- Фильтр по статусу ---")
        val status = ui.readStatus() ?: run {
            ui.error("Неверный выбор.")
            return
        }
        val filtered = repository.filterByStatus(status)
        println("  Техника со статусом «${status.displayName}» (${filtered.size} ед.):")
        ui.printTable(filtered)
    }
}

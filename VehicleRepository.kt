/**
 * Репозиторий эвакуационной техники.
 *
 * Отвечает за хранение коллекции объектов в памяти и реализацию
 * операций CRUD, поиска, сортировки и агрегации.
 * Работа с файлами делегируется классам StorageManager.
 */
class VehicleRepository {

    // Основная коллекция
    private val vehicles: MutableList<EvacuationVehicle> = mutableListOf()

    // ----------------------------------------------------------------
    // Базовые операции коллекции
    // ----------------------------------------------------------------

    /** Возвращает неизменяемый список всех записей */
    fun getAll(): List<EvacuationVehicle> = vehicles.toList()

    /** Возвращает количество записей */
    fun count(): Int = vehicles.size

    /** Находит запись по ID или возвращает null */
    fun findById(id: Int): EvacuationVehicle? = vehicles.find { it.id == id }

    /** Генерирует следующий свободный ID */
    fun nextId(): Int = if (vehicles.isEmpty()) 1 else vehicles.maxBy { it.id }!!.id + 1

    /** Добавляет новую запись в коллекцию */
    fun add(vehicle: EvacuationVehicle) {
        vehicles.add(vehicle)
    }

    /**
     * Обновляет существующую запись по ID.
     * @return true — если запись найдена и обновлена, false — если не найдена
     */
    fun update(updated: EvacuationVehicle): Boolean {
        val idx = vehicles.indexOfFirst { it.id == updated.id }
        if (idx == -1) return false
        vehicles[idx] = updated
        return true
    }

    /**
     * Удаляет запись по ID.
     * @return true — если запись найдена и удалена
     */
    fun delete(id: Int): Boolean {
        val vehicle = findById(id) ?: return false
        vehicles.remove(vehicle)
        return true
    }

    /** Заменяет всё содержимое коллекции (используется при загрузке из файла) */
    fun replaceAll(list: List<EvacuationVehicle>) {
        vehicles.clear()
        vehicles.addAll(list)
    }

    // ----------------------------------------------------------------
    // Поиск и фильтрация
    // ----------------------------------------------------------------

    /**
     * Поиск по текстовому полю.
     * @param field 1-Модель 2-Тип 3-Водитель 4-Гос.номер 5-Статус
     */
    fun search(query: String, field: Int): List<EvacuationVehicle> {
        val q = query.lowercase()
        return vehicles.filter { v ->
            when (field) {
                1    -> v.model.lowercase().contains(q)
                2    -> v.type.lowercase().contains(q)
                3    -> v.driver.lowercase().contains(q)
                4    -> v.licensePlate.lowercase().contains(q)
                5    -> v.status.displayName.lowercase().contains(q)
                else -> v.model.lowercase().contains(q) ||
                        v.type.lowercase().contains(q) ||
                        v.driver.lowercase().contains(q)
            }
        }
    }

    /** Фильтрация по статусу */
    fun filterByStatus(status: VehicleStatus): List<EvacuationVehicle> =
        vehicles.filter { it.status == status }

    // ----------------------------------------------------------------
    // Сортировка
    // ----------------------------------------------------------------

    /**
     * Сортирует коллекцию по выбранному полю.
     * @param field 1-Модель 2-Тип 3-Год 4-Грузоп. 5-Одометр 6-Статус
     */
    fun sortBy(field: Int) {
        val sorted = when (field) {
            1    -> vehicles.sortedBy { it.model }
            2    -> vehicles.sortedBy { it.type }
            3    -> vehicles.sortedBy { it.year }
            4    -> vehicles.sortedBy { it.loadCapacity }
            5    -> vehicles.sortedBy { it.odometer }
            6    -> vehicles.sortedBy { it.status.displayName }
            else -> return
        }
        vehicles.clear()
        vehicles.addAll(sorted)
    }

    // ----------------------------------------------------------------
    // Агрегация
    // ----------------------------------------------------------------

    /** Вычисляет статистику по коллекции */
    fun getStatistics(): VehicleStatistics {
        require(vehicles.isNotEmpty()) { "Коллекция пуста — статистика недоступна" }
        return VehicleStatistics(
            total           = vehicles.size,
            avgYear         = vehicles.map { it.year }.average(),
            avgLoadCapacity = vehicles.map { it.loadCapacity }.average(),
            maxLoadCapacity = vehicles.maxBy { it.loadCapacity }!!.loadCapacity,
            minLoadCapacity = vehicles.minBy { it.loadCapacity }!!.loadCapacity,
            maxOdometer     = vehicles.maxBy { it.odometer }!!.odometer,
            minOdometer     = vehicles.minBy { it.odometer }!!.odometer,
            sumOdometer     = vehicles.sumBy { it.odometer },
            byStatus        = vehicles.groupBy { it.status }.mapValues { it.value.size },
            byType          = vehicles.groupBy { it.type }.mapValues { it.value.size }
        )
    }
}

/**
 * Value-object с результатами агрегированной статистики.
 */
data class VehicleStatistics(
    val total: Int,
    val avgYear: Double,
    val avgLoadCapacity: Double,
    val maxLoadCapacity: Double,
    val minLoadCapacity: Double,
    val maxOdometer: Int,
    val minOdometer: Int,
    val sumOdometer: Int,
    val byStatus: Map<VehicleStatus, Int>,
    val byType: Map<String, Int>
)

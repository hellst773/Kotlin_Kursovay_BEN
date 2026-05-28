/**
 * Перечисление статусов единицы эвакуационной техники.
 */
enum class VehicleStatus(val displayName: String) {
    FREE("Свободен"),
    WORKING("В работе"),
    MAINTENANCE("На ТО");

    companion object {
        fun fromInt(n: Int): VehicleStatus = when (n) {
            1    -> FREE
            2    -> WORKING
            3    -> MAINTENANCE
            else -> FREE
        }

        fun fromString(s: String): VehicleStatus =
            values().firstOrNull { it.displayName.equals(s, ignoreCase = true) } ?: FREE
    }

    override fun toString(): String = displayName
}

/**
 * Data class, представляющий единицу эвакуационной техники.
 *
 * @property id           Уникальный идентификатор записи
 * @property model        Модель / марка техники
 * @property type         Тип техники (Эвакуатор, Платформа, Кран и т.д.)
 * @property licensePlate Государственный регистрационный номер
 * @property year         Год выпуска
 * @property loadCapacity Грузоподъёмность (тонн)
 * @property status       Текущий статус
 * @property driver       ФИО водителя
 * @property odometer     Показания одометра (км)
 */
data class EvacuationVehicle(
    val id: Int,
    val model: String,
    val type: String,
    val licensePlate: String,
    val year: Int,
    val loadCapacity: Double,
    val status: VehicleStatus,
    val driver: String,
    val odometer: Int
) {
    /** Краткое представление для вывода в журнал/лог */
    fun shortInfo(): String = "[$id] $model ($licensePlate) — $status"
}

import java.io.File

/**
 * Интерфейс стратегии хранения данных.
 * Позволяет легко добавлять новые форматы (XML, SQLite и т.д.)
 */
interface StorageStrategy {
    val filePath: String
    fun save(vehicles: List<EvacuationVehicle>)
    fun load(): MutableList<EvacuationVehicle>
    fun fileExists(): Boolean = File(filePath).exists()
}

// ====================================================================
// JSON
// ====================================================================

/**
 * Стратегия хранения в формате JSON.
 * Реализована без сторонних библиотек — только стандартная библиотека Kotlin/JVM.
 */
class JsonStorage(override val filePath: String = "evacuation_vehicles.json") : StorageStrategy {

    // ----------------------------------------------------------------
    // Сохранение
    // ----------------------------------------------------------------

    override fun save(vehicles: List<EvacuationVehicle>) {
        val content = "[\n" + vehicles.joinToString(",\n") { it.toJson() } + "\n]"
        File(filePath).writeText(content, Charsets.UTF_8)
        println("  Данные сохранены в файл: $filePath (${vehicles.size} записей)")
    }

    private fun EvacuationVehicle.toJson(): String = """{
    "id": $id,
    "model": ${model.escape()},
    "type": ${type.escape()},
    "licensePlate": ${licensePlate.escape()},
    "year": $year,
    "loadCapacity": $loadCapacity,
    "status": ${status.displayName.escape()},
    "driver": ${driver.escape()},
    "odometer": $odometer
  }"""

    private fun String.escape(): String {
        val sb = StringBuilder("\"")
        for (ch in this) when (ch) {
            '"'  -> sb.append("\\\"")
            '\\' -> sb.append("\\\\")
            '\n' -> sb.append("\\n")
            '\r' -> sb.append("\\r")
            '\t' -> sb.append("\\t")
            else -> sb.append(ch)
        }
        sb.append('"')
        return sb.toString()
    }

    // ----------------------------------------------------------------
    // Загрузка
    // ----------------------------------------------------------------

    override fun load(): MutableList<EvacuationVehicle> {
        val file = File(filePath)
        if (!file.exists()) return mutableListOf()

        val text   = file.readText(Charsets.UTF_8)
        val result = mutableListOf<EvacuationVehicle>()
        val re     = Regex("""\{[^}]+\}""", RegexOption.DOT_MATCHES_ALL)

        for (match in re.findAll(text)) {
            try {
                val obj = match.value
                result.add(
                    EvacuationVehicle(
                        id           = field(obj, "id")?.toInt() ?: continue,
                        model        = field(obj, "model") ?: "",
                        type         = field(obj, "type") ?: "",
                        licensePlate = field(obj, "licensePlate") ?: "",
                        year         = field(obj, "year")?.toInt() ?: 0,
                        loadCapacity = field(obj, "loadCapacity")?.toDouble() ?: 0.0,
                        status       = VehicleStatus.fromString(field(obj, "status") ?: ""),
                        driver       = field(obj, "driver") ?: "",
                        odometer     = field(obj, "odometer")?.toInt() ?: 0
                    )
                )
            } catch (e: Exception) {
                println("  [Предупреждение] Ошибка разбора JSON-объекта: ${e.message}")
            }
        }
        return result
    }

    /** Извлекает строковое значение поля из фрагмента JSON */
    private fun field(json: String, key: String): String? {
        val re    = Regex(""""$key"\s*:\s*("(?:[^"\\]|\\.)*"|[^,}\s]+)""")
        val match = re.find(json) ?: return null
        val raw   = match.groupValues[1].trim()
        return if (raw.startsWith('"')) {
            raw.removeSurrounding("\"")
                .replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t")
        } else raw
    }
}

// ====================================================================
// CSV
// ====================================================================

/**
 * Стратегия хранения в формате CSV (RFC 4180).
 */
class CsvStorage(override val filePath: String = "evacuation_vehicles.csv") : StorageStrategy {

    private val header = "id,model,type,licensePlate,year,loadCapacity,status,driver,odometer"

    // ----------------------------------------------------------------
    // Сохранение
    // ----------------------------------------------------------------

    override fun save(vehicles: List<EvacuationVehicle>) {
        val sb = StringBuilder(header).append("\n")
        for (v in vehicles) {
            sb.append("${v.id},${v.model.csv()},${v.type.csv()},${v.licensePlate.csv()},")
              .append("${v.year},${v.loadCapacity},${v.status.displayName.csv()},")
              .append("${v.driver.csv()},${v.odometer}\n")
        }
        File(filePath).writeText(sb.toString(), Charsets.UTF_8)
        println("  Данные сохранены в файл: $filePath (${vehicles.size} записей)")
    }

    /** Оборачивает поле в кавычки, если оно содержит запятую */
    private fun String.csv() = if (contains(',')) "\"$this\"" else this

    // ----------------------------------------------------------------
    // Загрузка
    // ----------------------------------------------------------------

    override fun load(): MutableList<EvacuationVehicle> {
        val file = File(filePath)
        if (!file.exists()) return mutableListOf()

        val result = mutableListOf<EvacuationVehicle>()
        for (line in file.readLines(Charsets.UTF_8).drop(1)) {
            if (line.isBlank()) continue
            val cols = parseLine(line)
            if (cols.size < 9) continue
            try {
                result.add(
                    EvacuationVehicle(
                        id           = cols[0].toInt(),
                        model        = cols[1],
                        type         = cols[2],
                        licensePlate = cols[3],
                        year         = cols[4].toInt(),
                        loadCapacity = cols[5].toDouble(),
                        status       = VehicleStatus.fromString(cols[6]),
                        driver       = cols[7],
                        odometer     = cols[8].toInt()
                    )
                )
            } catch (e: Exception) {
                println("  [Предупреждение] Ошибка разбора строки CSV: ${e.message}")
            }
        }
        return result
    }

    /** Разбирает строку CSV с учётом полей в кавычках */
    private fun parseLine(line: String): List<String> {
        val cols = mutableListOf<String>()
        val sb   = StringBuilder()
        var inQ  = false
        for (ch in line) when {
            ch == '"'         -> inQ = !inQ
            ch == ',' && !inQ -> { cols.add(sb.toString()); sb.clear() }
            else              -> sb.append(ch)
        }
        cols.add(sb.toString())
        return cols
    }
}

// ====================================================================
// Менеджер хранилища — выбирает нужную стратегию автоматически
// ====================================================================

/**
 * Координирует загрузку и сохранение, скрывая детали формата от остального кода.
 */
object StorageManager {

    private val json = JsonStorage()
    private val csv  = CsvStorage()

    /**
     * Загружает данные: сначала пробует JSON, затем CSV.
     * @return пара (список, описание источника)
     */
    fun loadAuto(): Pair<MutableList<EvacuationVehicle>, String> = when {
        json.fileExists() -> Pair(json.load(), "JSON (${json.filePath})")
        csv.fileExists()  -> Pair(csv.load(),  "CSV  (${csv.filePath})")
        else              -> Pair(mutableListOf(), "нет файла")
    }

    fun saveJson(vehicles: List<EvacuationVehicle>) = json.save(vehicles)
    fun saveCsv(vehicles: List<EvacuationVehicle>)  = csv.save(vehicles)
}

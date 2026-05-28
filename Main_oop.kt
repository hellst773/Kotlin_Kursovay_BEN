import java.io.PrintStream

fun main() {
    System.setOut(PrintStream(System.out, true, "UTF-8"))
    System.setErr(PrintStream(System.err, true, "UTF-8"))

    println("=".repeat(60))
    println("   Система учёта эвакуационной техники")
    println("=".repeat(60))

    // -- Загрузка данных ------------------------------------------
    val (loaded, source) = StorageManager.loadAuto()
    val repository = VehicleRepository()

    if (loaded.isNotEmpty()) {
        repository.replaceAll(loaded)
        println("  Загружено ${loaded.size} записей из $source.")
    } else {
        val demo = SampleData.create()
        repository.replaceAll(demo)
        println("  Файлы данных не найдены. Загружены демонстрационные данные (${demo.size} записей).")
    }

    // -- Создание контроллера -------------------------------------
    val controller = AppController(repository)

    // -- Главный цикл --------------------------------------------
    var running = true
    while (running) {
        println()
        ConsoleUI.printMenu()

        when (ConsoleUI.readLineSafe()?.toIntOrNull()) {
            1  -> controller.showAll()
            2  -> controller.addVehicle()
            3  -> controller.editVehicle()
            4  -> controller.deleteVehicle()
            5  -> controller.searchVehicles()
            6  -> controller.sortVehicles()
            7  -> controller.showStatistics()
            8  -> controller.filterByStatus()
            9  -> StorageManager.saveJson(repository.getAll())
            10 -> StorageManager.saveCsv(repository.getAll())
            0  -> {
                StorageManager.saveJson(repository.getAll())
                println("  До свидания!")
                running = false
            }
            else -> ConsoleUI.error("Неверный пункт меню. Введите число от 0 до 10.")
        }
    }
}
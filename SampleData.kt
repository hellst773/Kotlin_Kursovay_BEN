/**
 * Фабрика демонстрационных данных.
 *
 * Используется при первом запуске, когда файлы хранилища ещё не существуют.
 */
object SampleData {

    fun create(): MutableList<EvacuationVehicle> = mutableListOf(
        EvacuationVehicle(1,  "МАЗ-5337",       "Эвакуатор",          "А123БВ77",   2018, 5.0,  VehicleStatus.FREE,        "Иванов Иван Иванович",        45200),
        EvacuationVehicle(2,  "КАМАЗ-65115",     "Платформа",          "В456ГД77",   2015, 15.0, VehicleStatus.WORKING,     "Петров Пётр Петрович",       130500),
        EvacuationVehicle(3,  "ГАЗ-3309",        "Эвакуатор",          "Е789ЖЗ78",   2020, 3.5,  VehicleStatus.FREE,        "Сидоров Сергей Аркадьевич",   12800),
        EvacuationVehicle(4,  "Volvo FH16",      "Тяжёлый эвакуатор",  "И012КЛ99",   2019, 25.0, VehicleStatus.MAINTENANCE, "Кузнецов Алексей Михайлович", 98000),
        EvacuationVehicle(5,  "МАЗ-631705",      "Кран-манипулятор",   "М345НО50",   2016, 10.0, VehicleStatus.FREE,        "Орлов Дмитрий Владимирович",  77300),
        EvacuationVehicle(6,  "КАМАЗ-43118",     "Платформа",          "П678РС116",  2021, 12.0, VehicleStatus.WORKING,     "Соколов Андрей Николаевич",    8900),
        EvacuationVehicle(7,  "Scania R500",     "Тяжёлый эвакуатор",  "Т901УФ77",   2022, 30.0, VehicleStatus.FREE,        "Морозов Павел Игоревич",      23100),
        EvacuationVehicle(8,  "ГАЗель NEXT",     "Лёгкий эвакуатор",   "Х234ЦЧ777",  2023, 1.5,  VehicleStatus.MAINTENANCE, "Волков Олег Степанович",      11200),
        EvacuationVehicle(9,  "МАН TGS 26.480", "Тяжёлый эвакуатор",  "Ш567ЩЪ177",  2017, 20.0, VehicleStatus.WORKING,     "Лебедев Роман Геннадьевич",   56700),
        EvacuationVehicle(10, "КАМАЗ-44108",     "Эвакуатор",          "Ю890ЯА199",  2014, 8.0,  VehicleStatus.FREE,        "Козлов Виктор Сергеевич",    185400)
    )
}

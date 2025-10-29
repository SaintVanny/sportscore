package com.example.livescore.data.remote.dto.apibaseball

/**
 * DTO для представления статистики одного иннинга в Baseball матче
 *
 * Используется для преобразования Map<String, Int?> из API в структурированные данные
 * для удобного отображения в UI таблице иннингов
 *
 * Пример использования:
 * ```
 * // API возвращает: {"1": 0, "2": 1, "3": 2, ...}
 * val innings = mapToInningStats(scoresDto.home.innings)
 * // Результат: [BaseballInningStatDto(1, 0), BaseballInningStatDto(2, 1), BaseballInningStatDto(3, 2)]
 * ```
 */
data class BaseballInningStatDto(
    /**
     * Номер иннинга (1, 2, 3, ..., 9, 10+)
     *
     * В бейсболе стандартная игра состоит из 9 иннингов,
     * но при равном счёте могут быть дополнительные (extra innings)
     */
    val inning: Int,

    /**
     * Количество ранов (runs), набранных командой в этом иннинге
     *
     * Может быть:
     * - null — иннинг ещё не сыгран (для upcoming или live матчей)
     * - 0 — команда не набрала ранов в этом иннинге
     * - 1+ — количество набранных ранов
     *
     * Пример:
     * - Yankees набрали 2 рана в 3-м иннинге → BaseballInningStatDto(3, 2)
     * - Red Sox не набрали ранов в 1-м иннинге → BaseballInningStatDto(1, 0)
     * - 7-й иннинг ещё не начался → BaseballInningStatDto(7, null)
     */
    val score: Int?
)

/**
 * Вспомогательная функция для преобразования Map из API в список BaseballInningStatDto
 *
 * Преобразует формат API {"1": 0, "2": 1, "3": 2} в структурированный список
 *
 * @param innings Map с данными по иннингам из API (ключ = номер иннинга, значение = раны)
 * @return Отсортированный список статистики по иннингам
 *
 * Пример:
 * ```
 * val apiData = mapOf("1" to 0, "3" to 2, "2" to 1, "10" to 1)
 * val stats = mapToInningStats(apiData)
 * // Результат: [Inning(1,0), Inning(2,1), Inning(3,2), Inning(10,1)]
 * ```
 */
fun mapToInningStats(innings: Map<String, Int?>?): List<BaseballInningStatDto> {
    if (innings == null) return emptyList()

    return innings.map { (inningStr, score) ->
        val inningNumber = inningStr.toIntOrNull() ?: 0
        BaseballInningStatDto(inning = inningNumber, score = score)
    }.sortedBy { it.inning } // Сортируем по возрастанию номера иннинга
}

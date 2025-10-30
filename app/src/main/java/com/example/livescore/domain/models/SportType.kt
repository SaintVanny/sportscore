package com.example.livescore.domain.models

/**
 * Перечисление типов спорта, поддерживаемых приложением
 *
 * Используется для типобезопасного переключения между видами спорта в UI
 * и маршрутизации запросов данных в ViewModel
 */
enum class SportType(val displayName: String) {
    /** Футбол - основной вид спорта с реальными API данными */
    SOCCER("Soccer"),

    /** Baseball - реальные данные через API-Baseball v1.0.9 */
    BASEBALL("Baseball"),

    /** Баскетбол - реальные данные через API-Basketball v1 */
    BASKETBALL("Basketball"),

    /** Хоккей - реальные данные через API-Hockey v1 */
    HOCKEY("Hockey"),

    /** Волейбол - реальные данные через API-Volleyball v1.0.1 */
    VOLLEYBALL("Volleyball")
}

/**
 * Extension property для определения поддержки составов команд (lineups)
 *
 * Возвращает true только для видов спорта, API которых предоставляют
 * информацию о составах команд:
 * - SOCCER: реальные данные через API-Football v3 (/fixtures/lineups)
 * - VOLLEYBALL: mock данные (createMockLineups)
 *
 * Для остальных видов спорта (HOCKEY, BASKETBALL, BASEBALL) API не предоставляют
 * эту информацию, поэтому lineups = null в мапперах
 */
val SportType.supportsLineups: Boolean
    get() = this == SportType.SOCCER || this == SportType.VOLLEYBALL

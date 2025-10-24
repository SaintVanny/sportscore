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

    /** Теннис - моковые данные */
    TENNIS("Tennis"),

    /** Баскетбол - реальные данные через API-Basketball v1 */
    BASKETBALL("Basketball"),

    /** Хоккей - реальные данные через API-Hockey v1 */
    HOCKEY("Hockey"),

    /** Гольф - моковые данные */
    GOLF("Golf")
}

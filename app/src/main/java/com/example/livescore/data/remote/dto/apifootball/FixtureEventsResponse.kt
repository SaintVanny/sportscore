package com.example.livescore.data.remote.dto.apifootball

/**
 * Ответ API-Football v3 для endpoint /fixtures/events
 *
 * Содержит все события матча (голы, карточки, замены) для обеих команд
 *
 * Пример использования:
 * ```
 * val response = apiFootballApi.getFixtureEvents(fixtureId = 12345)
 * val goals = response.response.filter { it.type == "Goal" }
 * val substitutions = response.response.filter { it.type == "subst" }
 * ```
 *
 * События возвращаются в хронологическом порядке (от первой минуты к последней)
 */
data class FixtureEventsResponse(
    /**
     * Массив всех событий матча
     *
     * Содержит:
     * - Голы (type = "Goal", detail = "Normal Goal", "Own Goal", "Penalty", etc.)
     * - Карточки (type = "Card", detail = "Yellow Card", "Red Card", etc.)
     * - Замены (type = "subst", содержит player (вышел) и assist (вошел))
     * - Пропущенные пенальти (type = "Goal", detail = "Missed Penalty")
     * - VAR решения (type = "Var", detail = "Goal cancelled", "Penalty confirmed", etc.)
     *
     * Если матч ещё не начался или нет событий, массив пустой
     */
    val response: List<EventDto>
)

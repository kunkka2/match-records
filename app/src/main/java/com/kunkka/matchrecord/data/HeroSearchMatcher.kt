package com.kunkka.matchrecord.data

/**
 * Filters heroes using two case-insensitive rules after trimming leading whitespace:
 * 1. Word-initials prefix match (e.g., "am" -> "Anti Mage").
 * 2. Full hero-name prefix match from the start (e.g., "an" / "ant" -> "Anti Mage").
 */
object HeroSearchMatcher {

    fun trimLeft(query: String): String = query.trimStart()

    fun filter(heroes: List<Hero>, query: String): List<Hero> {
        val normalizedQuery = trimLeft(query)
        if (normalizedQuery.isEmpty()) return heroes
        return heroes.filter { matches(it.name, normalizedQuery) }
    }

    fun matches(heroName: String, query: String): Boolean {
        val normalizedQuery = trimLeft(query)
        if (normalizedQuery.isEmpty()) return true
        if (heroName.startsWith(normalizedQuery, ignoreCase = true)) return true
        val initials = extractInitials(heroName)
        return initials.startsWith(normalizedQuery, ignoreCase = true)
    }

    fun extractInitials(heroName: String): String =
        heroName
            .trim()
            .split(Regex("[\\s-]+"))
            .filter { it.isNotEmpty() }
            .joinToString("") { it[0].toString() }
}

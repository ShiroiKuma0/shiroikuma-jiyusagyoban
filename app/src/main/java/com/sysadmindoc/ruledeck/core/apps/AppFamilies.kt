package com.sysadmindoc.ruledeck.core.apps

/**
 * Apps that look like one app, and so count as one for “previous app” / “next app”.
 *
 * 白い熊 連絡先, 白い熊 電話 and 白い熊 臨電話 carry the same bottom toolbar; a tap on a tab there
 * opens another of the three, and it looks like staying in the same app. Counted one by one, the
 * app before 連絡先 was 臨電話, and the gesture stayed inside the three instead of going back to
 * the app 白い熊 came from (白い熊, 2027-01-01).
 *
 * A family holds one place in the list — that of its member most recently in front, which is also
 * the member the gesture opens when it comes back to the family.
 */
object AppFamilies {
    /**
     * The setting as written in a task: families separated by `;` or a line break, the packages of
     * one family by `,` or blanks. A family of fewer than two packages is none. A name that was
     * never set arrives as itself (`%App_Families`) and gives no family.
     */
    fun parse(text: String?): List<Set<String>> = text.orEmpty()
        .split(';', '\n')
        .map { family ->
            family.split(',', ' ', '\t', '\r').map { it.trim() }
                .filter { it.isNotEmpty() && !it.startsWith("%") }.toSet()
        }
        .filter { it.size >= 2 }

    /** [mru], most recent first, with every family reduced to its first member. */
    fun fold(mru: List<String>, families: List<Set<String>>): List<String> {
        if (families.isEmpty()) return mru
        val met = HashSet<Int>()
        return mru.filter { pkg ->
            val family = families.indexOfFirst { pkg in it }
            family < 0 || met.add(family)
        }
    }
}

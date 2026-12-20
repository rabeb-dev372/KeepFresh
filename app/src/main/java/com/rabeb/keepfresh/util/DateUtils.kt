package com.rabeb.keepfresh.util

import java.util.concurrent.TimeUnit
object DateUtils{
    // Durée d'une journée complète en millisecondes (24h * 60min * 60s * 1000ms).
    private const val DAY_MILLIS = 86_400_000L // 24 * 60 * 60 * 1000
    /**
     * Ramène un timestamp (en ms) au début de la journée (00:00:00.000).
     * Évite qu'un produit à J+1 le matin soit compté comme "aujourd'hui" en fin d'après-midi.
     */
    fun startOfDayMillis(millis: Long, timeZoneOffsetMillis: Long = 0L): Long {
        val shifted = millis + timeZoneOffsetMillis // Décale vers le fuseau cible
        val dayStart = (shifted / DAY_MILLIS) * DAY_MILLIS // Tronque à minuit
        return dayStart - timeZoneOffsetMillis // Revient au repère timestamp initial
    }

    /**
     * Calcule l'écart en jours calendaires entre aujourd'hui et la date d'expiration.
     * - < 0 : produit périmé
     * - 0   : expire aujourd'hui
     * - > 0 : nombre de jours restants
     */
    fun daysUntilExpiry(
        expiryDateMillis: Long,
        nowMillis: Long = System.currentTimeMillis(),
        timeZoneOffsetMillis: Long = 0L
    ): Long {
        val todayStart = startOfDayMillis(nowMillis, timeZoneOffsetMillis)
        val expiryStart = startOfDayMillis(expiryDateMillis, timeZoneOffsetMillis)
        return TimeUnit.MILLISECONDS.toDays(expiryStart - todayStart)
    }

    /**
     * Indique si le produit entre dans la fenêtre d'alerte (ex. J-3), sans être encore périmé.
     */
    fun isExpiringSoon(
        expiryDateMillis: Long,
        alertDaysBefore: Int = 3,
        nowMillis: Long = System.currentTimeMillis(),
        timeZoneOffsetMillis: Long = 0L
    ): Boolean {
        val days = daysUntilExpiry(expiryDateMillis, nowMillis, timeZoneOffsetMillis)
        return days in 0..alertDaysBefore.toLong()
    }

    /**
     * Indique si la date d'expiration est strictement dépassée.
     */
    fun isExpired(
        expiryDateMillis: Long,
        nowMillis: Long = System.currentTimeMillis(),
        timeZoneOffsetMillis: Long = 0L
    ): Boolean {
        return daysUntilExpiry(expiryDateMillis, nowMillis, timeZoneOffsetMillis) < 0L
    }

    /**
     * Génère le libellé court affiché sur les cartes de l'écran "Mon frigo".
     */
    fun expiryBadgeLabel(
        expiryDateMillis: Long,
        nowMillis: Long = System.currentTimeMillis(),
        timeZoneOffsetMillis: Long = 0L
    ): String {
        val days = daysUntilExpiry(expiryDateMillis, nowMillis, timeZoneOffsetMillis)
        return when {
            days < 0L -> "Périmé"
            days == 0L -> "Aujourd'hui"
            days == 1L -> "Demain"
            else -> "Dans $days j"
        }
    }
}
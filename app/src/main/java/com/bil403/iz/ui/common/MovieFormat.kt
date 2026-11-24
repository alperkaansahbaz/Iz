package com.bil403.iz.ui.common

import com.bil403.iz.domain.model.Movie
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Turkish: Locale = Locale.forLanguageTag("tr-TR")
private val TicketDate: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", Turkish)

/** "8,2". Henüz oy almamış film için null: ekranda "0,0" gibi yanıltıcı bir puan görünmesin. */
fun Movie.scoreText(): String? = voteAverage.takeIf { it > 0 }?.let { String.format(Turkish, "%.1f", it) }

/** "18 ARA 2026". uppercase'e Türkçe verilir: yoksa "i" harfi "I" olur. */
fun Movie.releaseText(): String? = releaseDate?.format(TicketDate)?.uppercase(Turkish)

package com.bil403.iz.ui.detail

import android.content.Context
import android.content.Intent
import com.bil403.iz.R
import com.bil403.iz.domain.model.Movie
import com.bil403.iz.ui.navigation.filmDeepLink

/** "Matrix (1999)". Tarihi bilinmeyen filmde yalnızca ad. Saf fonksiyon: birim testiyle denenir. */
fun Movie.titleWithYear(): String = releaseDate?.let { "$title (${it.year})" } ?: title

/** Herkesin tarayıcıda açabileceği adres. Uygulaması olmayan kişi de filmi görebilsin. */
fun tmdbMovieUrl(movieId: Int): String = "https://www.themoviedb.org/movie/$movieId"

/**
 * Filmi başka bir uygulamayla paylaşır (implicit intent).
 *
 * ACTION_SEND "kimin açacağını ben seçmiyorum" demektir: Android, metin alabilen uygulamaları
 * (WhatsApp, Gmail, Notlar...) listeler. createChooser her seferinde seçim penceresi açar.
 * Metindeki iz:// bağlantısı alıcıda İz kuruluysa doğrudan bu filmin detayını açar (deep link).
 */
fun Context.shareMovie(movie: Movie) {
    val text = getString(R.string.share_movie, movie.titleWithYear(), tmdbMovieUrl(movie.id), filmDeepLink(movie.id))
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, movie.titleWithYear())
        putExtra(Intent.EXTRA_TEXT, text)
    }
    startActivity(Intent.createChooser(send, getString(R.string.share_chooser)))
}

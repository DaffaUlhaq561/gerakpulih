package com.example.gerakpulih.domain.logic

enum class Feedback(val message: String) {
    NOT_VISIBLE("Lengan tidak terlihat"),
    NO_PERSON("Posisikan badan di tengah kamera"),
    START("Mulai angkat lengan perlahan"),
    RAISE_MORE("Angkat sedikit lagi"),
    GOOD_LOWER("Bagus! Turunkan perlahan"),
    CONNECTION("Koneksi lambat, mencoba lagi..."),
    PAUSED("Dijeda"),
}
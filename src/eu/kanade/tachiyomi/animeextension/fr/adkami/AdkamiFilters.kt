package eu.kanade.tachiyomi.animeextension.fr.adkami

import eu.kanade.tachiyomi.animesource.model.AnimeFilter
import eu.kanade.tachiyomi.animesource.model.AnimeFilterList

object AdkamiFilters {

    class Genre(name: String, val id: String) : AnimeFilter.CheckBox(name)

    open class CheckBoxFilterList(name: String, pairs: Array<Pair<String, String>>) : AnimeFilter.Group<Genre>(
        name,
        pairs.map { Genre(it.first, it.second) },
    )

    open class SelectFilter(name: String, val vals: Array<String>) : AnimeFilter.Select<String>(name, vals)

    class GenreFilter : CheckBoxFilterList(
        "Genres",
        arrayOf(
            Pair("Action", "1"),
            Pair("Amitié", "3"),
            Pair("Aventure", "2"),
            Pair("Combat", "4"),
            Pair("Comédie", "5"),
            Pair("Contes & Récits", "6"),
            Pair("Cyber & Mecha", "7"),
            Pair("Dark Fantasy", "8"),
            Pair("Drame", "9"),
            Pair("Ecchi", "10"),
            Pair("Educatif", "11"),
            Pair("Énigme & Policier", "12"),
            Pair("Épique & Héroique", "13"),
            Pair("Espace & Sci-Fiction", "14"),
            Pair("Familial & Jeunesse", "15"),
            Pair("Fantastique & Mythe", "16"),
            Pair("Fantasy", "30"),
            Pair("Gastronomie", "39"),
            Pair("Gender Bender", "61"),
            Pair("Harem", "32"),
            Pair("Historique", "18"),
            Pair("Horreur", "19"),
            Pair("Idols", "38"),
            Pair("Inceste", "36"),
            Pair("Magical Girl", "20"),
            Pair("Mature", "26"),
            Pair("Moe", "25"),
            Pair("Musical", "21"),
            Pair("Mystère", "31"),
            Pair("Psychologique", "22"),
            Pair("Romance", "34"),
            Pair("School Life", "29"),
            Pair("Sport", "23"),
            Pair("Surnaturel", "33"),
            Pair("Survival Game", "40"),
            Pair("Thriller", "35"),
            Pair("Tokusatsu", "41"),
            Pair("Tranche de vie", "24"),
            Pair("Triangle Amoureux", "37"),
            Pair("Yaoi", "27"),
            Pair("Yuri", "28"),
            Pair("Hentai", "17"),
            Pair("Isekai", "42"),
            Pair("Magie", "43"),
            Pair("Ahegao", "45"),
            Pair("Anal", "46"),
            Pair("BDSM", "44"),
            Pair("Blow Job", "63"),
            Pair("Creampie", "68"),
            Pair("Foot Job", "47"),
            Pair("Futanari", "48"),
            Pair("Gang Bang", "58"),
            Pair("Giga seins", "59"),
            Pair("Gros seins", "53"),
            Pair("Hand Job", "66"),
            Pair("Infirmière / Nurse", "51"),
            Pair("Loli", "62"),
            Pair("Maid", "49"),
            Pair("Masturbation", "50"),
            Pair("Milf", "69"),
            Pair("NTR", "55"),
            Pair("Paizuri", "64"),
            Pair("Petits seins", "54"),
            Pair("Public Sex", "67"),
            Pair("Rape", "52"),
            Pair("Tentacle", "60"),
            Pair("Uncensored", "56"),
            Pair("Vanilla", "57"),
            Pair("Virgin", "65"),
        ),
    )

    class RatingFilter : SelectFilter(
        "Note",
        arrayOf(
            "Tous",
            "10 - Chef-d'oeuvre",
            "9 - Énorme",
            "8 - Très bon",
            "7 - Bon",
            "6 - Bien",
            "5 - Moyenne",
            "4 - Mauvais",
            "3 - Très mauvais",
            "2 - Horrible",
            "1 - Épouvantable",
        ),
    )

    class StatusFilter : SelectFilter(
        "Statut",
        arrayOf(
            "Tous",
            "En cours",
            "Terminée",
            "Abandonnée",
        ),
    )

    class OrderFilter : SelectFilter(
        "Trier par",
        arrayOf(
            "Alphabétique",
            "Note",
            "Nombre de votants",
            "Popularité",
        ),
    )

    class EpisodeCountFilter : SelectFilter(
        "Nombre d'épisodes",
        arrayOf(
            "Tous",
            "Peu (1-13)",
            "Normal (14-26)",
            "Beaucoup (27+)",
        ),
    )

    class QualityFilter : SelectFilter(
        "Qualité",
        arrayOf(
            "Tous",
            "Non censuré (NC)",
            "Blu-ray (BD)",
        ),
    )

    fun getFilterList() = AnimeFilterList(
        GenreFilter(),
        RatingFilter(),
        StatusFilter(),
        OrderFilter(),
        EpisodeCountFilter(),
        QualityFilter(),
    )
}

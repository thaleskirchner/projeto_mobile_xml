package com.thales.minhaestante.data.local

import com.thales.minhaestante.data.model.Book
import com.thales.minhaestante.data.model.ReadingStatus

object SeedBooks {

    val books: List<Book> = listOf(
        Book(
            id = "OL1003040W",
            title = "Dom Casmurro",
            author = "Machado de Assis",
            publisher = "L&PM",
            publicationYear = 1899,
            pageCount = 256,
            genres = listOf("Romance", "Clássico"),
            synopsis = "Bento Santiago revisita a própria vida para tentar entender a relação " +
                "com Capitu, em uma narrativa marcada pela dúvida e pela memória.",
            rating = 5,
            status = ReadingStatus.READ,
            localCover = "dom_casmurro",
        ),
        Book(
            id = "OL24141556W",
            title = "Torto Arado",
            author = "Itamar Vieira Junior",
            publisher = "Todavia",
            publicationYear = 2019,
            pageCount = 264,
            genres = listOf("Romance", "Literatura brasileira"),
            synopsis = "Duas irmãs crescem em uma fazenda no sertão baiano, unidas por um " +
                "acidente de infância e pela luta de sua comunidade pela terra.",
            rating = 5,
            status = ReadingStatus.READING,
            localCover = "torto_arado",
        ),
        Book(
            id = "OL27482W",
            title = "O Hobbit",
            subtitle = "ou Lá e de Volta Outra Vez",
            author = "J. R. R. Tolkien",
            publisher = "HarperCollins",
            publicationYear = 1937,
            pageCount = 336,
            genres = listOf("Fantasia", "Aventura"),
            synopsis = "Bilbo Bolseiro deixa o conforto de sua toca para acompanhar um grupo " +
                "de anões em uma jornada até a montanha guardada por um dragão.",
            status = ReadingStatus.WANT_TO_READ,
            localCover = "o_hobbit",
        ),
        Book(
            id = "OL17618370W",
            title = "Código Limpo",
            subtitle = "Habilidades Práticas do Agile Software",
            author = "Robert C. Martin",
            publisher = "Alta Books",
            publicationYear = 2008,
            pageCount = 425,
            genres = listOf("Tecnologia", "Programação"),
            synopsis = "Princípios e exemplos para escrever código legível, fácil de manter " +
                "e de evoluir em equipe.",
            rating = 4,
            status = ReadingStatus.READING,
            localCover = "codigo_limpo",
        ),
        Book(
            id = "OL2900596W",
            title = "Vidas Secas",
            author = "Graciliano Ramos",
            publisher = "Record",
            publicationYear = 1938,
            pageCount = 176,
            genres = listOf("Romance", "Clássico"),
            synopsis = "Uma família de retirantes atravessa o sertão em busca de sobrevivência, " +
                "em capítulos curtos e linguagem seca como a paisagem.",
            rating = 4,
            status = ReadingStatus.READ,
            localCover = "vidas_secas",
        ),
        Book(
            id = "OL17075811W",
            title = "Sapiens",
            subtitle = "Uma Breve História da Humanidade",
            author = "Yuval Noah Harari",
            publisher = "Companhia das Letras",
            publicationYear = 2011,
            pageCount = 464,
            genres = listOf("História", "Não ficção"),
            synopsis = "Um panorama de como o Homo sapiens passou a dominar o planeta, das " +
                "revoluções cognitiva e agrícola até a era científica.",
            status = ReadingStatus.WANT_TO_READ,
            localCover = "sapiens",
        ),
        Book(
            id = "OL1002120W",
            title = "A Hora da Estrela",
            author = "Clarice Lispector",
            publicationYear = 1977,
            status = ReadingStatus.WANT_TO_READ,
            localCover = "a_hora_da_estrela",
        ),
        Book(
            id = "OL5748544W",
            title = "O Programador Pragmático",
            subtitle = "De Aprendiz a Mestre",
            author = "David Thomas e Andrew Hunt",
            publisher = "Bookman",
            publicationYear = 1999,
            pageCount = 352,
            genres = listOf("Tecnologia", "Carreira"),
            synopsis = "Conselhos práticos sobre ofício, responsabilidade e boas práticas " +
                "para quem desenvolve software.",
            status = ReadingStatus.WANT_TO_READ,
            localCover = "o_programador_pragmatico",
        ),
    )
}

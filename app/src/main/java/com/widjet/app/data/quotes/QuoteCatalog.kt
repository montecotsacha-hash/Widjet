package com.widjet.app.data.quotes

data class Quote(val text: String, val author: String)

object QuoteCatalog {
    val all: List<Quote> = listOf(
        Quote("Le succès, c'est tomber sept fois et se relever huit.", "Proverbe japonais"),
        Quote("On ne voit bien qu'avec le cœur. L'essentiel est invisible pour les yeux.", "Antoine de Saint-Exupéry"),
        Quote("Un voyage de mille lieues commence toujours par un premier pas.", "Lao Tseu"),
        Quote("Rien ne se perd, rien ne se crée, tout se transforme.", "Antoine Lavoisier"),
        Quote("Je pense, donc je suis.", "René Descartes"),
        Quote("Le doute est le commencement de la sagesse.", "Aristote"),
        Quote("La simplicité est la sophistication suprême.", "Léonard de Vinci"),
        Quote("Fais de ton mieux jusqu'à ce que tu saches mieux. Puis, quand tu sais mieux, fais mieux.", "Maya Angelou"),
        Quote("Il n'y a pas de vent favorable pour celui qui ne sait où il va.", "Sénèque"),
        Quote("Le meilleur moyen de prédire l'avenir, c'est de le créer.", "Peter Drucker"),
        Quote("La vie, c'est ce qui arrive quand on est occupé à faire d'autres projets.", "John Lennon"),
        Quote("La créativité, c'est l'intelligence qui s'amuse.", "Albert Einstein"),
        Quote("Ce n'est pas la montagne que nous conquérons, mais nous-mêmes.", "Edmund Hillary"),
        Quote("L'enfer, c'est les autres.", "Jean-Paul Sartre"),
        Quote("Ce que l'on conçoit bien s'énonce clairement.", "Nicolas Boileau"),
        Quote("La liberté commence où l'ignorance finit.", "Victor Hugo"),
        Quote("Le courage, c'est d'aller à l'idéal et de comprendre le réel.", "Jean Jaurès"),
        Quote("Chaque jour est une nouvelle occasion de changer les choses.", "Proverbe"),
        Quote("Le savoir s'acquiert par l'étude, la sagesse par l'observation.", "Marilyn vos Savant"),
        Quote("Il faut cultiver notre jardin.", "Voltaire"),
    )

    fun at(index: Int): Quote = all[((index % all.size) + all.size) % all.size]
}

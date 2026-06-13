package com.diligentia.a2048

/**
 * Czysta logika gry 2048 na planszy [size] x [size] (domyślnie 4x4).
 * Klasa nie zna niczego z Androida, dzięki czemu łatwo ją testować.
 */
class Board(val size: Int = 4) {

    /** Wartości kafelków; 0 oznacza puste pole. cells[wiersz][kolumna]. */
    val cells: Array<IntArray> = Array(size) { IntArray(size) }

    var score: Int = 0
        private set

    private val random = java.util.Random()

    enum class Direction { LEFT, RIGHT, UP, DOWN }

    /** Rozpoczyna nową grę: czyści planszę i wstawia dwa kafelki startowe. */
    fun reset() {
        for (r in 0 until size) for (c in 0 until size) cells[r][c] = 0
        score = 0
        spawnTile()
        spawnTile()
    }

    /**
     * Wykonuje ruch w zadanym kierunku.
     * Zwraca true, jeśli plansza faktycznie się zmieniła (wtedy pojawia się nowy kafelek).
     */
    fun move(direction: Direction): Boolean {
        val rotated = toLeftEquivalent(direction)
        var changed = false

        for (r in 0 until size) {
            val original = rotated[r].copyOf()
            val merged = slideAndMergeRow(rotated[r])
            rotated[r] = merged
            if (!original.contentEquals(merged)) changed = true
        }

        fromLeftEquivalent(direction, rotated)

        if (changed) spawnTile()
        return changed
    }

    /** Przesuwa i łączy pojedynczy wiersz w lewo, naliczając punkty. */
    private fun slideAndMergeRow(row: IntArray): IntArray {
        val nonZero = row.filter { it != 0 }.toMutableList()
        val result = mutableListOf<Int>()
        var i = 0
        while (i < nonZero.size) {
            if (i + 1 < nonZero.size && nonZero[i] == nonZero[i + 1]) {
                val mergedValue = nonZero[i] * 2
                result.add(mergedValue)
                score += mergedValue
                i += 2
            } else {
                result.add(nonZero[i])
                i += 1
            }
        }
        while (result.size < size) result.add(0)
        return result.toIntArray()
    }

    /** Wstawia kafelek (2 z prawdopodobieństwem 90%, w przeciwnym razie 4) na losowe puste pole. */
    private fun spawnTile() {
        val empty = mutableListOf<Pair<Int, Int>>()
        for (r in 0 until size) for (c in 0 until size) if (cells[r][c] == 0) empty.add(r to c)
        if (empty.isEmpty()) return
        val (r, c) = empty[random.nextInt(empty.size)]
        cells[r][c] = if (random.nextInt(10) == 0) 4 else 2
    }

    /** Czy są jeszcze jakiekolwiek możliwe ruchy? */
    fun canMove(): Boolean {
        for (r in 0 until size) for (c in 0 until size) {
            if (cells[r][c] == 0) return true
            if (c + 1 < size && cells[r][c] == cells[r][c + 1]) return true
            if (r + 1 < size && cells[r][c] == cells[r + 1][c]) return true
        }
        return false
    }

    /** Czy gdziekolwiek pojawił się kafelek 2048? */
    fun hasReached2048(): Boolean = cells.any { row -> row.any { it >= 2048 } }

    /**
     * Zwraca kopię planszy zorientowaną tak, jakby ruch był "w lewo".
     * Dzięki temu logika scalania jest zapisana tylko raz.
     */
    private fun toLeftEquivalent(direction: Direction): Array<IntArray> {
        val out = Array(size) { IntArray(size) }
        for (r in 0 until size) for (c in 0 until size) {
            out[r][c] = when (direction) {
                Direction.LEFT -> cells[r][c]
                Direction.RIGHT -> cells[r][size - 1 - c]
                Direction.UP -> cells[c][r]
                Direction.DOWN -> cells[size - 1 - c][r]
            }
        }
        return out
    }

    /** Zapisuje przekształconą planszę z powrotem do [cells], odwracając transformację. */
    private fun fromLeftEquivalent(direction: Direction, data: Array<IntArray>) {
        for (r in 0 until size) for (c in 0 until size) {
            when (direction) {
                Direction.LEFT -> cells[r][c] = data[r][c]
                Direction.RIGHT -> cells[r][size - 1 - c] = data[r][c]
                Direction.UP -> cells[c][r] = data[r][c]
                Direction.DOWN -> cells[size - 1 - c][r] = data[r][c]
            }
        }
    }
}

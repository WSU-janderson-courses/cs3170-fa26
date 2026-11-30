package com.example.marblemaze

data class Position(
    val x: Float,
    val y: Float,
)

data class Wall(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
)

data class Hole(
    val position: Position,
    val radius: Float,
)

data class Goal(
    val position: Position,
    val radius: Float
)

data class Maze(
    val width: Float,
    val height: Float,
    val start: Position,
    val goal: Goal,
    val walls: List<Wall>,
    val holes: List<Hole> = emptyList()
)

// our initial level
val defaultMaze = Maze(
    width = 10f,
    height = 16f,

    start = Position(1.5f, 1.5f),

    goal = Goal(
        position = Position(8.5f, 14.5f),
        radius = 0.5f
    ),

    walls = listOf(
        Wall(2.5f, 0f, 0.35f, 11f),
        Wall(4.8f, 4f, 0.35f, 12f),
        Wall(7.2f, 0f, 0.35f, 11f)
    ),

    holes = listOf(
        Hole(Position(1.5f, 7f), 0.45f),
        Hole(Position(3.8f, 8f), 0.45f),
        Hole(Position(6.2f, 12f), 0.45f)
    )
)


package com.example.snakegame

import kotlin.random.Random

enum class Direction {
    UP, DOWN, LEFT, RIGHT
}

data class Point(val x: Int, val y: Int)

class SnakeGame(val gridWidth: Int, val gridHeight: Int) {

    var snake: MutableList<Point> = mutableListOf()
        private set
    var food: Point = Point(0, 0)
        private set
    var direction: Direction = Direction.RIGHT
        private set
    var score: Int = 0
        private set
    var isGameOver: Boolean = false
        private set

    init {
        reset()
    }

    fun reset() {
        val startX = gridWidth / 2
        val startY = gridHeight / 2
        snake = mutableListOf(
            Point(startX, startY),
            Point(startX - 1, startY),
            Point(startX - 2, startY)
        )
        direction = Direction.RIGHT
        score = 0
        isGameOver = false
        spawnFood()
    }

    fun changeDirection(newDirection: Direction) {
        // Prevent reversing into self
        val isOpposite = when (newDirection) {
            Direction.UP -> direction == Direction.DOWN
            Direction.DOWN -> direction == Direction.UP
            Direction.LEFT -> direction == Direction.RIGHT
            Direction.RIGHT -> direction == Direction.LEFT
        }
        if (!isOpposite) {
            direction = newDirection
        }
    }

    fun update() {
        if (isGameOver) return

        val head = snake.first()
        val newHead = when (direction) {
            Direction.UP -> Point(head.x, head.y - 1)
            Direction.DOWN -> Point(head.x, head.y + 1)
            Direction.LEFT -> Point(head.x - 1, head.y)
            Direction.RIGHT -> Point(head.x + 1, head.y)
        }

        // Check wall collision
        if (newHead.x < 0 || newHead.x >= gridWidth ||
            newHead.y < 0 || newHead.y >= gridHeight
        ) {
            isGameOver = true
            return
        }

        // Check self collision
        if (snake.contains(newHead)) {
            isGameOver = true
            return
        }

        snake.add(0, newHead)

        if (newHead == food) {
            score += 10
            spawnFood()
        } else {
            snake.removeAt(snake.size - 1)
        }
    }

    private fun spawnFood() {
        val occupied = snake.toSet()
        val available = mutableListOf<Point>()
        for (x in 0 until gridWidth) {
            for (y in 0 until gridHeight) {
                val p = Point(x, y)
                if (p !in occupied) {
                    available.add(p)
                }
            }
        }
        if (available.isNotEmpty()) {
            food = available[Random.nextInt(available.size)]
        }
    }
}

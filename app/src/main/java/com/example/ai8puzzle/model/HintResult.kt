package com.example.ai8puzzle.model

data class HintResult(
    val move: Move,
    val g: Int,
    val h: Int,
    val f: Int,
    val resultingBoard: List<Int>
)

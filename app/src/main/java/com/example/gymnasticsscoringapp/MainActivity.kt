package com.example.gymnasticsscoringapp

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var titleText: TextView
    private lateinit var scoreText: TextView
    private lateinit var elementText: TextView
    private lateinit var performButton: Button
    private lateinit var deductionButton: Button
    private lateinit var resetButton: Button

    private var currentScore = 0
    private var currentElement = 1
    private var deductionTaken = false
    private var routineCompleted = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initializeViews()
        setupClickListeners()
        updateUI()
    }

    private fun initializeViews() {
        titleText = findViewById(R.id.titleText)
        scoreText = findViewById(R.id.scoreText)
        elementText = findViewById(R.id.elementText)
        performButton = findViewById(R.id.performButton)
        deductionButton = findViewById(R.id.deductionButton)
        resetButton = findViewById(R.id.resetButton)
    }

    private fun setupClickListeners() {
        performButton.setOnClickListener {
            performElement()
        }

        deductionButton.setOnClickListener {
            applyDeduction()
        }

        resetButton.setOnClickListener {
            resetGame()
        }
    }

    private fun performElement() {
        // Can't perform if deduction was taken or routine is completed
        if (deductionTaken || routineCompleted) {
            return
        }

        // Can't go beyond element 10
        if (currentElement > 10) {
            return
        }

        // Add points based on current element difficulty
        val pointsToAdd = when (currentElement) {
            in 1..3 -> 1  // Basic elements
            in 4..7 -> 2  // Intermediate elements
            in 8..10 -> 3 // Advanced elements
            else -> 0
        }

        currentScore = minOf(currentScore + pointsToAdd, 20) // Cap at 20
        currentElement++

        // Check if routine is completed
        if (currentElement > 10) {
            routineCompleted = true
        }

        updateUI()
    }

    private fun applyDeduction() {
        // Can't apply deduction until first element is completed
        if (currentElement <= 1) {
            return
        }

        // Can't apply deduction if routine is completed
        if (routineCompleted) {
            return
        }

        // Can't apply deduction if already taken
        if (deductionTaken) {
            return
        }

        currentScore = maxOf(currentScore - 2, 0) // Floor at 0
        deductionTaken = true
        updateUI()
    }

    private fun resetGame() {
        currentScore = 0
        currentElement = 1
        deductionTaken = false
        routineCompleted = false
        updateUI()
    }

    private fun updateUI() {
        // Update score text
        scoreText.text = currentScore.toString()

        // Update element text
        if (currentElement > 10) {
            elementText.text = "Routine Complete"
        } else {
            elementText.text = "Element: $currentElement"
        }

        // Update score color based on current zone
        val scoreColor = when {
            currentElement <= 3 -> ContextCompat.getColor(this, android.R.color.holo_blue_dark)
            currentElement <= 7 -> ContextCompat.getColor(this, android.R.color.holo_green_dark)
            else -> ContextCompat.getColor(this, android.R.color.holo_orange_dark)
        }
        scoreText.setTextColor(scoreColor)

        // Update button states
        performButton.isEnabled = !deductionTaken && !routineCompleted
        deductionButton.isEnabled = currentElement > 1 && !deductionTaken && !routineCompleted

        // Update button text to show current state
        when {
            routineCompleted -> {
                performButton.text = "Routine Complete"
                deductionButton.text = "No Deductions"
            }
            deductionTaken -> {
                performButton.text = "Cannot Perform"
                deductionButton.text = "Deduction Applied"
            }
            currentElement <= 1 -> {
                performButton.text = "Perform Element"
                deductionButton.text = "Complete Element 1 First"
            }
            else -> {
                performButton.text = "Perform Element"
                deductionButton.text = "Apply Deduction (-2)"
            }
        }
    }
}
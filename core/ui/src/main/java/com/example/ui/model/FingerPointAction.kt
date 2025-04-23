package com.example.ui.model

import androidx.compose.ui.graphics.Color
import com.example.designsystem.theme.pickerColor
import com.example.designsystem.theme.white
import com.example.ui.component.FingerTouchPoint

interface FingerPointHandler {
    /**
        Select color for each finger point
     */
    fun randomnize(): Color

    /**
     *  handle each activity of each feature
     */
    fun action(finger: List<FingerTouchPoint>)

    /**
     * handle the result
     */
    fun onResult()
}

class Ranking : FingerPointHandler {
    override fun randomnize(): Color {
        return pickerColor.random()
    }

    override fun action(finger: List<FingerTouchPoint>) {
        val listRanking = finger.indices.toList()
        listRanking.shuffled()
        val mapRanking = finger.zip(listRanking)
    }

    override fun onResult() {
        TODO("Not yet implemented")
    }
}

class ChooseNumber(private val number: Int) : FingerPointHandler {
    override fun randomnize(): Color {
        return pickerColor.random()
    }

    override fun action(finger: List<FingerTouchPoint>) {
        val chooseItem = finger.shuffled().take(number)
    }

    override fun onResult() {
        TODO("Not yet implemented")
    }
}

class HomoGraft(private val number: Int) : FingerPointHandler {
    override fun randomnize(): Color {
        return white
    }

    override fun action(finger: List<FingerTouchPoint>) {
        TODO("Not yet implemented")
    }

    override fun onResult() {
        TODO("Not yet implemented")
    }

}
package com.example.exception.validation

abstract class TextFormException : Exception()

class RouletteException : TextFormException()
class OptionException(val optionIndex: List<Int>) : TextFormException()
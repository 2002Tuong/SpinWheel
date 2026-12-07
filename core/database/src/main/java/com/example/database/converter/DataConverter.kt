package com.example.database.converter

import com.example.database.entity.DareEntity
import com.example.database.entity.OptionEntity
import com.example.database.entity.RouletteEntity
import com.example.database.entity.RouletteWithOptionEntity
import com.example.model.Dare
import com.example.model.Option
import com.example.model.Roulette

fun DareEntity.toDare(): Dare = Dare(this.question)
fun Dare.toDareEntity(): DareEntity = DareEntity(this.question)
fun OptionEntity.toOption(): Option = Option(this.option, this.color, this.quantity)
fun Option.toOptionEntity(rouletteId: Int): OptionEntity = OptionEntity(rouletteCreatedId = rouletteId, option = this.option, color = this.color, quantity =  this.quantity)
fun RouletteWithOptionEntity.toRoulette(): Roulette = Roulette(id = this.roulette.id, name = this.roulette.name, options = this.options.map { it.toOption() })
fun Roulette.toRouletteEntity(): RouletteEntity = RouletteEntity(id = this.id, name = this.name)
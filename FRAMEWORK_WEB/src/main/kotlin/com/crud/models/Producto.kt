package com.crud.models

import org.jetbrains.exposed.sql.Table
import kotlinx.serialization.Serializable

object Productos : Table() {
    val id = integer("id").autoIncrement()
    val nombre = varchar("nombre", 255)
    val precio = double("precio")
    val stock = integer("stock")
    override val primaryKey = PrimaryKey(id)
}

@Serializable
data class Producto(
    val id: Int? = null,
    val nombre: String,
    val precio: Double,
    val stock: Int
)

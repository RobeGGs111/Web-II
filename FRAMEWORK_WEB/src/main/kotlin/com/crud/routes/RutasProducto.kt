package com.crud.routes

import com.crud.models.Producto
import com.crud.models.Productos
import io.ktor.server.routing.*
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.request.*
import io.ktor.server.plugins.*
import io.ktor.server.http.content.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq

fun Application.configureRouting() {
    routing {
        // Servir archivos estáticos (frontend HTML)
        static("/") {
            resources("static")
            defaultResource("index.html", "static")
        }

        // CRUD Productos
        route("/productos") {

            get {
                try {
                    val productos = transaction {
                        Productos.selectAll().map {
                            Producto(
                                id = it[Productos.id],
                                nombre = it[Productos.nombre],
                                precio = it[Productos.precio],
                                stock = it[Productos.stock]
                            )
                        }
                    }
                    call.respond(productos)
                } catch (e: Exception) {
                    e.printStackTrace()
                    call.respondText("Error al obtener productos: ${e.message}", status = io.ktor.http.HttpStatusCode.InternalServerError)
                }
            }

            post {
                try {
                    val producto = call.receive<Producto>()
                    val id = transaction {
                        Productos.insert {
                            it[nombre] = producto.nombre
                            it[precio] = producto.precio
                            it[stock] = producto.stock
                        } get Productos.id
                    }
                    call.respond(producto.copy(id = id))
                } catch (e: Exception) {
                    e.printStackTrace()
                    call.respondText("Error al guardar producto: ${e.message}", status = io.ktor.http.HttpStatusCode.BadRequest)
                }
            }

            put("/{id}") {
                try {
                    val id = call.parameters["id"]?.toIntOrNull() ?: throw BadRequestException("ID inválido")
                    val producto = call.receive<Producto>()
                    transaction {
                        Productos.update({ Productos.id eq id }) {
                            it[nombre] = producto.nombre
                            it[precio] = producto.precio
                            it[stock] = producto.stock
                        }
                    }
                    call.respond(producto.copy(id = id))
                } catch (e: Exception) {
                    e.printStackTrace()
                    call.respondText("Error al actualizar producto: ${e.message}", status = io.ktor.http.HttpStatusCode.BadRequest)
                }
            }

            delete("/{id}") {
                try {
                    val id = call.parameters["id"]?.toIntOrNull() ?: throw BadRequestException("ID inválido")
                    transaction {
                        Productos.deleteWhere { Productos.id eq id }
                    }
                    call.respondText("Producto eliminado")
                } catch (e: Exception) {
                    e.printStackTrace()
                    call.respondText("Error al eliminar producto: ${e.message}", status = io.ktor.http.HttpStatusCode.BadRequest)
                }
            }
        }
    }
}

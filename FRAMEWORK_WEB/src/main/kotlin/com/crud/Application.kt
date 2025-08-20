package com.crud

import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.SchemaUtils
import com.crud.models.Productos
import com.crud.routes.configureRouting

fun main() {
    // Conectar a H2 en memoria
    Database.connect(
        url = "jdbc:h2:mem:test;DB_CLOSE_DELAY=-1;",
        driver = "org.h2.Driver"
    )

    // Crear tabla Productos si no existe
    transaction {
        SchemaUtils.create(Productos)
    }

    // Iniciar servidor Ktor
    embeddedServer(Netty, port = 8080, host = "0.0.0.0") {
        // Habilitar serialización JSON
        install(ContentNegotiation) {
            json()
        }

        // Configurar rutas
        configureRouting()
    }.start(wait = true)
}

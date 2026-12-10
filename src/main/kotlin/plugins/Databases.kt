package com.vitaflow.plugins

import com.vitaflow.db.AgendamentosTable
import com.vitaflow.db.AtendimentosTable
import com.vitaflow.db.PacientesTable
import com.vitaflow.db.UsersTable
import io.ktor.server.application.*
import org.flywaydb.core.Flyway
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import java.net.URI

fun Application.configureDatabases() {
    val driver = environment.config.propertyOrNull("database.driver")?.getString() ?: "org.postgresql.Driver"
    
    val envDbUrl = System.getenv("SUPABASE_URL") 
        ?: System.getenv("JDBC_DATABASE_URL") 
        ?: System.getenv("DATABASE_URL")
        ?: environment.config.propertyOrNull("database.url")?.getString() 
        ?: "jdbc:postgresql://localhost:5432/vitaflow"

    val envUser = System.getenv("DB_USER")
    val envPassword = System.getenv("DB_PASSWORD")

    val (url, user, password) = if (envDbUrl.startsWith("jdbc:")) {
        Triple(
            envDbUrl,
            envUser ?: environment.config.propertyOrNull("database.user")?.getString() ?: "postgres",
            envPassword ?: environment.config.propertyOrNull("database.password")?.getString() ?: ""
        )
    } else {
        // Parse URI like postgres://user:pass@host:port/dbname (Supabase / Render format)
        try {
            val uri = URI(envDbUrl)
            val userInfo = uri.userInfo?.split(":") ?: listOf("", "")
            val parsedUser = userInfo.getOrElse(0) { "" }.ifEmpty { envUser ?: environment.config.propertyOrNull("database.user")?.getString() ?: "postgres" }
            val parsedPassword = userInfo.getOrElse(1) { "" }.ifEmpty { envPassword ?: environment.config.propertyOrNull("database.password")?.getString() ?: "" }
            
            val scheme = if (uri.scheme == "postgres" || uri.scheme == "postgresql") "jdbc:postgresql" else "jdbc:${uri.scheme}"
            val portStr = if (uri.port != -1) ":${uri.port}" else ""
            val jdbcUrl = "$scheme://${uri.host}$portStr${uri.path}"
            
            Triple(jdbcUrl, parsedUser, parsedPassword)
        } catch (_: Exception) {
            Triple(
                envDbUrl,
                envUser ?: environment.config.propertyOrNull("database.user")?.getString() ?: "postgres",
                envPassword ?: environment.config.propertyOrNull("database.password")?.getString() ?: ""
            )
        }
    }

    // Run Flyway migrations with baselineVersion "0" so V1 migration executes
    val flyway = Flyway.configure()
        .dataSource(url, user, password)
        .baselineOnMigrate(true)
        .baselineVersion("0")
        .load()
    flyway.migrate()

    Database.connect(
        url = url,
        driver = driver,
        user = user,
        password = password
    )

    transaction {
        SchemaUtils.create(
            PacientesTable,
            AtendimentosTable,
            AgendamentosTable,
            UsersTable
        )

        if (UsersTable.selectAll().count() == 0L) {
            UsersTable.insert {
                it[UsersTable.username] = "admin"
                it[UsersTable.password] = "admin"
                it[UsersTable.role] = "ADMIN"
                it[UsersTable.nomeCompleto] = "Administrador do Sistema"
            }
        }
    }
}

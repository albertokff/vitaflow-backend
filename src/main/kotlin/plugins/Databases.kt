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
import java.net.URLDecoder

private fun parseDatabaseUrl(rawUrl: String): Triple<String, String, String> {
    if (rawUrl.startsWith("jdbc:")) {
        return Triple(rawUrl, "", "")
    }
    
    val withoutScheme = rawUrl
        .removePrefix("postgresql://")
        .removePrefix("postgres://")
    
    val atIndex = withoutScheme.lastIndexOf('@')
    if (atIndex == -1) {
        val jdbcUrl = "jdbc:postgresql://$withoutScheme"
        return Triple(jdbcUrl, "", "")
    }
    
    val userInfo = withoutScheme.substring(0, atIndex)
    val hostPortPath = withoutScheme.substring(atIndex + 1)
    
    val colonIndex = userInfo.indexOf(':')
    val user = if (colonIndex != -1) userInfo.substring(0, colonIndex) else userInfo
    val encodedPassword = if (colonIndex != -1) userInfo.substring(colonIndex + 1) else ""
    
    val password = try {
        URLDecoder.decode(encodedPassword, "UTF-8")
    } catch (_: Exception) {
        encodedPassword
    }
    
    val jdbcUrl = "jdbc:postgresql://$hostPortPath"
    return Triple(jdbcUrl, user, password)
}

fun Application.configureDatabases() {
    val driver = environment.config.propertyOrNull("database.driver")?.getString() ?: "org.postgresql.Driver"
    
    val envDbUrl = System.getenv("SUPABASE_URL") 
        ?: System.getenv("JDBC_DATABASE_URL") 
        ?: System.getenv("DATABASE_URL")
        ?: environment.config.propertyOrNull("database.url")?.getString() 
        ?: "jdbc:postgresql://localhost:5432/vitaflow"

    val envUser = System.getenv("DB_USER")
    val envPassword = System.getenv("DB_PASSWORD")

    val (extractedUrl, extractedUser, extractedPassword) = parseDatabaseUrl(envDbUrl)

    val url = if (envDbUrl.startsWith("jdbc:")) envDbUrl else extractedUrl
    val user = envUser?.takeIf { it.isNotBlank() } 
        ?: extractedUser.takeIf { it.isNotBlank() } 
        ?: environment.config.propertyOrNull("database.user")?.getString() 
        ?: "postgres"
    
    val password = envPassword?.takeIf { it.isNotBlank() } 
        ?: extractedPassword.takeIf { it.isNotBlank() } 
        ?: environment.config.propertyOrNull("database.password")?.getString() 
        ?: ""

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

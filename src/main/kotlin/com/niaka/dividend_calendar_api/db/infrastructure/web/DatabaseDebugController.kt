package com.niaka.dividend_calendar_api.db.infrastructure.web

import com.niaka.dividend_calendar_api.db.infrastructure.web.dto.DatabasePingResponse
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import javax.sql.DataSource

@RestController
@RequestMapping("/api/debug/db")
class DatabaseDebugController(
    private val dataSource: DataSource,
) {

    @GetMapping("/ping")
    fun ping(): DatabasePingResponse =
        dataSource.connection.use { connection ->
            val metadata = connection.metaData
            val databaseTime = connection.createStatement().use { statement ->
                statement.executeQuery("select current_timestamp").use { resultSet ->
                    resultSet.next()
                    resultSet.getString(1)
                }
            }

            DatabasePingResponse(
                status = "UP",
                productName = metadata.databaseProductName,
                productVersion = metadata.databaseProductVersion,
                url = metadata.url,
                currentTimestamp = databaseTime,
            )
        }
}

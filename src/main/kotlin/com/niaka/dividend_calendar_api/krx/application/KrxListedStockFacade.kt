package com.niaka.dividend_calendar_api.krx.application

import com.niaka.dividend_calendar_api.common.error.ApiException
import com.niaka.dividend_calendar_api.common.error.ErrorCode
import com.niaka.dividend_calendar_api.krx.application.port.out.KrxListedStockClient
import com.niaka.dividend_calendar_api.krx.infrastructure.client.dto.KrxListedStockItem
import com.niaka.dividend_calendar_api.krx.infrastructure.client.dto.KrxListedStockPage
import com.niaka.dividend_calendar_api.krx.config.KrxListedStockProperties
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import tools.jackson.databind.JsonNode
import java.time.LocalDate
import java.time.ZoneId

@Service
class KrxListedStockFacade(
    private val krxListedStockClient: KrxListedStockClient,
    private val properties: KrxListedStockProperties,
) {

    fun fetchListedStocks(): KrxListedStockFetchResult {
        val baseDate = findLatestAvailableBaseDate()
        val pageSize = properties.pageSize
        val allItems = mutableListOf<KrxListedStockItem>()
        var pageNo = 1
        var totalCount = 0

        while (true) {
            val page = fetchPage(baseDate, pageNo)
            if (pageNo == 1) {
                totalCount = page.totalCount
            }

            if (page.items.isEmpty()) {
                break
            }

            allItems += page.items
            if (allItems.size >= totalCount || page.items.size < pageSize) {
                break
            }

            pageNo += 1
        }

        logger.info(
            "Fetched KRX listed stocks. baseDate={}, totalCount={}, fetchedCount={}, pageCount={}",
            baseDate,
            totalCount,
            allItems.size,
            pageNo,
        )

        return KrxListedStockFetchResult(
            baseDate = baseDate,
            totalCount = totalCount,
            items = allItems,
        )
    }

    private fun findLatestAvailableBaseDate(): String {
        val today = LocalDate.now(ZoneId.of("Asia/Seoul"))

        for (offset in 0..properties.maxLookbackDays) {
            val candidate = today.minusDays(offset.toLong()).format(BASIC_DATE_FORMATTER)
            val page = fetchPage(candidate, 1)
            if (page.items.isNotEmpty()) {
                logger.info("Selected KRX base date. baseDate={}, totalCount={}", candidate, page.totalCount)
                return candidate
            }
        }

        throw ApiException(
            ErrorCode.EXTERNAL_API_ERROR,
            "최근 ${properties.maxLookbackDays}일 내 KRX 상장종목정보를 찾지 못했습니다.",
        )
    }

    private fun fetchPage(
        baseDate: String,
        pageNo: Int,
    ): KrxListedStockPage {
        val root = krxListedStockClient.fetchPage(
            baseDate = baseDate,
            pageNo = pageNo,
        )

        val header = root.path("response").path("header")
        val resultCode = header.path("resultCode").asText("")
        if (resultCode.isNotBlank() && resultCode != "00") {
            throw ApiException(
                ErrorCode.EXTERNAL_API_ERROR,
                "KRX 상장종목정보 조회에 실패했습니다. resultCode=$resultCode, resultMsg=${header.path("resultMsg").asText("")}",
            )
        }

        val body = root.path("response").path("body")
        val totalCount = body.path("totalCount").asInt(0)
        val itemNode = body.path("items").path("item")
        val items = when {
            itemNode.isArray -> itemNode.mapNotNull { it.toListedStockItem(baseDate) }
            itemNode.isObject && !itemNode.isMissingNode && !itemNode.isNull -> listOfNotNull(itemNode.toListedStockItem(baseDate))
            else -> emptyList()
        }

        return KrxListedStockPage(
            totalCount = totalCount,
            items = items,
        )
    }

    private fun JsonNode.toListedStockItem(baseDate: String): KrxListedStockItem? {
        val stockCode = textValue("srtnCd") ?: return null
        val itemName = textValue("itmsNm") ?: textValue("corpNm") ?: return null
        val corporationName = textValue("corpNm") ?: itemName
        return KrxListedStockItem(
            baseDate = textValue("basDt") ?: baseDate,
            stockCode = stockCode,
            itemName = itemName,
            corporationName = corporationName,
            marketCategory = textValue("mrktCtg"),
            isinCode = textValue("isinCd"),
            corporationRegistrationNumber = textValue("crno"),
        )
    }

    private fun JsonNode.textValue(fieldName: String): String? =
        path(fieldName)
            .asText("")
            .trim()
            .takeIf { it.isNotBlank() }

    companion object {
        private val logger = LoggerFactory.getLogger(KrxListedStockFacade::class.java)
        private val BASIC_DATE_FORMATTER = java.time.format.DateTimeFormatter.BASIC_ISO_DATE
    }
}

data class KrxListedStockFetchResult(
    val baseDate: String,
    val totalCount: Int,
    val items: List<KrxListedStockItem>,
)

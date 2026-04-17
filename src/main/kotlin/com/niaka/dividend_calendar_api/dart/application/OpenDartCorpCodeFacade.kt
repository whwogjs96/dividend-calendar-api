package com.niaka.dividend_calendar_api.dart.application

import com.niaka.dividend_calendar_api.common.error.ApiException
import com.niaka.dividend_calendar_api.common.error.ErrorCode
import com.niaka.dividend_calendar_api.dart.application.port.out.OpenDartCorpCodeClient
import com.niaka.dividend_calendar_api.dart.infrastructure.client.dto.OpenDartCorpCodeItem
import org.springframework.stereotype.Service
import java.io.ByteArrayInputStream
import java.nio.charset.StandardCharsets
import java.util.zip.ZipInputStream
import javax.xml.stream.XMLInputFactory
import javax.xml.stream.XMLStreamConstants

@Service
class OpenDartCorpCodeFacade(
    private val openDartCorpCodeClient: OpenDartCorpCodeClient,
) {

    fun fetchCorpCodes(): List<OpenDartCorpCodeItem> {
        val zipBytes = openDartCorpCodeClient.downloadCorpCodes()
        return parseCorpCodeXmlFromZip(zipBytes)
    }

    private fun parseCorpCodeXmlFromZip(zipBytes: ByteArray): List<OpenDartCorpCodeItem> {
        ZipInputStream(ByteArrayInputStream(zipBytes)).use { zipInputStream ->
            zipInputStream.nextEntry
                ?: throw ApiException(ErrorCode.EXTERNAL_API_ERROR, "Open DART 고유번호 ZIP 파일이 비어 있습니다.")

            return parseCorpCodeXml(zipInputStream)
        }
    }

    private fun parseCorpCodeXml(zipInputStream: ZipInputStream): List<OpenDartCorpCodeItem> {
        val inputFactory = XMLInputFactory.newFactory().apply {
            setProperty(XMLInputFactory.SUPPORT_DTD, false)
            setProperty("javax.xml.stream.isSupportingExternalEntities", false)
        }
        val reader = inputFactory.createXMLStreamReader(zipInputStream, StandardCharsets.UTF_8.name())
        val items = mutableListOf<OpenDartCorpCodeItem>()

        var currentField: String? = null
        var corpCode = ""
        var corpName = ""
        var corpEngName: String? = null
        var stockCode: String? = null
        var modifyDate: String? = null

        fun resetCurrentItem() {
            corpCode = ""
            corpName = ""
            corpEngName = null
            stockCode = null
            modifyDate = null
        }

        try {
            while (reader.hasNext()) {
                when (reader.next()) {
                    XMLStreamConstants.START_ELEMENT -> {
                        val localName = reader.localName
                        if (localName == "list") {
                            resetCurrentItem()
                            currentField = null
                        } else {
                            currentField = localName
                        }
                    }

                    XMLStreamConstants.CHARACTERS,
                    XMLStreamConstants.CDATA,
                    -> {
                        if (reader.isWhiteSpace) {
                            continue
                        }

                        val value = reader.text.trim()
                        if (value.isBlank()) {
                            continue
                        }

                        when (currentField) {
                            "corp_code" -> corpCode = value
                            "corp_name" -> corpName = value
                            "corp_eng_name" -> corpEngName = value
                            "stock_code" -> stockCode = value
                            "modify_date" -> modifyDate = value
                        }
                    }

                    XMLStreamConstants.END_ELEMENT -> {
                        val localName = reader.localName
                        if (localName == "list") {
                            items += OpenDartCorpCodeItem(
                                corpCode = corpCode,
                                corpName = corpName,
                                corpEngName = corpEngName?.takeUnless { it.isBlank() },
                                stockCode = stockCode?.takeUnless { it.isBlank() },
                                modifyDate = modifyDate?.takeUnless { it.isBlank() },
                            )
                        }
                        currentField = null
                    }
                }
            }
        } finally {
            reader.close()
        }

        return items
    }
}

package com.niaka.dividend_calendar_api.dart.application

import com.niaka.dividend_calendar_api.common.error.ApiException
import com.niaka.dividend_calendar_api.common.error.ErrorCode
import com.niaka.dividend_calendar_api.dart.application.port.out.OpenDartCorpCodeClient
import com.niaka.dividend_calendar_api.dart.infrastructure.client.dto.OpenDartCorpCodeItem
import org.springframework.stereotype.Service
import org.w3c.dom.Element
import org.xml.sax.InputSource
import java.io.ByteArrayInputStream
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets
import java.util.zip.ZipInputStream
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory

@Service
class OpenDartCorpCodeFacade(
    private val openDartCorpCodeClient: OpenDartCorpCodeClient,
) {

    fun fetchCorpCodes(): List<OpenDartCorpCodeItem> {
        val zipBytes = openDartCorpCodeClient.downloadCorpCodes()
        val xmlBytes = unzipCorpCodeXml(zipBytes)
        return parseCorpCodeXml(xmlBytes)
    }

    private fun unzipCorpCodeXml(zipBytes: ByteArray): ByteArray {
        ZipInputStream(ByteArrayInputStream(zipBytes)).use { zipInputStream ->
            val entry = zipInputStream.nextEntry
                ?: throw ApiException(ErrorCode.EXTERNAL_API_ERROR, "Open DART 고유번호 ZIP 파일이 비어 있습니다.")

            return zipInputStream.readAllBytes()
        }
    }

    private fun parseCorpCodeXml(xmlBytes: ByteArray): List<OpenDartCorpCodeItem> {
        val factory = DocumentBuilderFactory.newInstance().apply {
            setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
            setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            setFeature("http://xml.org/sax/features/external-general-entities", false)
            setFeature("http://xml.org/sax/features/external-parameter-entities", false)
            isXIncludeAware = false
            isExpandEntityReferences = false
        }

        val builder = factory.newDocumentBuilder()
        val document = InputStreamReader(ByteArrayInputStream(xmlBytes), StandardCharsets.UTF_8).use { reader ->
            builder.parse(InputSource(reader))
        }
        val nodes = document.getElementsByTagName("list")

        return List(nodes.length) { index ->
            val element = nodes.item(index) as Element
            OpenDartCorpCodeItem(
                corpCode = element.textOf("corp_code"),
                corpName = element.textOf("corp_name"),
                corpEngName = element.textOfOrNull("corp_eng_name"),
                stockCode = element.textOfOrNull("stock_code"),
                modifyDate = element.textOfOrNull("modify_date"),
            )
        }
    }

    private fun Element.textOf(tagName: String): String =
        getElementsByTagName(tagName)
            .item(0)
            ?.textContent
            ?.trim()
            .orEmpty()

    private fun Element.textOfOrNull(tagName: String): String? =
        textOf(tagName).takeUnless { it.isBlank() }
}

package frb.axeron.manager.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BuildBetterMetadataTest {

    @Test
    fun developerIdentityMatchesOfficialSpecification() {
        assertEquals("BBT MANAGER", BuildBetterMetadata.APP_NAME)
        assertEquals("BuildBetter (BBT)", BuildBetterMetadata.BRAND_NAME)
        assertEquals("Protik Mondal", BuildBetterMetadata.DEVELOPER_NAME)
        assertEquals("MIKEY", BuildBetterMetadata.DEVELOPER_ALIAS)
        assertEquals("Protik Mondal (MIKEY)", BuildBetterMetadata.DEVELOPER_DISPLAY)
        assertEquals("Independent Software Developer", BuildBetterMetadata.DEVELOPER_TYPE)
        assertEquals("India", BuildBetterMetadata.COUNTRY)
        assertEquals("protikmondal453@gmail.com", BuildBetterMetadata.EMAIL)
        assertEquals("mailto:protikmondal453@gmail.com", BuildBetterMetadata.EMAIL_URI)
    }

    @Test
    fun officialUrlsUseHttpsAndExactDestinations() {
        val urls = listOf(
            BuildBetterMetadata.WEBSITE_URL,
            BuildBetterMetadata.WEBSITE_GUIDE_URL,
            BuildBetterMetadata.WEBSITE_WIRELESS_GUIDE_URL,
            BuildBetterMetadata.WEBSITE_FAQ_URL,
            BuildBetterMetadata.WEBSITE_ACTIVATE_URL,
            BuildBetterMetadata.GITHUB_URL,
            BuildBetterMetadata.TELEGRAM_CHANNEL_URL,
            BuildBetterMetadata.TELEGRAM_SUPPORT_URL,
            BuildBetterMetadata.YOUTUBE_URL,
            BuildBetterMetadata.BUY_ME_A_COFFEE_URL,
        )
        urls.forEach { url ->
            assertTrue("Expected HTTPS URL: $url", url.startsWith("https://"))
        }

        assertEquals("https://bbt-manager.protikmondal453.workers.dev/", BuildBetterMetadata.WEBSITE_URL)
        assertEquals("https://bbt-manager.protikmondal453.workers.dev/#/activate", BuildBetterMetadata.WEBSITE_ACTIVATE_URL)
        assertEquals("https://github.com/Protik678", BuildBetterMetadata.GITHUB_URL)
        assertEquals("https://t.me/BuildBetters", BuildBetterMetadata.TELEGRAM_CHANNEL_URL)
        assertEquals("https://t.me/BuildBetterDEV", BuildBetterMetadata.TELEGRAM_SUPPORT_URL)
        assertEquals("https://youtube.com/@bbtweaks?si=Z07bLmCavpGu-wgg", BuildBetterMetadata.YOUTUBE_URL)
        assertEquals("https://buymeacoffee.com/bbtmikey", BuildBetterMetadata.BUY_ME_A_COFFEE_URL)
    }
}

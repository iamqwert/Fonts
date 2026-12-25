package dev.iamqwert.fonts

import dev.iamqwert.fonts.data.local.KnowledgeCatalog
import org.junit.Assert.assertTrue
import org.junit.Test

class KnowledgeCatalogTest {

    @Test
    fun catalogsArePopulatedInBothLanguages() {
        assertTrue(KnowledgeCatalog.articles(isChinese = true).size >= 5)
        assertTrue(KnowledgeCatalog.articles(isChinese = false).size >= 5)
        assertTrue(KnowledgeCatalog.glossary(isChinese = true).size >= 10)
        assertTrue(KnowledgeCatalog.glossary(isChinese = false).size >= 10)
        assertTrue(KnowledgeCatalog.faqs(isChinese = true).size >= 5)
        assertTrue(KnowledgeCatalog.faqs(isChinese = false).size >= 5)
    }

    @Test
    fun searchFiltersGuidesGlossaryAndFaqs() {
        val zhArticles = KnowledgeCatalog.filterArticles(KnowledgeCatalog.articles(isChinese = true), "可变")
        assertTrue(zhArticles.any { it.id == "variable_fonts" })

        val enGlossary = KnowledgeCatalog.filterGlossary(KnowledgeCatalog.glossary(isChinese = false), "opsz")
        assertTrue(enGlossary.any { it.term.contains("opsz", ignoreCase = true) })

        val enFaqs = KnowledgeCatalog.filterFaqs(KnowledgeCatalog.faqs(isChinese = false), "commercial")
        assertTrue(enFaqs.any { it.id == "commercial_use" })
    }
}

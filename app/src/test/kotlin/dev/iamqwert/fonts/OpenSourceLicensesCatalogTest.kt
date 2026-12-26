package dev.iamqwert.fonts

import dev.iamqwert.fonts.data.local.OpenSourceLicensesCatalog
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OpenSourceLicensesCatalogTest {
    @Test
    fun allDependencies_haveRequiredComplianceMetadataAndFullLicenseText() {
        val deps = OpenSourceLicensesCatalog.dependencies
        assertTrue(deps.size >= 8)

        deps.forEach { dep ->
            assertTrue("Missing name for ${dep.id}", dep.name.isNotBlank())
            assertTrue("Missing artifact for ${dep.id}", dep.artifact.isNotBlank())
            assertTrue("Missing version for ${dep.id}", dep.version.isNotBlank())
            assertTrue("Missing copyright for ${dep.id}", dep.copyright.contains("Copyright"))
            assertTrue("Invalid URL for ${dep.id}", dep.url.startsWith("https://"))
            val fullLicense = OpenSourceLicensesCatalog.licenseBySpdx(dep.licenseSpdx)
            assertTrue("Empty full license text for ${dep.licenseSpdx}", fullLicense.fullText.length > 500)
            assertFalse("SummaryEn should not end with period for ${dep.id}", dep.summaryEn.endsWith("."))
            assertFalse("SummaryZh should not end with period for ${dep.id}", dep.summaryZh.endsWith("。"))
        }
    }

    @Test
    fun dependencies_areSortedAlphabeticallyByName() {
        val names = OpenSourceLicensesCatalog.dependencies.map { it.name }
        val expected = names.sortedWith(String.CASE_INSENSITIVE_ORDER)
        assertTrue(
            "Expected alphabetical order $expected, got $names",
            names == expected,
        )
    }
}

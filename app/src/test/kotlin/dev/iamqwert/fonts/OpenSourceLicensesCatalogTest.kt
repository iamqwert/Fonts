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
        }
    }

    @Test
    fun filterDependencies_matchesByNameArtifactAndLicense() {
        val okhttp = OpenSourceLicensesCatalog.filterDependencies("okhttp", isChinese = false)
        assertTrue(okhttp.any { it.id == "okhttp" })

        val ofl = OpenSourceLicensesCatalog.filterDependencies("OFL-1.1", isChinese = true)
        assertFalse(ofl.isEmpty())
        assertTrue(ofl.all { it.licenseSpdx == OpenSourceLicensesCatalog.SPDX_OFL_1_1 })
    }
}

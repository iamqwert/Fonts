package dev.iamqwert.fonts.data.local

import androidx.compose.runtime.Immutable

@Immutable
data class LicenseFullText(
    val spdxId: String,
    val title: String,
    val fullText: String,
)

@Immutable
data class OpenSourceDependency(
    val id: String,
    val name: String,
    val artifact: String,
    val version: String,
    val copyright: String,
    val licenseSpdx: String,
    val url: String,
    val summaryEn: String,
    val summaryZh: String,
) {
    fun summary(isChinese: Boolean): String = if (isChinese) summaryZh else summaryEn
}

object OpenSourceLicensesCatalog {
    const val SPDX_APACHE_2 = "Apache-2.0"
    const val SPDX_OFL_1_1 = "OFL-1.1"

    val licenses: List<LicenseFullText> = listOf(
        LicenseFullText(
            spdxId = SPDX_APACHE_2,
            title = "Apache License, Version 2.0",
            fullText = APACHE_2_0_TEXT,
        ),
        LicenseFullText(
            spdxId = SPDX_OFL_1_1,
            title = "SIL Open Font License, Version 1.1",
            fullText = SIL_OFL_1_1_TEXT,
        ),
    )

    val dependencies: List<OpenSourceDependency> = listOf(
        OpenSourceDependency(
            id = "kotlin",
            name = "Kotlin Standard Library",
            artifact = "org.jetbrains.kotlin:kotlin-stdlib",
            version = "2.5.0",
            copyright = "Copyright © 2010–2026 JetBrains s.r.o. and Kotlin Programming Language contributors",
            licenseSpdx = SPDX_APACHE_2,
            url = "https://kotlinlang.org",
            summaryEn = "Kotlin language runtime and standard library.",
            summaryZh = "Kotlin 语言运行时与标准库。",
        ),
        OpenSourceDependency(
            id = "kotlinx-coroutines",
            name = "Kotlinx Coroutines",
            artifact = "org.jetbrains.kotlinx:kotlinx-coroutines-android",
            version = "1.11.0",
            copyright = "Copyright © 2000–2026 JetBrains s.r.o.",
            licenseSpdx = SPDX_APACHE_2,
            url = "https://github.com/Kotlin/kotlinx.coroutines",
            summaryEn = "Structured concurrency and asynchronous Flow primitives for Kotlin.",
            summaryZh = "Kotlin 结构化并发与异步 Flow 数据流库。",
        ),
        OpenSourceDependency(
            id = "kotlinx-serialization",
            name = "Kotlinx Serialization JSON",
            artifact = "org.jetbrains.kotlinx:kotlinx-serialization-json",
            version = "1.13.0",
            copyright = "Copyright © 2017–2026 JetBrains s.r.o.",
            licenseSpdx = SPDX_APACHE_2,
            url = "https://github.com/Kotlin/kotlinx.serialization",
            summaryEn = "Multiplatform JSON serialization for catalog metadata, routes, and preferences.",
            summaryZh = "用于目录元数据、导航路由键与本地偏好的 JSON 序列化库。",
        ),
        OpenSourceDependency(
            id = "compose-material3",
            name = "Jetpack Compose & Material 3 Expressive",
            artifact = "androidx.compose:compose-bom / material3",
            version = "BOM 2026.12.00 · M3 1.5.0",
            copyright = "Copyright © The Android Open Source Project",
            licenseSpdx = SPDX_APACHE_2,
            url = "https://developer.android.com/jetpack/compose",
            summaryEn = "Declarative UI toolkit, Material 3 Expressive components, Adaptive Navigation Suite, and extended icons.",
            summaryZh = "声明式 UI 工具包、Material 3 Expressive 组件、自适应导航套件与扩展图标库。",
        ),
        OpenSourceDependency(
            id = "navigation3",
            name = "AndroidX Navigation 3 & NavigationEvent",
            artifact = "androidx.navigation3:navigation3-ui / navigationevent",
            version = "1.2.2 / 1.2.0",
            copyright = "Copyright © The Android Open Source Project",
            licenseSpdx = SPDX_APACHE_2,
            url = "https://developer.android.com/guide/navigation/navigation-3",
            summaryEn = "Type-safe Compose back-stack navigation and predictive back gesture handling.",
            summaryZh = "类型安全的 Compose 导航栈与预测性返回手势框架。",
        ),
        OpenSourceDependency(
            id = "androidx-core-lifecycle",
            name = "AndroidX Core, Activity, Lifecycle, DataStore & ProfileInstaller",
            artifact = "androidx.core / activity / lifecycle / datastore / profileinstaller",
            version = "Core 1.20.0 · Lifecycle 2.11.1 · DataStore 1.3.0",
            copyright = "Copyright © The Android Open Source Project",
            licenseSpdx = SPDX_APACHE_2,
            url = "https://developer.android.com/jetpack/androidx",
            summaryEn = "Core Android KTX utilities, ViewModel lifecycle state, Preferences DataStore, and Baseline Profile installation.",
            summaryZh = "AndroidX 核心扩展、ViewModel 生命周期状态管理、DataStore 持久化与基准配置文件安装器。",
        ),
        OpenSourceDependency(
            id = "okhttp",
            name = "OkHttp",
            artifact = "com.squareup.okhttp3:okhttp",
            version = "5.5.1",
            copyright = "Copyright © 2019 Square, Inc.",
            licenseSpdx = SPDX_APACHE_2,
            url = "https://square.github.io/okhttp/",
            summaryEn = "HTTP client used for HTTPS-only catalog fetches, variable font downloads, and SVG retrieval.",
            summaryZh = "用于 HTTPS 元数据拉取、可变字体下载与 SVG 获取的 HTTP 客户端。",
        ),
        OpenSourceDependency(
            id = "material-symbols",
            name = "Material Symbols & Material Icons",
            artifact = "google/material-design-icons",
            version = "Live Catalog",
            copyright = "Copyright © Google LLC",
            licenseSpdx = SPDX_APACHE_2,
            url = "https://github.com/google/material-design-icons",
            summaryEn = "Variable symbol icon fonts, classic icon fonts, and static SVG icon assets.",
            summaryZh = "Material Symbols 可变图标字体、经典 Material Icons 字体与静态 SVG 资产。",
        ),
        OpenSourceDependency(
            id = "google-fonts-catalog",
            name = "Google Fonts & Noto Typefaces",
            artifact = "google/fonts",
            version = "Live Catalog",
            copyright = "Copyright © Google LLC and respective font designers & foundries",
            licenseSpdx = SPDX_OFL_1_1,
            url = "https://github.com/google/fonts",
            summaryEn = "Open-source font catalog and Noto families (individual fonts are licensed under SIL OFL 1.1, Apache 2.0, or UFL 1.0).",
            summaryZh = "开源字体目录与 Noto 多语言字体（各字体分别采用 SIL OFL 1.1、Apache 2.0 或 UFL 1.0 许可）。",
        ),
    )

    fun licenseBySpdx(spdxId: String): LicenseFullText =
        licenses.firstOrNull { it.spdxId.equals(spdxId, ignoreCase = true) } ?: licenses.first()

    fun filterDependencies(query: String, isChinese: Boolean): List<OpenSourceDependency> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return dependencies
        return dependencies.filter { dep ->
            dep.name.lowercase().contains(q) ||
                dep.artifact.lowercase().contains(q) ||
                dep.copyright.lowercase().contains(q) ||
                dep.licenseSpdx.lowercase().contains(q) ||
                dep.summary(isChinese).lowercase().contains(q)
        }
    }

    private const val APACHE_2_0_TEXT = """Apache License
Version 2.0, January 2004
http://www.apache.org/licenses/

TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION

1. Definitions.

"License" shall mean the terms and conditions for use, reproduction, and distribution as defined by Sections 1 through 9 of this document.

"Licensor" shall mean the copyright owner or entity authorized by the copyright owner that is granting the License.

"Legal Entity" shall mean the union of the acting entity and all other entities that control, are controlled by, or are under common control with that entity. For the purposes of this definition, "control" means (i) the power, direct or indirect, to cause the direction or management of such entity, whether by contract or otherwise, or (ii) ownership of fifty percent (50%) or more of the outstanding shares, or (iii) beneficial ownership of such entity.

"You" (or "Your") shall mean an individual or Legal Entity exercising permissions granted by this License.

"Source" form shall mean the preferred form for making modifications, including but not limited to software source code, documentation source, and configuration files.

"Object" form shall mean any form resulting from mechanical transformation or translation of a Source form, including but not limited to compiled object code, generated documentation, and conversions to other media types.

"Work" shall mean the work of authorship, whether in Source or Object form, made available under the License, as indicated by a copyright notice that is included in or attached to the work.

"Derivative Works" shall mean any work, whether in Source or Object form, that is based on (or derived from) the Work and for which the editorial revisions, annotations, elaborations, or other modifications represent, as a whole, an original work of authorship.

"Contribution" shall mean any work of authorship, including the original version of the Work and any modifications or additions to that Work or Derivative Works thereof, that is intentionally submitted to Licensor for inclusion in the Work by the copyright owner or by an individual or Legal Entity authorized to submit on behalf of the copyright owner.

"Contributor" shall mean Licensor and any individual or Legal Entity on behalf of whom a Contribution has been received by Licensor and subsequently incorporated within the Work.

2. Grant of Copyright License. Subject to the terms and conditions of this License, each Contributor hereby grants to You a perpetual, worldwide, non-exclusive, no-charge, royalty-free, irrevocable copyright license to reproduce, prepare Derivative Works of, publicly display, publicly perform, sublicense, and distribute the Work and such Derivative Works in Source or Object form.

3. Grant of Patent License. Subject to the terms and conditions of this License, each Contributor hereby grants to You a perpetual, worldwide, non-exclusive, no-charge, royalty-free, irrevocable (except as stated in this section) patent license to make, have made, use, offer to sell, sell, import, and otherwise transfer the Work, where such license applies only to those patent claims licensable by such Contributor that are necessarily infringed by their Contribution(s) alone or by combination of their Contribution(s) with the Work to which such Contribution(s) was submitted.

4. Redistribution. You may reproduce and distribute copies of the Work or Derivative Works thereof in any medium, with or without modifications, and in Source or Object form, provided that You meet the following conditions:
(a) You must give any other recipients of the Work or Derivative Works a copy of this License; and
(b) You must cause any modified files to carry prominent notices stating that You changed the files; and
(c) You must retain, in the Source form of any Derivative Works that You distribute, all copyright, patent, trademark, and attribution notices from the Source form of the Work, excluding those notices that do not pertain to any part of the Derivative Works; and
(d) If the Work includes a "NOTICE" text file as part of its distribution, then any Derivative Works that You distribute must include a readable copy of the attribution notices contained within such NOTICE file.

5. Submission of Contributions. Unless You explicitly state otherwise, any Contribution intentionally submitted for inclusion in the Work by You to the Licensor shall be under the terms and conditions of this License, without any additional terms or conditions.

6. Trademarks. This License does not grant permission to use the trade names, trademarks, service marks, or product names of the Licensor, except as required for reasonable and customary use in describing the origin of the Work and reproducing the content of the NOTICE file.

7. Disclaimer of Warranty. Unless required by applicable law or agreed to in writing, Licensor provides the Work (and each Contributor provides its Contributions) on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied, including, without limitation, any warranties or conditions of TITLE, NON-INFRINGEMENT, MERCHANTABILITY, or FITNESS FOR A PARTICULAR PURPOSE.

8. Limitation of Liability. In no event and under no legal theory, whether in tort (including negligence), contract, or otherwise, unless required by applicable law (such as deliberate and grossly negligent acts) or agreed to in writing, shall any Contributor be liable to You for damages, including any direct, indirect, special, incidental, or consequential damages of any character arising as a result of this License or out of the use or inability to use the Work.

9. Accepting Warranty or Additional Liability. While redistributing the Work or Derivative Works thereof, You may choose to offer, and charge a fee for, acceptance of support, warranty, indemnity, or other liability obligations and/or rights consistent with this License.

END OF TERMS AND CONDITIONS"""

    private const val SIL_OFL_1_1_TEXT = """SIL OPEN FONT LICENSE Version 1.1 - 26 February 2007

PREAMBLE
The goals of the Open Font License (OFL) are to stimulate worldwide development of collaborative font projects, to support the font creation efforts of academic and linguistic communities, and to provide a free and open framework in which fonts may be shared and improved in partnership with others.

The OFL allows the licensed fonts to be used, studied, modified and redistributed freely as long as they are not sold by themselves. The fonts, including any derivative works, can be bundled, embedded, redistributed and/or sold with any software provided that any reserved names are not used by derivative works. The fonts and derivatives, however, cannot be released under any other type of license.

PERMISSION & CONDITIONS
Permission is hereby granted, free of charge, to any person obtaining a copy of the Font Software, to use, study, copy, merge, embed, modify, redistribute, and sell modified and unmodified copies of the Font Software, subject to the following conditions:

1) Neither the Font Software nor any of its individual components, in Original or Modified Versions, may be sold by itself.

2) Original or Modified Versions of the Font Software may be bundled, redistributed and/or sold with any software, provided that each copy contains the above copyright notice and this license.

3) No Modified Version of the Font Software may use the Reserved Font Name(s) unless explicit written permission is granted by the corresponding Copyright Holder.

4) The name(s) of the Copyright Holder(s) or the Author(s) of the Font Software shall not be used to promote, endorse or advertise any Modified Version, except to acknowledge the contribution(s) of the Copyright Holder(s) and the Author(s) or with their explicit written permission.

5) The Font Software, modified or unmodified, in part or in whole, must be distributed entirely under this license, and must not be distributed under any other license.

TERMINATION
This license becomes null and void if any of the above conditions are not met.

DISCLAIMER
THE FONT SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO ANY WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT OF COPYRIGHT, PATENT, TRADEMARK, OR OTHER RIGHT."""
}

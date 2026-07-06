package com.xenfroz.books

import com.tngtech.archunit.core.domain.JavaClasses
import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.core.importer.ImportOption
import com.tngtech.archunit.library.Architectures.layeredArchitecture
import io.kotest.core.spec.style.FunSpec

private const val BASE_PACKAGE = "com.xenfroz.books"

class HexagonalArchitectureTest : FunSpec({

    test("it should respect the hexagonal architecture concept") {
        val importedClasses: JavaClasses = ClassFileImporter()
            .withImportOption(ImportOption.DoNotIncludeTests())
            .importPackages(BASE_PACKAGE)

        val rule = layeredArchitecture().consideringAllDependencies()
            .layer("domain").definedBy("$BASE_PACKAGE.domain..")
            .layer("application").definedBy("$BASE_PACKAGE.infrastructure.application..")
            .layer("driving").definedBy("$BASE_PACKAGE.infrastructure.driving..")
            .layer("driven").definedBy("$BASE_PACKAGE.infrastructure.driven..")
            .layer("Standard API").definedBy("java..", "kotlin..", "kotlinx..", "org.jetbrains.annotations..")
            .withOptionalLayers(true)
            .whereLayer("domain").mayOnlyAccessLayers("Standard API")
            .whereLayer("driving").mayNotBeAccessedByAnyLayer()
            .whereLayer("driven").mayNotBeAccessedByAnyLayer()
            .whereLayer("application").mayNotBeAccessedByAnyLayer()

        rule.check(importedClasses)
    }
})

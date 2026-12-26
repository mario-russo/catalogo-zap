package br.com.mariorusso.vendazap.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class HexagonalArchitectureTest {

    private static JavaClasses importedClasses;

    @BeforeAll
    static void setup() {
        importedClasses = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("br.com.mariorusso.vendazap");
    }

    @Test
    void domainShouldNotDependOnApplicationInfrastructureOrFrameworks() {
        noClasses()
                .that().resideInAPackage("..domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "..application..",
                        "..infrastructure..",
                        "io.quarkus..",
                        "jakarta..",
                        "org.hibernate..",
                        "tools.jackson..",
                        "com.fasterxml.jackson.."
                )
                .check(importedClasses);
    }

    @Test
    void applicationShouldNotDependOnInfrastructureOrFrameworks() {
        noClasses()
                .that().resideInAPackage("..application..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "..infrastructure..",
                        "io.quarkus..",
                        "jakarta..",
                        "org.hibernate..",
                        "tools.jackson..",
                        "com.fasterxml.jackson.."
                )
                .check(importedClasses);
    }
}

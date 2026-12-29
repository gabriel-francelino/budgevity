package com.budgevity.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import java.util.List;
import org.springframework.modulith.core.ApplicationModules;

/**
 * The single definition of every boundary rule. The real code and the violating fixtures go through
 * these methods, which differ only in the root package and in what gets imported.
 */
final class BoundaryRules {

    private BoundaryRules() {}

    /** Modules are the direct sub-packages of the root package (SKEL-05, SKEL-06, SKEL-07). */
    static ApplicationModules modules(String rootPackage, ImportOption importOption) {
        return ApplicationModules.of(rootPackage, importOption);
    }

    static JavaClasses classes(String rootPackage, ImportOption importOption) {
        return new ClassFileImporter().withImportOption(importOption).importPackages(rootPackage);
    }

    /** SKEL-08. A module may have no domain type yet, hence the empty "should" is accepted. */
    static ArchRule domainIsFreeOfSpringAndJpa(String rootPackage) {
        return noClasses()
                .that()
                .resideInAPackage(rootPackage + ".*.domain..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage("org.springframework..", "jakarta.persistence..", "org.hibernate..")
                .allowEmptyShould(true);
    }

    /** SKEL-09. */
    static List<ArchRule> layersPointInwards(String rootPackage) {
        String application = rootPackage + ".*.application..";
        String infrastructure = rootPackage + ".*.infrastructure..";
        return List.of(
                noClasses()
                        .that()
                        .resideInAPackage(rootPackage + ".*.domain..")
                        .should()
                        .dependOnClassesThat()
                        .resideInAnyPackage(application, infrastructure)
                        .allowEmptyShould(true),
                noClasses()
                        .that()
                        .resideInAPackage(application)
                        .should()
                        .dependOnClassesThat()
                        .resideInAPackage(infrastructure)
                        .allowEmptyShould(true));
    }
}

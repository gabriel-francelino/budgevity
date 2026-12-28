package com.budgevity.architecture;

import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ImportOption;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.ApplicationModule;
import org.springframework.modulith.core.ApplicationModules;

/** The boundary rules applied to the production code. */
class ModuleBoundaryTests {

    private static final String ROOT = "com.budgevity";
    private static final ImportOption PRODUCTION_ONLY = new ImportOption.DoNotIncludeTests();

    @Test
    @DisplayName("SKEL-04 the four modules exist, each with domain, application and infrastructure")
    void fourModulesWithThreeLayers() {
        assertThat(moduleNames(productionModules()))
                .containsExactlyInAnyOrder("identity", "transactions", "budgeting", "assistant");

        for (String module : moduleNames(productionModules())) {
            for (String layer : new String[] {"domain", "application", "infrastructure"}) {
                assertThat(Path.of("src/main/java/com/budgevity", module, layer, "package-info.java"))
                        .isRegularFile();
            }
        }
    }

    @Test
    @DisplayName("SKEL-06 each module declares only the dependencies that AD-006 allows")
    void declaredDependenciesFollowAd006() {
        assertThat(declaredDependencies(ROOT, productionModules()))
                .isEqualTo(Map.of(
                        "identity", Set.of(),
                        "transactions", Set.of("identity"),
                        "budgeting", Set.of("transactions", "identity"),
                        "assistant", Set.of("transactions", "budgeting", "identity")));
    }

    @Test
    @DisplayName("SKEL-05 SKEL-06 SKEL-07 the production modules keep their boundaries")
    void productionModulesKeepTheirBoundaries() {
        productionModules().detectViolations().throwIfPresent();
    }

    @Test
    @DisplayName("SKEL-08 no production domain depends on Spring or JPA")
    void productionDomainIsFreeOfSpringAndJpa() {
        BoundaryRules.domainIsFreeOfSpringAndJpa(ROOT).check(productionClasses());
    }

    @Test
    @DisplayName("SKEL-09 production layers depend only inwards")
    void productionLayersPointInwards() {
        JavaClasses classes = productionClasses();

        BoundaryRules.layersPointInwards(ROOT).forEach(rule -> rule.check(classes));
    }

    static Set<String> moduleNames(ApplicationModules modules) {
        return modules.stream()
                .map(module -> module.getIdentifier().toString())
                .collect(Collectors.toSet());
    }

    /** What the {@code package-info} of each detected module declares. */
    static Map<String, Set<String>> declaredDependencies(String rootPackage, ApplicationModules modules) {
        return moduleNames(modules).stream()
                .collect(Collectors.toMap(Function.identity(), name -> {
                    ApplicationModule declaration = packageInfo(rootPackage + "." + name)
                            .getAnnotation(ApplicationModule.class);
                    return Arrays.stream(declaration.allowedDependencies()).collect(Collectors.toSet());
                }));
    }

    private static Class<?> packageInfo(String packageName) {
        try {
            return Class.forName(packageName + ".package-info");
        } catch (ClassNotFoundException e) {
            throw new AssertionError("No @ApplicationModule package-info in " + packageName, e);
        }
    }

    private static ApplicationModules productionModules() {
        return BoundaryRules.modules(ROOT, PRODUCTION_ONLY);
    }

    private static JavaClasses productionClasses() {
        JavaClasses classes = BoundaryRules.classes(ROOT, PRODUCTION_ONLY);
        // Guards against a rule that passes only because nothing was imported.
        assertThat(classes.stream().map(JavaClass::getName))
                .contains(
                        "com.budgevity.BudgevityApplication",
                        "com.budgevity.identity.package-info",
                        "com.budgevity.transactions.package-info",
                        "com.budgevity.budgeting.package-info",
                        "com.budgevity.assistant.package-info")
                .noneMatch(name -> name.endsWith("Tests"));
        return classes;
    }
}

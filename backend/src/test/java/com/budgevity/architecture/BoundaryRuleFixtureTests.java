package com.budgevity.architecture;

import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

/**
 * Each rule of {@link BoundaryRules} rejecting a deliberate violation. The fixtures live in the test
 * sources, in {@code boundaryfixtures}, outside the root package of the application.
 */
class BoundaryRuleFixtureTests {

    private static final ImportOption FIXTURES = new ImportOption.OnlyIncludeTests();

    @Test
    @DisplayName("SKEL-05 SKEL-10 using an internal type of another module is rejected")
    void rejectsInternalTypeOfAnotherModule() {
        assertThat(violations("boundaryfixtures.internaltype"))
                .singleElement()
                .asString()
                .contains("Module 'budgeting' depends on non-exposed type", "Expense");
    }

    @Test
    @DisplayName("SKEL-06 SKEL-10 a dependency that AD-006 does not allow is rejected")
    void rejectsForbiddenDependency() {
        String root = "boundaryfixtures.forbiddendependency";

        // The fixture stands for the real architecture only while both declare the same.
        assertThat(ModuleBoundaryTests.declaredDependencies(root, modules(root)))
                .isEqualTo(ModuleBoundaryTests.declaredDependencies(
                        "com.budgevity",
                        BoundaryRules.modules("com.budgevity", new ImportOption.DoNotIncludeTests())));

        String report = String.join("\n", violations(root));
        assertThat(report)
                .contains(
                        "Module 'identity' depends on module 'transactions'",
                        "Module 'transactions' depends on module 'budgeting'",
                        "Module 'budgeting' depends on module 'assistant'")
                .doesNotContain("Cycle detected", "non-exposed");
    }

    @Test
    @DisplayName("SKEL-07 SKEL-10 a cycle between modules is rejected")
    void rejectsCycle() {
        assertThat(violations("boundaryfixtures.cycle"))
                .singleElement()
                .asString()
                .contains("Cycle detected", "transactions", "budgeting");
    }

    @Test
    @DisplayName("SKEL-08 SKEL-10 Spring or JPA in a domain is rejected")
    void rejectsFrameworkInDomain() {
        String root = "boundaryfixtures.framework";

        assertThat(report(BoundaryRules.domainIsFreeOfSpringAndJpa(root), fixtureClasses(root)))
                .contains("SpringInDomain", "JpaInDomain")
                .doesNotContain("PlainDomainType", "SpringAdapter");
    }

    @Test
    @DisplayName("SKEL-09 SKEL-10 a layer depending outwards is rejected")
    void rejectsOutwardLayerDependency() {
        String root = "boundaryfixtures.layers";
        JavaClasses classes = fixtureClasses(root);

        String report = BoundaryRules.layersPointInwards(root).stream()
                .map(rule -> report(rule, classes))
                .collect(Collectors.joining("\n"));

        assertThat(report)
                .contains(
                        "DomainUsingApplication.used",
                        "DomainUsingInfrastructure.used",
                        "ApplicationUsingInfrastructure.used")
                .doesNotContain("UseCase.used", "Adapter.used");
    }

    private static ApplicationModules modules(String root) {
        return BoundaryRules.modules(root, FIXTURES);
    }

    private static List<String> violations(String root) {
        return modules(root).detectViolations().getMessages();
    }

    private static JavaClasses fixtureClasses(String root) {
        return BoundaryRules.classes(root, FIXTURES);
    }

    private static String report(ArchRule rule, JavaClasses classes) {
        var result = rule.evaluate(classes);
        assertThat(result.hasViolation()).as(rule.getDescription()).isTrue();
        return result.getFailureReport().toString();
    }
}

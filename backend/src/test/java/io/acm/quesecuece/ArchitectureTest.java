package io.acm.quesecuece;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import jakarta.persistence.Entity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.repository.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Structure inside each module; {@link ModularityTest} covers the boundaries between modules. */
@DisplayName("Architecture Tests")
class ArchitectureTest {

    private static final String MODULE = "io.acm.quesecuece.*";
    private static final String DOMAIN = MODULE + ".domain..";
    private static final String APPLICATION = MODULE + ".application..";
    private static final String INFRA = MODULE + ".infra..";
    private static final String CONFIG = MODULE + ".config..";
    private static final String SHARED = "io.acm.quesecuece.shared";

    private static final JavaClasses CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackagesOf(QuesecueceApplication.class);

    @Test
    void tryCheckDomain_whenModulesAreAnalyzed_thenItUsesNoOtherLayer() {

        check(noClasses()
                .that()
                .resideInAPackage(DOMAIN)
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(APPLICATION, INFRA, CONFIG));
    }

    @Test
    void tryCheckApplication_whenModulesAreAnalyzed_thenItUsesNoInfrastructure() {

        check(noClasses()
                .that()
                .resideInAPackage(APPLICATION)
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(INFRA, CONFIG));
    }

    @Test
    void tryCheckInboundAdapters_whenModulesAreAnalyzed_thenTheyUseNoRepositoryNorEntity() {

        check(noClasses()
                .that()
                .resideInAPackage(MODULE + ".infra.inbound..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(MODULE + ".domain.repositories..", MODULE + ".domain.entities.."));
    }

    @Test
    void tryCheckControllers_whenModulesAreAnalyzed_thenTheyResideInTheirPackage() {

        check(classes()
                .that()
                .areAnnotatedWith(RestController.class)
                .should()
                .resideInAPackage(MODULE + ".infra.inbound.rest.controllers.."));
    }

    @Test
    void tryCheckEntities_whenModulesAreAnalyzed_thenTheyResideInTheirPackage() {

        check(classes().that().areAnnotatedWith(Entity.class).should().resideInAPackage(MODULE + ".domain.entities.."));
    }

    @Test
    void tryCheckRepositories_whenModulesAreAnalyzed_thenTheyResideInTheirPackage() {

        check(classes()
                .that()
                .areAssignableTo(Repository.class)
                .should()
                .resideInAPackage(MODULE + ".domain.repositories.."));
    }

    @Test
    void tryCheckExceptions_whenModulesAreAnalyzed_thenTheyResideInShared() {

        check(classes().that().areAssignableTo(Exception.class).should().resideInAPackage(SHARED + ".exceptions"));
    }

    @Test
    void tryCheckErrorHandlers_whenModulesAreAnalyzed_thenTheyResideInShared() {

        check(classes()
                .that()
                .areAnnotatedWith(RestControllerAdvice.class)
                .should()
                .resideInAPackage(SHARED + ".infra.inbound.rest"));
    }

    @Test
    void tryCheckTransactions_whenModulesAreAnalyzed_thenTheyStartInApplication() {

        check(noClasses().that().resideOutsideOfPackage(APPLICATION).should().beAnnotatedWith(Transactional.class));
        check(noMethods()
                .that()
                .areDeclaredInClassesThat()
                .resideOutsideOfPackage(APPLICATION)
                .should()
                .beAnnotatedWith(Transactional.class));
    }

    /** A rule can have nothing to check until the first module that needs it exists. */
    private static void check(ArchRule rule) {

        rule.allowEmptyShould(true).check(CLASSES);
    }
}

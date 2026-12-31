package io.acm.quesecuece;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;
import static com.tngtech.archunit.library.GeneralCodingRules.NO_CLASSES_SHOULD_USE_FIELD_INJECTION;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import jakarta.persistence.Entity;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.data.repository.Repository;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Structure inside each module; {@link ModularityTest} covers the boundaries between modules. */
@DisplayName("Architecture Tests")
class ArchitectureTest {

    private static final String MODULE = "io.acm.quesecuece.*";
    private static final String DOMAIN = MODULE + ".domain..";
    private static final String APPLICATION = MODULE + ".application..";
    private static final String USE_CASES = MODULE + ".application.usecase..";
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
    void tryCheckInboundAdapters_whenModulesAreAnalyzed_thenTheyOnlyDelegateToUseCases() {

        check(noClasses()
                .that()
                .resideInAPackage(MODULE + ".infra.inbound..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                        MODULE + ".domain.repositories..",
                        MODULE + ".domain.entities..",
                        MODULE + ".application.services..")
                .because("they translate the input and delegate to one use case"));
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

    @Test
    void tryCheckUseCases_whenModulesAreAnalyzed_thenExecuteIsTheirOnlyPublicMethod() {

        check(classes()
                .that()
                .resideInAPackage(USE_CASES)
                .and()
                .areTopLevelClasses()
                .should(haveExecuteAsOnlyPublicMethod()));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "application.usecase, Usecase",
        "application.inputs, Cmd|Query",
        "application.mappers, Mapper",
        "application.services, Service",
        "domain.entities, Entity|Document",
        "domain.repositories, Repository",
        "domain.exceptions, ErrorCode",
        "infra.inbound.rest.controllers, Controller|ControllerDoc",
        "infra.inbound.rest.dtos, Request|Response",
        "infra.inbound.rest.mappers, ApiMapper",
        "infra.inbound.events, Listener",
    })
    void tryCheckNames_whenModulesAreAnalyzed_thenTheyMatchTheirFolder(String folder, String suffixes) {

        check(classes()
                .that()
                .resideInAPackage(MODULE + "." + folder + "..")
                .and()
                .areTopLevelClasses()
                .should()
                .haveNameMatching(".*(" + suffixes + ")"));
    }

    @Test
    void tryCheckInjection_whenModulesAreAnalyzed_thenTheyUseTheConstructor() {

        check(NO_CLASSES_SHOULD_USE_FIELD_INJECTION);
    }

    @Test
    void tryCheckEndpoints_whenModulesAreAnalyzed_thenTheyDeclareTheirStatus() {

        check(methods()
                .that()
                .areMetaAnnotatedWith(RequestMapping.class)
                .should()
                .beAnnotatedWith(ResponseStatus.class)
                .orShould()
                .haveRawReturnType(ResponseEntity.class)
                .because("springdoc drops the success response of an endpoint that only documents its errors"));
    }

    @Test
    void tryCheckEntities_whenModulesAreAnalyzed_thenLombokGeneratesNoEqualsNorToString() {

        check(noMethods()
                .that()
                .areDeclaredInClassesThat()
                .areAnnotatedWith(Entity.class)
                .should()
                .haveName("toString")
                .orShould()
                .haveName("canEqual")
                .because("@Data, @EqualsAndHashCode and @ToString use every field, relationships included"));
    }

    /** A rule can have nothing to check until the first module that needs it exists. */
    private static void check(ArchRule rule) {

        rule.allowEmptyShould(true).check(CLASSES);
    }

    private static ArchCondition<JavaClass> haveExecuteAsOnlyPublicMethod() {

        return new ArchCondition<>("have execute as their only public method") {

            @Override
            public void check(JavaClass useCase, ConditionEvents events) {

                List<String> publicMethods = useCase.getMethods().stream()
                        .filter(method -> method.getModifiers().contains(JavaModifier.PUBLIC))
                        .filter(method -> !method.getModifiers().contains(JavaModifier.SYNTHETIC))
                        .map(JavaMethod::getName)
                        .toList();
                events.add(new SimpleConditionEvent(
                        useCase,
                        publicMethods.equals(List.of("execute")),
                        useCase.getName() + " has these public methods: " + publicMethods));
            }
        };
    }
}

package gov.mcit.otp.arch;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import gov.mcit.otp.support.Verifies;

/**
 * NFR-MNT-001: hexagonal boundaries. Domain and shared-kernel packages know nothing about adapters, Spring,
 * persistence or HTTP. The "domain" package does not exist yet in P0, so its rules allow an empty subject.
 */
@Verifies("NFR-MNT-001")
@AnalyzeClasses(packages = "gov.mcit.otp", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    private static final String[] FRAMEWORK = {
            "org.springframework..", "jakarta.servlet..", "jakarta.persistence..", "org.hibernate..", "ch.qos.logback.."};

    @ArchTest
    static final ArchRule domain_does_not_depend_on_adapters = noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAPackage("..adapter..")
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule domain_is_framework_free = noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage(FRAMEWORK)
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule shared_kernel_does_not_depend_on_adapters = noClasses()
            .that().resideInAPackage("..common..")
            .should().dependOnClassesThat().resideInAPackage("..adapter..");

    @ArchTest
    static final ArchRule shared_kernel_is_framework_free = noClasses()
            .that().resideInAPackage("..common..")
            .should().dependOnClassesThat().resideInAnyPackage(FRAMEWORK);
}

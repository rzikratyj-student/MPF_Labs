package sumdu.edu.ua.persistence;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class PersistenceArchitectureTest {

    private final JavaClasses imported = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("sumdu.edu.ua");

    @Test
    void repositoriesLiveOnlyInPersistence() {
        classes().that().haveSimpleNameEndingWith("Repository")
                .or().haveSimpleNameEndingWith("Dao")
                .should().resideInAPackage("..persistence..")
                .check(imported);
    }

    @Test
    void repositoriesImplementCorePorts() {
        classes().that().haveSimpleNameStartingWith("Jdbc").and().haveSimpleNameEndingWith("Repository")
                .should().implement(sumdu.edu.ua.core.port.CatalogRepositoryPort.class)
                .orShould().implement(sumdu.edu.ua.core.port.CommentRepositoryPort.class)
                .check(imported);
    }

    @Test
    void persistenceDoesNotUseServletApi() {
        noClasses().that().resideInAPackage("..persistence..")
                .should().dependOnClassesThat().resideInAPackage("jakarta.servlet..")
                .check(imported);
    }
}

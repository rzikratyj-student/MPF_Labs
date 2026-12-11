package sumdu.edu.ua.persistence;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import jakarta.persistence.Entity;
import org.junit.jupiter.api.Test;
import org.springframework.data.repository.Repository;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class PersistenceArchitectureTest {

    private final JavaClasses imported = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("sumdu.edu.ua");

    @Test
    void springDataRepositoriesLiveOnlyInPersistence() {
        classes().that().areAssignableTo(Repository.class)
                .should().resideInAPackage("..persistence.repository..")
                .check(imported);
    }

    @Test
    void entitiesLiveOnlyInPersistence() {
        classes().that().areAnnotatedWith(Entity.class)
                .should().resideInAPackage("..persistence.entity..")
                .check(imported);
    }

    @Test
    void adaptersImplementCorePorts() {
        classes().that().haveSimpleNameEndingWith("Adapter")
                .should().implement(sumdu.edu.ua.core.port.CatalogRepositoryPort.class)
                .orShould().implement(sumdu.edu.ua.core.port.CommentRepositoryPort.class)
                .orShould().implement(sumdu.edu.ua.core.port.UserRepositoryPort.class)
                .check(imported);
    }

    @Test
    void noPlainJdbc() {
        noClasses().that().resideInAPackage("sumdu.edu.ua..")
                .should().dependOnClassesThat().resideInAPackage("java.sql..")
                .check(imported);
    }

    @Test
    void persistenceDoesNotUseServletApi() {
        noClasses().that().resideInAPackage("..persistence..")
                .should().dependOnClassesThat().resideInAPackage("jakarta.servlet..")
                .check(imported);
    }
}

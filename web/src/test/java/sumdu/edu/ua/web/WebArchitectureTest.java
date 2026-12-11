package sumdu.edu.ua.web;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import jakarta.servlet.Filter;
import jakarta.servlet.http.HttpServlet;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class WebArchitectureTest {

    private final JavaClasses imported = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("sumdu.edu.ua");

    @Test
    void webDoesNotDependOnPersistence() {
        noClasses().that().resideInAPackage("..web..")
                .should().dependOnClassesThat().resideInAPackage("..persistence..")
                .check(imported);
    }

    @Test
    void servletsLiveOnlyInWeb() {
        classes().that().areAssignableTo(HttpServlet.class)
                .or().haveSimpleNameEndingWith("Servlet")
                .should().resideInAPackage("..web.http..")
                .check(imported);
    }

    @Test
    void filtersLiveOnlyInWeb() {
        classes().that().implement(Filter.class)
                .should().resideInAPackage("..web..")
                .check(imported);
    }

    @Test
    void webDoesNotUseJdbc() {
        noClasses().that().resideInAPackage("..web..")
                .should().dependOnClassesThat().resideInAPackage("java.sql..")
                .check(imported);
    }
}

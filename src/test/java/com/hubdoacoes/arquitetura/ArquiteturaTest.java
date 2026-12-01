package com.hubdoacoes.arquitetura;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class ArquiteturaTest {

    private static JavaClasses classes;

    @BeforeAll
    static void importar() {
        classes = new ClassFileImporter()
                .withImportOption(new ImportOption.DoNotIncludeTests())
                .importPackages("com.hubdoacoes");
    }

    @Test
    void entityNaoDependeDeControllerNemService() {
        noClasses().that().resideInAPackage("..domain.entity..")
                .should().dependOnClassesThat().resideInAnyPackage("..controller..", "..service..")
                .check(classes);
    }

    @Test
    void controllerNaoDependeDeRepository() {
        noClasses().that().resideInAPackage("..controller..")
                .should().dependOnClassesThat().resideInAPackage("..repository..")
                .check(classes);
    }

    @Test
    void cadastroNaoDependeDeOutrosModulos() {
        noClasses().that().resideInAPackage("com.hubdoacoes.cadastro..")
                .should().dependOnClassesThat().resideInAnyPackage("com.hubdoacoes.necessidade..", "com.hubdoacoes.campanha..")
                .check(classes);
    }

    @Test
    void necessidadeNaoDependeDeCampanha() {
        noClasses().that().resideInAPackage("com.hubdoacoes.necessidade..")
                .should().dependOnClassesThat().resideInAPackage("com.hubdoacoes.campanha..")
                .check(classes);
    }

    @Test
    void necessidadeSoUsaInterfacePublicaDeCadastro() {
        noClasses().that().resideInAPackage("com.hubdoacoes.necessidade..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "com.hubdoacoes.cadastro.controller..", "com.hubdoacoes.cadastro.domain..",
                        "com.hubdoacoes.cadastro.repository..", "com.hubdoacoes.cadastro.service..")
                .check(classes);
    }

    @Test
    void campanhaSoUsaInterfacePublicaDosOutrosModulos() {
        noClasses().that().resideInAPackage("com.hubdoacoes.campanha..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "com.hubdoacoes.cadastro.controller..", "com.hubdoacoes.cadastro.domain..",
                        "com.hubdoacoes.cadastro.repository..", "com.hubdoacoes.cadastro.service..",
                        "com.hubdoacoes.necessidade.controller..", "com.hubdoacoes.necessidade.domain..",
                        "com.hubdoacoes.necessidade.repository..", "com.hubdoacoes.necessidade.service..")
                .check(classes);
    }

    @Test
    void sharedNaoDependeDeModulos() {
        noClasses().that().resideInAPackage("com.hubdoacoes.shared..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "com.hubdoacoes.cadastro..", "com.hubdoacoes.necessidade..", "com.hubdoacoes.campanha..")
                .check(classes);
    }
}

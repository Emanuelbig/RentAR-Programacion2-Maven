package com.rentar.seguridad;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

// La app seguridad no conoce a la plataforma (oficinas, vehiculos, personas, reservas).
// La plataforma si puede usar seguridad. Lo comprueba este test, no solo la convencion.
// Lo unico compartido es com.rentar.excepcion, que convierte errores en respuestas HTTP.
@AnalyzeClasses(packages = "com.rentar", importOptions = ImportOption.DoNotIncludeTests.class)
class ArquitecturaTest {

    @ArchTest
    static final ArchRule seguridadNoDependeDeLaPlataforma = noClasses()
            .that().resideInAPackage("com.rentar.seguridad..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "com.rentar.configuracion..", "com.rentar.controlador..", "com.rentar.dto..",
                    "com.rentar.modelo..", "com.rentar.repositorio..", "com.rentar.servicio..");
}

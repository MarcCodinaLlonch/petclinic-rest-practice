1. **Resum dels canvis**:
   - S'ha afegit el plugin `pitest-maven` al `pom.xml` per a proves de mutació (Fase 10) amb objectius específics sobre `UserServiceImpl`, `Owner`, `CallMonitoringAspect` i `BindingErrorsResponse`.
   - S'han endurit els llindars de cobertura de codi (JaCoCo) al `pom.xml`, elevant el mínim de línies de 0.20 a 0.90 i de branques de 0.10 a 0.80.
   - S'han creat nombrosos fitxers de tests unitaris i d'integració nous: `OwnerMapperTests`, `PetMapperTests`, `VetAndSpecialtyMapperTests`, `VisitPetTypeUserMapperTests`, `OwnerModelTests`, `BindingErrorsResponseTests`, diversos tests de controladors REST (`OwnerRestControllerTests`, `PetRestControllerTests`, `PetTypeRestControllerTests`, `SpecialtyRestControllerTests`, `UserRestControllerTests`, `VetRestControllerTests`, `VisitRestControllerTests`), `UserServiceImplTests`, i ampliacions a `AbstractClinicServiceTests`.
   - S'ha refactoritzat `CallMonitoringAspectTests` per utilitzar espera activa (`Thread.onSpinWait()`) en lloc de `Thread.sleep(millis)` per simular durades de crides.

2. **Funcionalitats afectades**:
   - **Endpoints REST**: Endpoints de gestió de Propietaris (`OwnerRestController`), Mascotes (`PetRestController`), Tipus de mascotes (`PetTypeRestController`), Especialitats (`SpecialtyRestController`), Usuaris (`UserRestController`), Veterinaris (`VetRestController`), i Visites (`VisitRestController`).
   - **Mappers d'Entitats/DTOs**: Conversions entre entitats del domini (`Owner`, `Pet`, `Vet`, etc.) i els seus DTOs corresponents.
   - **Lògica de Negoci i Serveis**: `UserServiceImpl` i `ClinicServiceImpl` (a través de `AbstractClinicServiceTests`).
   - **Aspectes transversals**: `CallMonitoringAspect` per al monitoratge de temps d'execució de mètodes.

3. **Risc de regressió**:
   - **1. Repositoris JPA / Spring Data JPA (consultes amb JPQL concatenat)**: Riscos elevats degut a la construcció dinàmica de consultes JPQL mitjançant concatenació de cadenes sense paràmetres lligats (p.ex., `JpaPetTypeRepositoryImpl`, `JpaPetRepositoryImpl`, etc.).
   - **2. Gestió de Seguretat i Autenticació**: Configuració de seguretat bàsica (`BasicAuthenticationConfig`) i desactivació (`DisableSecurityConfig`), on qualsevol canvi en la capa web o controladors pot exposar endpoints sense protecció adequada si no s'apliquen correctament les anotacions `@PreAuthorize`.
   - **3. Validació i Gestió d'Errors**: Modificacions a `BindingErrorsResponse` i controladors afecten la serialització i format de les respostes d'error davant de dades invàlides.

4. **Proves existents a re-executar**:
   - **Proves unitàries i de mapper** (`OwnerMapperTests`, `PetMapperTests`, etc.): Per verificar la correcta conversió de dades entre entitats i DTOs evitant pèrdues de informació o errors de tipus.
   - **Proves de controladors REST** (`OwnerRestControllerTests`, `PetRestControllerTests`, etc.): Per assegurar que els codis d'estat HTTP, payloads i rutes continuen responent segons l'especificació OpenAPI/Swagger.
   - **Proves de servei** (`AbstractClinicServiceTests`, `UserServiceImplTests`): Per validar la lògica de negoci i integritat transaccional amb diferents persistències (JDBC, JPA, Spring Data JPA).
   - **Proves de mutació (PIT)**: Per avaluar la robustesa del conjunt de proves davant de mutacions de codi introduïdes en els components clau.

5. **Proves noves recomanades**:
   - Proves d'integració end-to-end (E2E) amb Playwright sobre els fluxos crítics d'usuari (creació d'owners, assignació de mascotes i registre de visites).
   - Proves de càrrega i seguretat automatitzades (p.ex., Newman/Postman) per validar restriccions de rols i permisos d'accés als endpoints REST.
   - Proves de concurrència i resistència sobre el monitoratge de rendiment (`CallMonitoringAspect`).

6. **Prioritat**:
   | Prova nova recomanada | Prioritat | Justificació |
   | :--- | :--- | :--- |
   | Proves d'injekció JPQL / SQL per als mètodes amb paràmetres concatenats | Alta | Prevé vulnerabilitats d'injecció de codi i garanteix la integritat de les operacions d'eliminació i consulta. |
   | Proves E2E (Playwright) de fluxos crítics de negoci (Owner -> Pet -> Visit) | Alta | Assegura que la integració entre el frontend i els controladors REST refactoritzats funciona correctament. |
   | Proves de seguretat per mètode (`@PreAuthorize` / rols) | Mitjana | Valida que cap endpoint sensible quedi accessible per usuaris no autoritzats. |
   | Proves de rendiment per a `CallMonitoringAspect` sota càrrega | Baixa | Comprova l'eficiència del monitoratge amb espera activa en entorns concorreguts. |

7. **Seguretat de l'aplicació**:
   - **Risc 1**:
     - **Fitxer**: `src/main/java/org/springframework/samples/petclinic/security/BasicAuthenticationConfig.java`
     - **Descripció**: CSRF està desactivat globalment (`.csrf(AbstractHttpConfigurer::disable)`). Tot i ser una API REST stateless, pot suposar un risc si s'integra amb clients basats en navegadors web utilitzant cookies de sessió.
     - **Severitat**: Mitjana
     - **Recomanació**: Habilitar protecció CSRF o assegurar l'ús exclusiva de testimonis de tipus Bearer/JWT si s'empra autenticació basada en estat o sessions.
   - **Risc 2**:
     - **Fitxer**: Controladors REST diversos (p.ex., `OwnerRestController.java`, `PetRestController.java`, etc.)
     - **Descripció**: Ús massiu de `@CrossOrigin(exposedHeaders = "errors, content-type")` sense especificar un domini origen restrictiu (`origins = "*"` per defecte o implícit).
     - **Severitat**: Mitjana
     - **Recomanació**: Restringir els orígens permesos a dominis de confiança en lloc de permetre connexions creuades des de qualsevol origen.
   - **Risc 3**:
     - **Fitxer**: `src/main/java/org/springframework/samples/petclinic/repository/jpa/JpaPetTypeRepositoryImpl.java` (i altres fitxers `Jpa*RepositoryImpl` i `SpringData*RepositoryImpl`)
     - **Descripció**: Injecció JPQL/HQL per concatenació directa de variables numèriques o identificadors dins de consultes de tipus `DELETE FROM ... WHERE id=` o `SELECT ... WHERE type.id=`.
     - **Severitat**: Alta
     - **Recomanació**: Utilitzar paràmetres lligats (named parameters o positional parameters, p.ex., `:id` o `?1`) en lloc de concatenar cadenes directament a les consultes JPQL.

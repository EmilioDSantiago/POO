# Diagramas del Sistema de Biblioteca

Documentación técnica generada a partir del código fuente real en `src/library/`. Todos los diagramas están escritos en sintaxis Mermaid compatible con Lucidchart y reflejan literalmente las clases, métodos, excepciones y flujos implementados.

---

## Diagrama 1 — Flujo General del Sistema

Este diagrama describe el ciclo de vida completo de la aplicación Swing desde el arranque en `MainGUI`, la carga o inicialización de datos CSV mediante `DataRepository`, la actualización inicial de multas/estados en `FineService`, el inicio de sesión con hash SHA-256 en `AuthService`, y las operaciones disponibles en `UserFrame` y `LibrarianFrame` hasta la persistencia con `DataRepository.saveData()` o el cierre de sesión.

```mermaid
flowchart TD
    Start(["Inicio: MainGUI.main()"]) --> InitServices["Instanciar AuthService, LibraryCatalog, FineService, LoanService y DataRepository"]
    InitServices --> LoadData{"DataRepository.loadData(): Existen los 3 archivos CSV?"}

    LoadData -- "Si (true)" --> Loaded["Cargar usuarios, catalogo y prestamos desde data/*.csv"]
    LoadData -- "No (false)" --> DemoData["DataRepository.loadDemoData()"]
    DemoData --> SaveInit["DataRepository.saveData()"]
    SaveInit --> ProcessFines
    Loaded --> ProcessFines

    ProcessFines["FineService.processFines(loanService.obtainAllLoans())"] --> OpenLogin["Abrir LoginFrame"]

    OpenLogin --> InputCreds["Usuario ingresa User ID y Password"]
    InputCreds --> AuthCheck["AuthService.authenticateUser(id, password) con hash SHA-256"]
    AuthCheck --> ValidLogin{"Person != null?"}

    ValidLogin -- "No (invalido)" --> LoginError["Mostrar error en JOptionPane"]
    LoginError --> OpenLogin

    ValidLogin -- "Si" --> RoleCheck{"Tipo de instancia de Person"}

    RoleCheck -- "instanceof User" --> UserWin["Abrir UserFrame"]
    RoleCheck -- "instanceof Librarian" --> LibWin["Abrir LibrarianFrame"]

    subgraph UserActions ["Acciones en UserFrame"]
        UserWin --> UAction{"Seleccionar accion"}
        UAction -- "Search" --> USearch["LibraryCatalog.searchMaterials() y filtro Available only"]
        USearch --> URefreshOnly["UserFrame.refresh()"]

        UAction -- "My History" --> UHistory["LoanService.getActiveLoansByUser() y getReturnedHistoryByUser()"]

        UAction -- "Borrow Selected" --> UBorrow["LoanService.processLoan(user, material)"]
        UAction -- "Return Loan" --> UReturn["LoanService.processReturn(loan)"]
        UAction -- "Pay Debt" --> UPay["FineService.payDebt(user)"]

        UBorrow --> USave["DataRepository.saveData()"]
        UReturn --> USave
        UPay --> USave
        USave --> URefresh["UserFrame.refresh()"]

        UAction -- "Logout" --> ULogout["dispose() y volver a LoginFrame"]
    end

    subgraph LibActions ["Acciones en LibrarianFrame"]
        LibWin --> LAction{"Seleccionar accion"}
        LAction -- "Search" --> LSearch["LibraryCatalog.searchMaterials()"]
        LSearch --> LRefreshOnly["LibrarianFrame.refresh()"]

        LAction -- "Due Soon (24h)" --> LDue["LoanService.getUpcomingDueReport()"]
        LAction -- "All Loans" --> LAll["FineService.processFines() y LoanService.obtainAllLoans()"]

        LAction -- "Add Material" --> LAddMat["LibraryCatalog.registerMaterial(Book / EBook / Magazine)"]
        LAction -- "Delete Selected" --> LDelMat["LibraryCatalog.deleteMaterial(id)"]
        LAction -- "Add User" --> LAddUsr["AuthService.hashPassword() y AuthService.registerPerson(User / Librarian)"]

        LAddMat --> LSaveMat["DataRepository.saveData()"]
        LDelMat --> LSaveMat
        LSaveMat --> LRefresh["LibrarianFrame.refresh()"]

        LAddUsr --> LSaveUsr["DataRepository.saveData()"]

        LAction -- "Logout" --> LLogout["dispose() y volver a LoginFrame"]
    end

    ULogout --> OpenLogin
    LLogout --> OpenLogin
```

---

## Diagrama 2 — Flujo Detallado de Préstamo y Devolución

Este diagrama detalla las dos operaciones centrales de `LoanService`:
- **Rama A (`LoanService.processLoan`)**: secuencia exacta de validaciones (`hasDebt()`, `canBorrow()`, `isAvailable()`) y lanzamiento de las tres excepciones verificadas antes de crear el `Loan`, sincronizar inventario y guardar.
- **Rama B (`LoanService.processReturn`)**: cálculo de días de atraso mediante `ChronoUnit.DAYS.between()`, aplicación de multa diaria (`BigDecimal` de `10.00`) a través de `FineService.applyReturnFine()`, cierre del préstamo con `Loan.registerReturn()` y persistencia.

```mermaid
flowchart TD
    subgraph RamaA ["Rama A: Prestamo - LoanService.processLoan(user, material)"]
        AStart(["Inicio desde UserFrame.borrow()"]) --> ACheckDebt{"user.hasDebt()?"}

        ACheckDebt -- "Si" --> AExDebt["Lanzar PendingDebtException"]
        ACheckDebt -- "No" --> ACheckLimit{"!user.canBorrow()?"}

        ACheckLimit -- "Si" --> AExLimit["Lanzar LoanLimitExceededException"]
        ACheckLimit -- "No" --> ACheckAvail{"!material.isAvailable()?"}

        ACheckAvail -- "Si" --> AExAvail["Lanzar MaterialNotAvailableException"]
        ACheckAvail -- "No" --> ACreateLoan["Generar ID LN-UUID y crear Loan (ACTIVE, plazo 14 dias)"]

        ACreateLoan --> AUpdateState["material.setAvailable(false) y user.incrementLoan() (activeLoans++)"]
        AUpdateState --> AStore["loanRepo.addElement(id, loan)"]
        AStore --> ASave["DataRepository.saveData() y UserFrame.refresh()"]
        ASave --> AEnd(["Mostrar confirmacion con dueDate"])

        AExDebt --> AError["UserFrame.showError(e.getMessage())"]
        AExLimit --> AError
        AExAvail --> AError
    end

    subgraph RamaB ["Rama B: Devolucion - LoanService.processReturn(loan)"]
        BStart(["Inicio desde UserFrame.returnLoan()"]) --> BCheckRet{"loan.getStatus() == LoanStatus.RETURNED?"}

        BCheckRet -- "Si" --> BExRet["Lanzar IllegalArgumentException"]
        BCheckRet -- "No" --> BApplyFine["FineService.applyReturnFine(loan, LocalDate.now())"]

        BApplyFine --> BCalcDays["Loan.calculateOverdueDays() usa ChronoUnit.DAYS.between(dueDate, referenceDate)"]
        BCalcDays --> BIsLate{"overdueDays > 0?"}

        BIsLate -- "Si (con retraso)" --> BCalcFine["FineService.calculateFine(): BigDecimal 10.00 x overdueDays"]
        BCalcFine --> BAddFine["loan.getUser().addFine(fine)"]
        BAddFine --> BRegReturn

        BIsLate -- "No (a tiempo)" --> BZeroFine["Multa resultante: 0.00"]
        BZeroFine --> BRegReturn

        BRegReturn["Loan.registerReturn(LocalDate.now()): status = RETURNED, material.setAvailable(true), user.decrementLoan() (activeLoans--)"]
        BRegReturn --> BSave["DataRepository.saveData() y UserFrame.refresh()"]
        BSave --> BEnd(["Mostrar confirmacion y multa si fine > 0"])

        BExRet --> BError["UserFrame.showError(e.getMessage())"]
    end
```

---

## Diagrama 3 — Diagrama de Clases UML Final

El siguiente diagrama representa la arquitectura real del proyecto organizada en sus cuatro paquetes principales (`library.model`, `library.exceptions`, `library.services` y `library.ui`). Por compatibilidad con el analizador de `namespace` de Mermaid y Lucidchart, los identificadores de espacio de nombres usan guion bajo (`library_model`, `library_exceptions`, `library_services`, `library_ui`) en lugar de punto.

```mermaid
classDiagram
    direction TB

    namespace library_model {
        class Material {
            <<abstract>>
            #String id
            #String title
            #String publisher
            #int publicationYear
            #boolean available
            +getId() String
            +getTitle() String
            +getPublisher() String
            +getPublicationYear() int
            +isAvailable() boolean
            +setAvailable(boolean state) void
            +getType()* String
            +getDetails()* String
        }

        class Book {
            -String isbn
            -String author
            -String genre
            -int pageCount
            +getIsbn() String
            +getAuthor() String
            +getGenre() String
            +getPageCount() int
            +getType() String
            +getDetails() String
        }

        class EBook {
            -double sizeMB
            -String format
            -String url
            +getSizeMB() double
            +getFormat() String
            +getUrl() String
            +getType() String
            +getDetails() String
        }

        class Magazine {
            -String issn
            -String publicationMonth
            -int edition
            +getIssn() String
            +getPublicationMonth() String
            +getEdition() int
            +getType() String
            +getDetails() String
        }

        class Person {
            <<abstract>>
            #String id
            #String name
            #String email
            #String passwordHash
            +requireText(String value, String fieldName)$ String
            +login(String passwordHashToCheck) boolean
            +getId() String
            +getName() String
            +getEmail() String
            +getPasswordHash() String
        }

        class User {
            +int DEFAULT_LOAN_LIMIT$
            -int loanLimit
            -int activeLoans
            -BigDecimal accumulatedFine
            +incrementLoan() void
            +decrementLoan() void
            +addFine(BigDecimal amount) void
            +payDebt() void
            +hasDebt() boolean
            +canBorrow() boolean
            +getLoanLimit() int
            +getActiveLoans() int
            +getAccumulatedFine() BigDecimal
        }

        class Librarian {
            -String shift
            +getShift() String
        }

        class Loan {
            -String id
            -User user
            -Material material
            -LocalDate startDate
            -LocalDate dueDate
            -LocalDate returnDate
            -LoanStatus status
            +calculateDaysRemaining() long
            +calculateOverdueDays(LocalDate referenceDate) long
            +registerReturn(LocalDate date) void
            +updateStatus() void
            +getId() String
            +getUser() User
            +getMaterial() Material
            +getStartDate() LocalDate
            +getDueDate() LocalDate
            +getReturnDate() LocalDate
            +getStatus() LoanStatus
        }

        class LoanStatus {
            <<enumeration>>
            ACTIVE
            RETURNED
            OVERDUE
        }
    }

    namespace library_exceptions {
        class PendingDebtException {
            +PendingDebtException(String message)
        }

        class LoanLimitExceededException {
            +LoanLimitExceededException(String message)
        }

        class MaterialNotAvailableException {
            +MaterialNotAvailableException(String message)
        }
    }

    namespace library_services {
        class Repository~T~ {
            -HashMap~String, T~ elements
            +addElement(String id, T element) boolean
            +searchById(String id) T
            +deleteById(String id) boolean
            +obtainAll() ArrayList~T~
            +getQty() int
            +clear() void
        }

        class AuthService {
            -Repository~Person~ userRepo
            +hashPassword(String plainPassword)$ String
            +registerPerson(Person p) void
            +authenticateUser(String id, String plainPassword) Person
            +searchById(String id) Person
            +obtainAllUsers() List~Person~
        }

        class LibraryCatalog {
            -Repository~Material~ materialRepo
            +registerMaterial(Material m) void
            +deleteMaterial(String id) boolean
            +searchById(String id) Material
            +searchMaterials(String query) List~Material~
            +filterByAvailability(boolean available) List~Material~
            +obtainAllMaterials() List~Material~
        }

        class FineService {
            +BigDecimal DAILY_FINE_RATE$
            +calculateFine(Loan loan, LocalDate referenceDate) BigDecimal
            +processFines(List~Loan~ loans) List~Loan~
            +applyReturnFine(Loan loan, LocalDate returnDate) BigDecimal
            +payDebt(User user) void
        }

        class LoanService {
            +int DEFAULT_LOAN_DAYS$
            -Repository~Loan~ loanRepo
            -FineService fineService
            +processLoan(User user, Material material) Loan
            +addExistingLoan(Loan loan) void
            +processReturn(Loan loan) BigDecimal
            +getUpcomingDueReport() List~Loan~
            +getActiveLoansByUser(User user) List~Loan~
            +getReturnedHistoryByUser(User user) List~Loan~
            +searchById(String id) Loan
            +obtainAllLoans() List~Loan~
        }

        class DataRepository {
            +String DATA_DIR$
            +String USERS_FILE$
            +String CATALOG_FILE$
            +String LOANS_FILE$
            +saveData(AuthService auth, LibraryCatalog catalog, LoanService loanService) void
            +loadData(AuthService auth, LibraryCatalog catalog, LoanService loanService) boolean
            +loadDemoData(AuthService auth, LibraryCatalog catalog, LoanService loanService) void
        }
    }

    namespace library_ui {
        class MainGUI {
            +main(String[] args)$ void
        }

        class LoginFrame {
            -AuthService authService
            -LibraryCatalog catalog
            -FineService fineService
            -LoanService loanService
            -DataRepository dataRepository
            -login() void
        }

        class UserFrame {
            -User user
            -AuthService authService
            -LibraryCatalog catalog
            -FineService fineService
            -LoanService loanService
            -DataRepository dataRepository
            -refresh() void
            -borrow() void
            -returnLoan() void
            -showHistory() void
            -payDebt() void
        }

        class LibrarianFrame {
            -Librarian librarian
            -AuthService authService
            -LibraryCatalog catalog
            -FineService fineService
            -LoanService loanService
            -DataRepository dataRepository
            -refresh() void
            -addMaterial() void
            -deleteMaterial() void
            -addUser() void
            -showAllLoans() void
        }
    }

    %% Herencia en library.model
    Material <|-- Book
    Book <|-- EBook
    Material <|-- Magazine
    Person <|-- User
    Person <|-- Librarian

    %% Herencia de excepciones y Swing
    Exception <|-- PendingDebtException
    Exception <|-- LoanLimitExceededException
    Exception <|-- MaterialNotAvailableException
    JFrame <|-- LoginFrame
    JFrame <|-- UserFrame
    JFrame <|-- LibrarianFrame

    %% Asociaciones en library.model
    Loan --> "1" User : user
    Loan --> "1" Material : material
    Loan --> "1" LoanStatus : status

    %% Composicion y asociaciones en library.services
    AuthService *-- "1" Repository : userRepo
    LibraryCatalog *-- "1" Repository : materialRepo
    LoanService *-- "1" Repository : loanRepo
    LoanService --> "1" FineService : fineService

    %% Dependencias de servicios sobre modelo y excepciones
    AuthService ..> Person
    LibraryCatalog ..> Material
    LibraryCatalog ..> MaterialNotAvailableException : throws
    FineService ..> Loan
    FineService ..> User
    LoanService ..> Loan
    LoanService ..> User
    LoanService ..> Material
    LoanService ..> PendingDebtException : throws
    LoanService ..> LoanLimitExceededException : throws
    LoanService ..> MaterialNotAvailableException : throws
    DataRepository ..> AuthService
    DataRepository ..> LibraryCatalog
    DataRepository ..> LoanService

    %% Relaciones de library.ui
    MainGUI ..> AuthService
    MainGUI ..> LibraryCatalog
    MainGUI ..> FineService
    MainGUI ..> LoanService
    MainGUI ..> DataRepository
    MainGUI ..> LoginFrame : abre

    LoginFrame --> AuthService
    LoginFrame --> LibraryCatalog
    LoginFrame --> FineService
    LoginFrame --> LoanService
    LoginFrame --> DataRepository
    LoginFrame ..> UserFrame : si User
    LoginFrame ..> LibrarianFrame : si Librarian

    UserFrame --> User
    UserFrame --> AuthService
    UserFrame --> LibraryCatalog
    UserFrame --> FineService
    UserFrame --> LoanService
    UserFrame --> DataRepository
    UserFrame ..> LoginFrame : Logout

    LibrarianFrame --> Librarian
    LibrarianFrame --> AuthService
    LibrarianFrame --> LibraryCatalog
    LibrarianFrame --> FineService
    LibrarianFrame --> LoanService
    LibrarianFrame --> DataRepository
    LibrarianFrame ..> LoginFrame : Logout
```

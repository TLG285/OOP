# Proiect - Etapa 2

## Sistem Bancar - Extindere Funcționalități

### **Descriere Generală**

Această etapă a proiectului continuă dezvoltarea sistemului bancar inițial, introducând funcționalități avansate și consolidând structura bazată pe principii OOP. Scopul principal al Etapei 2 este extinderea aplicabilității aplicației prin integrarea unor module noi și rafinarea celor existente. Noul sistem bancar include următoarele funcționalități cheie:

- Gestionarea avansată a planurilor de servicii financiare.
- Administrarea tranzacțiilor și plăților personalizate.
- Optimizarea procesului de cash-back și validarea acestuia.
- Splitări complexe ale plăților și monitorizarea activităților comercianților.
- Extinderea sistemului de comenzi pentru suport operațional.

---

### **Structura Proiectului**

Etapa 2 introduce noi clase și module care complementează funcționalitățile existente.

#### **Clasa `BusinessAccount`**
Această clasă gestionează conturile dedicate entităților comerciale, incluzând roluri specifice și metode personalizate pentru administrarea activităților business.
- **Proprietăți:**
    - `businessName`

    - `businessRole`
- **Metode:**
    - Crearea unui cont business prin `BusinessAccountFactory`.
    - Vizitarea conturilor business utilizând `BusinessVisitor` pentru analiză detaliată.

#### **Clasa `ServicePlan` și Derivatele Sale**
Modulele de planuri financiare sunt esențiale pentru administrarea diferitelor tipuri de servicii disponibile clienților.
- **Planuri Disponibile:**
    - `GoldPlan`
    - `SilverPlan`
    - `StandardPlan`
    - `StudentPlan`
- **Funcționalități:**
    - Crearea de planuri prin `ServicePlanFactory`.
    - Optimizarea planurilor active prin `ServicePlanUpgrade`.

#### **Clasa `Payment` și Modulele Asociate**
Tranzacțiile sunt administrate printr-o suită de clase dedicate plăților avansate.
- **Submodule:**
    - `SplitPayment`: Imparte plățile între mai mulți destinatari.
    - `EqualPayment`: Oferă posibilitatea de a efectua plăți egale.
    - `AcceptSplitPayment` și `RejectSplitPayment`: Confirma sau respinge plățile împărțite.
- **Metode Esențiale:**
    - Validarea plăților prin `ValidateCashBack`.

#### **Clasa `CashBack`**
- Administrează reducerile și promoțiile financiare oferite clienților.
- Integrează logica pentru validarea tranzacțiilor eligibile.
- Se utilizează `CashBackFactory` pentru generarea obiectelor corespunzătoare.

#### **Clasa `FindCommands`**
Permite căutarea avansată a conturilor, comercianților sau tranzacțiilor.
- **Funcționalități Incluse:**
    - Localizarea conturilor după IBAN sau alias.
    - Găsirea rapidă a unui utilizator din baza de date.

#### **Clasa `Utils`**
Utilitar general pentru operații auxiliare:
- Conversii de monede.
- Rotunjiri avansate pentru rezultatele financiare, cu precizie până la 8 zecimale.

---

### **Design Pattern-uri Utilizate**

- **Visitor Pattern:** Implementat pentru analiza avansată a conturilor business prin `BusinessVisitor`.
- **Factory Method Pattern:** Dezvoltat suplimentar pentru gestionarea obiectelor de tip `ServicePlan` și `CashBack`.
- **Command Pattern:** Extins pentru a acoperi noile tipuri de comenzi din `FindCommands` și `AddCommands`.
- **Observer Pattern:** Utilizat pentru monitorizarea modificărilor survenite asupra planurilor de servicii și conturilor.

---

### **Probleme întâmpinate și Soluții**

#### **Probleme la Gestionarea Splitărilor**
- **Descriere:** Erori de consistență într-un scenariu de tranzacții multiple efectuate simultan.
- **Rezolvare:** Am implementat blocări (locks) pentru a preveni coliziunile în timpul procesării tranzacțiilor.

#### **Probleme cu CashBack**
- **Descriere:** Validarea incorectă a condițiilor de cash-back pentru anumite tranzacții.
- **Rezolvare:** Am modificat algoritmul de verificare pentru a include toate scenariile posibile.

#### **Probleme cu Rotunjirea Balantei**
- **Descriere:** Diferențe minore la calculul soldurilor din cauza zecimalelor.
- **Rezolvare:** Standardizarea rezultatelor la 8 zecimale pentru toate metodele care implică calcule financiare.

---

### **Concluzii și Feedback**

Etapa 2 a adăugat o complexitate semnificativă sistemului, consolidând arhitectura OOP și demonstrând importanța modularizării și a designului flexibil.

- Introducerea sistemului de planuri și a tranzacțiilor avansate a fost bine integrată.
- Pe viitor, ar fi util să fie precizat clar numărul maxim de zecimale pentru toate calcululele financiare încă de la inceput.
- De asemenea, testele au dat mari batai de cap si din lipsa de timp nu am avut cum sa termin tema.


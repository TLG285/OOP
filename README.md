# Proiect - Etapa 2

## Sistem Bancar - Extindere Funcționalități

### **Descriere Generală**

Această etapă a proiectului continuă dezvoltarea sistemului bancar inițial, introducând funcționalități avansate și
consolidând structura bazată pe principii OOP.
Scopul principal al Etapei 2 este extinderea aplicabilității aplicației prin integrarea unor clase noi si adaugerea
de functionalitati noi metodelor deja existente.
Noul sistem bancar include următoarele funcționalități cheie:

- Gestionarea avansată a planurilor de servicii financiare.
- Administrarea tranzacțiilor și plăților personalizate.
- Optimizarea procesului de cash-back și validarea acestuia.
- Splitări complexe ale plăților și monitorizarea activităților comercianților.
- Extinderea sistemului de comenzi pentru suport operațional.

---

### **Structura Proiectului**

Etapa 2 introduce noi clase și module care complementează funcționalitățile existente.

#### **Clasa `BusinessAccount`**

Această clasă gestionează conturile dedicate entităților comerciale,
incluzând roluri specifice și metode personalizate pentru administrarea activităților business.

- **Proprietăți:**
    - `owner`
    - `managers`
    - `employees`
    - `spendingLimit`
    - `depositLimit`
    - `accountSpendings`
    - `accountDeposits`
- **Metode:**
    - `getSpendingLimit` -> returneaza limita de spending pentru conturile de tip employee
    - `getDepositLimit` -> returneaza limita de deposit pentru conturile de tip employee
    - `addUser` -> adauga in contul business user-ul in functie de tipul contului sau
    - `getAccountSpending` -> returneaza cat a cheltuit un user pe baza email-ului sau din contul de business
    - `getAccountDeposit` -> returneaza cat a depozitat un user pe baza email-ului sau in contul de business

#### **Clasa `ServicePlan` și Derivatele Sale**

Tipurile de planuri financiare sunt esențiale pentru administrarea diferitelor tipuri de servicii
disponibile clienților.

- **Planuri Disponibile:**
    - `GoldPlan`
    - `SilverPlan`
    - `StandardPlan`
    - `StudentPlan`
- **Funcționalități:**
    - Crearea de planuri prin `ServicePlanFactory`.
    - Upgrade-ul planurilor prin `ServicePlanUpgrade`.

#### **Clasa `Payment` și Derivatele Sale**

Tranzacțiile sunt administrate printr-o suită de clase dedicate plăților avansate.

- **Submodule:**
    - `SplitPayment`: Imparte plățile între mai mulți destinatari.
    - `EqualPayment`: Oferă posibilitatea de a efectua plăți egale.
    - `AcceptSplitPayment` și `RejectSplitPayment`: Confirma sau respinge plățile împărțite.

#### **Clasa `CashBack`**

- Administrează reducerile și promoțiile financiare oferite clienților.
- Integrează logica pentru validarea tranzacțiilor eligibile.
- Se utilizează `CashBackFactory` pentru generarea obiectelor corespunzătoare fiecarui tip de cashback.

#### **Clasa `FindCommands`**

Permite căutarea avansată a conturilor, comercianților sau tranzacțiilor.

- **Funcționalități Incluse:**
    - Localizarea conturilor după IBAN sau alias, email etc.
    - Găsirea rapidă a unui utilizator, etc.

### **Design Pattern-uri Utilizate**

1. **Singleton Pattern**

- **Descriere:** Implementat pentru gestionarea mai ușoară a datelor și acces facil.
- **Exemplu:** `BankingInfo`
- **Detaliu:** Proiectul utilizează acest design pattern pentru a garanta existența unei singure instanțe a anumitor
  clase și pentru a facilita gestionarea centralizată a datelor.

2. **Strategy Pattern**

- **Descriere:** Folosit pentru separarea logicii și adăugarea de noi rapoarte într-un mod eficient.
- **Exemplu:** `businessReport`, `CashBack`
- **Detaliu:** În cadrul strategiei `CashBack`, sunt utilizate două strategii:
    - **NrOfTransactions:** Bazată pe numărul de tranzacții efectuate cu un comerciant specific.
    - **SpendingThreshold:** Bazată pe pragurile de cheltuieli ale utilizatorului, care calculează cashback-ul în
      funcție de planul de servicii curent al utilizatorului.

3. **Utility Class Pattern**

- **Descriere:** Utilizat pentru a împiedica instanțierea clasei și pentru a crea un set de metode statice pentru
  utilitare.
- **Exemplu:** `BusinessCommands`, `DebugCommands`, `DeleteCommands`
- **Detaliu:** Clasa `BusinessCommands` are un constructor privat pentru a preveni instanțierea sa, iar toate metodele
  sunt statice, ceea ce face clasa să fie utilizată exclusiv ca un set de utilitare.

4. **Factory Method Pattern**

- **Descriere:** Folosit pentru gestionarea obiectelor de diferite tipuri.
- **Exemplu:** `ServicePlan`, `CashBack`, `BusinessCommands`
- **Detaliu:** Patternul este aplicat pentru crearea obiectelor specifice prin metode standardizate. De asemenea,
  `ObjectMapper` este utilizat pentru a crea obiecte JSON de diferite tipuri.

5. **Command Pattern**

- **Descriere:** Operațiunile sunt gestionate pe baza comenzilor primite prin intermediul obiectelor de comandă.
- **Exemplu:** `CommandInput`, `FindCommands`, `AddCommands`
- **Detaliu:** Fiecare comandă (de exemplu, `addNewBusinessAssociate`, `changeSpendingLimit`, `businessReport`)
  reprezintă o operațiune distinctă, care este executată pe baza intrării.

6. **Iterator Pattern**

- **Descriere:** Utilizat pentru iterarea prin colecțiile de angajați și manageri ale contului bancar.
- **Exemplu:** `emailExistInBankingAccount`
- **Detaliu:** Este utilizat un `for-each loop` pentru a itera prin elementele colecției.

7. **Template Method Pattern**

- **Descriere:** Oferă un model de căutare în mai multe metode.
- **Exemplu:** `FindCommands`
- **Detaliu:** Acest pattern garantează un flux consistent de execuție al metodologiilor de căutare, folosind un șablon
  comun pentru diverse operațiuni.

### **Probleme întâmpinate și Soluții**

#### **Probleme la Gestionarea Splitărilor**

- **Descriere:** Erori pentru tranzacții multiple la split payment.
- **Rezolvare:** Am implementat un arrayList care tine cont de fiecare payment in parte si il sterge in momentul in care
  unul din useri nu accepta plata. Cand toti userii au acceptat payment-ul, executa acel payment stergandu-l sau
  eliminand
  fondurile din fiecare cont.

#### **Probleme cu CashBack**

- **Descriere:** Validarea incorectă a condițiilor de cash-back pentru anumite tranzacții.
- **Rezolvare:** Am modificat algoritmul de verificare pentru a include toate scenariile posibile, initial nu verificam
  la spending treshold daca comerciantul in sine a primit suma ci verificam pentru toti comerciantii de acelasi tip .

---

### **Concluzii și Feedback**

Etapa 2 a adăugat o complexitate semnificativă sistemului, consolidând arhitectura OOP și demonstrând importanța
modularizării și a designului flexibil.

- Pe viitor, ar fi util să fie precizat clar numărul maxim de zecimale pentru toate calcululele financiare încă de la
  inceput.
- Am pierdut foarte mult timp din cauza testelor gresite, ar fi util daca s-ar posta testele corect din prima.
- De asemenea, testele au dat mari batai de cap si din lipsa de timp nu am avut cum sa termin tema :(


# Proiect - Etapa 1

## Sistem Bancar

### **Descriere Generală**

Proiectul constă în dezvoltarea unui sistem bancar care integrează multiple funcționalități, fiind structurat conform
principiilor programării orientate pe obiecte (POO). Aplicația permite gestionarea conturilor bancare, efectuarea
tranzacțiilor și monitorizarea activității financiare. Funcționalitățile principale includ:

- Conversia valutară între diferite monede.
- Realizarea transferurilor de bani prin diverse metode.
- Plata online și distribuirea plăților către mai multe persoane.
- Urmărirea cheltuielilor și tranzacțiilor efectuate pentru fiecare cont și utilizator.

---

### **Structura Proiectului**

Proiectul este structurat în mai multe clase și pachete, fiecare reprezentând o componentă esențială a aplicației.

#### **Clasa `Account`**

Această clasă gestionează datele asociate unui cont și oferă funcționalități pentru operarea acestuia. Proprietăți și
metode esențiale:

- **Proprietăți:** `alias`, `IBAN`, `balance`, `currency`, `interestRate`.
- **Metode:**
    - Adăugarea de carduri (inclusiv carduri de tip `OneTimeCard`).
    - Metoda `CheckWarning` pentru avertizarea utilizatorului în cazul în care balanța contului scade sub un prag minim.
    - Operațiuni financiare, precum adăugarea și retragerea de fonduri.

#### **Clasa `Card`**

Reprezintă structura unui card bancar și include:

- **Proprietăți:** `cardNumber`, `status`.
- **Metode:**
    - Generarea unui card nou.
    - Verificarea stării cardului (`frozen` sau `active`).

#### **Clasa `OneTimeCard`**

Extinde funcționalitățile clasei `Card`, oferind posibilitatea de a gestiona carduri de unică folosință, cu potențial
pentru dezvoltări ulterioare.

#### **Clasa `Table`**

Clasă auxiliară responsabilă pentru gestionarea elementelor plasate într-o matrice și interacțiunile acestora.
Funcționalități suplimentare:

- Organizarea elementelor (de exemplu, cărți) în rânduri, atât față, cât și spate.
- Verificarea stării unei structuri (ex.: numărul de elemente).

#### **Clasa `AddCommands`**

O clasă utilitară pentru identificarea și manipularea conturilor bancare:

- Găsirea unui cont într-o listă de conturi.
- Adăugarea de fonduri într-un cont specific.

#### **Clasa `checkCardStatus`**

Verifică starea unui card pe baza numărului său și oferă descrieri relevante. Funcții incluse:

- Identificarea statusului (`frozen`, `active`, sau `warning`).

#### **Clasa `CreateCommands`**

Gestionează generarea de carduri și mesaje personalizate pentru erori:

- Crearea de carduri de bază și carduri de tip `OneTimeCard`.

#### **Clasa `DebugCommands`**

Oferă metode pentru diagnostic și vizualizarea datelor:

- Afișarea utilizatorilor.
- Vizualizarea tranzacțiilor.

#### **Clasa `ExchangeRate`**

Implementează funcționalități pentru gestionarea conversiilor valutare:

- Structuri de tip graf pentru păstrarea relațiilor între monede.
- Algoritmul lui Dijkstra pentru calcularea costului conversiei între două valute.

#### **Clasa `ExecuteCommands`**

Responsabilă pentru interpretarea și executarea comenzilor primite de la utilizator.

#### **Clasa `InterestRate`**

Gestionează operațiunile legate de dobândă:

- Modificarea ratei dobânzii.
- Adăugarea dobânzii la balanța contului.

#### **Clasa `SendMoney`**

Oferă funcționalități pentru efectuarea plăților și distribuirea acestora către mai mulți destinatari.

#### **Clasa `SetCommands`**

Permite setarea diverselor parametri pentru conturi.

#### **Clasa `SortCommands`**

Oferă metode de sortare pentru diverse câmpuri, cum ar fi comercianții.

### **Design Pattern-uri Utilizate**

- **Singleton:** Proiectul utilizează acest design pattern pentru a garanta existența unei singure instanțe a anumitor
  clase și pentru a facilita gestionarea centralizată a datelor.
- **Command Pattern:** Encapsulează fiecare cerere (comandă) într-o metodă specifică, permițând executarea acesteia
  într-un mod flexibil și decuplat.
- **Factory Method Pattern:** Creează obiecte într-un mod centralizat, cum ar fi Account în metoda executeAddAccount,
  pentru a controla instanțierea acestora.
- **Strategy Pattern:** Selectează și execută o strategie specifică pentru fiecare tip de comandă prin metode dedicate,
  în funcție de valoarea command.getCommand().

---

### **Probleme Întâmpinate și Soluții**

#### **Problema la balanta conturilor**

- **Problemă:** Am o eroare de cateva zecimale, undeva la zecimala a 12-a/ a 13-a pentru ballance
- **Impact:** Din cauza asta imi pica testele 19, 20, restul este identic ca in ref
- **Rezolvare:** Nu am gasit o rezovare din pacate, probabil schimbarea ref-ului sau a testelor pentru a permite erori
  mai mari
- UPDATE: 19/12/2024 10:00PM am rezolvat toate problemele
- aveam problema la afisarea erorilor din split payment (rezolvata prin parcurgere inversa a input-ului care continea
  iban-urile, imi dadea un iban gresit pentru ca eu nu tineam cont ca tb sa afisez ultimul iban care nu avea balanta
  contului suficient de mare pentru plata)
- eroare la afisarea amount-ului si la afisarea balantei (rezolvate prin aproximari la a 8a zecimala)

---

### **Concluzii și Feedback**

- Proiectul a oferit oportunitatea de a implementa principii de design orientat pe obiecte și de a înțelege mai bine
  complexitatea aplicațiilor bancare.
- Pe viitor, sugerez sa scrieti mai explicit cerintele task-urilor, daca nu aveam input, out si ref era imposibila
  rezolvarea temei.
- Alt sfat ar fi sa mentionati din start la cate zecimale se rotunjeste output-ul, la testele 18, 19 si 20 a fost
  foarte rau din punctul asta de vedere, ca nu a fost mentionat un numar de zecimale la balance.
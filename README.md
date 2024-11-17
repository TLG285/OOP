# GwentStone Light

## Descriere Generală

Proiectul implementează un joc de cărți inspirat de HeartStone, adaptat la cerințele temei. Structura proiectului este organizată în mai multe clase și pachete. Soluția acoperă toate cerințele enunțate, fiind completată de gestionarea statisticilor și controlul rundelor.

---

## Structura Proiectului

### **Clasa `Card`**
Aceasta este clasa centrală a proiectului și reprezintă toate acțiunile și proprietățile unei cărți din joc. Clasa include:
- Proprietăți precum mana, damage, health, și abilități speciale.
- Metode pentru:
  - Gestionarea atacurilor și a damage-ului.
  - Controlul stării cărților (ex. freeze, utilizare abilități).
  - Determinarea tipului cărții (ex. **Hero**, **Tank**, **Disciple**).

### **Clasa `Hero`**
O extensie a clasei `Card` destinată exclusiv cărților de tip erou. Include metode și proprietăți specifice pentru abilitățile eroilor.

### **Clasa `Table`**
Aceasta clasa gestionează masa de joc și dinamica interacțiunilor dintre cărți:
- Așezarea cărților pe rânduri (față/spate).
- Atacurile și interacțiunile dintre cărțile jucătorilor.
- Verificarea stării jocului (ex. câte cărți sunt pe masă).

### **Clasa `Game`**
Aceasta gestionează logica rundelor și controlul general al jocului:
- Secvențele de rundă și schimbarea turelor.
- Verificarea și determinarea sfârșitului jocului.
- Integrarea cu masa de joc (`Table`) și statistici.

### **Clasa `Statistics`**
Utilizată pentru urmărirea progresului jucătorilor și a statisticilor generale:
- Numărul de victorii pentru fiecare jucător.
- Metode pentru actualizarea acestor date pe parcursul jocurilor.
### Design Pattern
--- Singletone

## Probleme Întâmpinate și Soluții

### **Versionarea Codului pe GitHub**
- **Problemă:** Am încercat să urc proiectul complet pe GitHub, dar am întâmpinat limita de 100 MB.
- **Soluție:** Am decis să urc doar folderul `src`, însă nu a funcționat. În încercarea de a rezolva problema, am folosit comanda `git push --force`, ceea ce a dus la pierderea commit-urilor și a mai multor fișiere.
- **Rezolvare:** Am recreat repository-ul și am refacut tema integral :(

---

### **Feedback**
- Tema a fost interesantă și a oferit o oportunitate excelentă de a lucra cu principii de design orientat pe obiecte.
- Ar fi util ca enunțurile viitoare să includă clarificări despre limitele de upload pe platforme externe precum GitHub.

---

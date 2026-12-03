# Wstęp

## 1. Cel i zakres aplikacji

### 1.1. Cel aplikacji

Celem projektu jest stworzenie aplikacji do zarządzania zadaniami i projektami w niewielkim zespole. Aplikacja pozwala podzielić pracę na projekty, w ramach projektów tworzyć zadania, przydzielać je konkretnym osobom i śledzić, na jakim etapie jest każde z nich.

Inspiracją były popularne narzędzia tego typu, takie jak Jira czy Asana. Są one jednak rozbudowane i rozbudowanie to utrudnia szybkie korzystanie z nich na telefonie. Ta aplikacja jest ich uproszczoną wersją: zawiera tylko podstawowe funkcje potrzebne do codziennej pracy z zadaniami i od początku jest projektowana z myślą o urządzeniach mobilnych.

Aplikacja ma postać **PWA** (Progressive Web App). Działa w przeglądarce, a jednocześnie można ją zainstalować na telefonie i uruchamiać z ekranu głównego jak zwykłą aplikację, bez publikowania jej w sklepie z aplikacjami. Interfejs jest responsywny, więc z tej samej aplikacji można korzystać również na komputerze.

### 1.2. Użytkownicy i role

Aplikacja rozróżnia trzy role. Od roli zależy, co użytkownik widzi i co może zrobić. Uprawnienia są sprawdzane zarówno w interfejsie (ukryte przyciski i niedostępne ekrany), jak i na serwerze, przy każdym zapytaniu do API.

| Rola | Kto to jest | Co może robić |
|---|---|---|
| **Pracownik** (EMPLOYEE) | Osoba wykonująca zadania | Przegląda projekty, do których należy, i zadania w nich. Zmienia status swoich zadań (rozpoczęcie, zakończenie) i dodaje do nich komentarze. |
| **Kierownik** (MANAGER) | Osoba prowadząca projekt | Wszystko to, co pracownik, a dodatkowo w projektach, którymi kieruje: tworzy, edytuje i usuwa zadania, przydziela je innym osobom, edytuje dane projektu oraz dodaje i usuwa członków zespołu. |
| **Administrator** (ADMIN) | Osoba zarządzająca całym systemem | Ma dostęp do wszystkich projektów i zadań. Tworzy i usuwa projekty oraz wyznacza ich kierowników. Zarządza kontami użytkowników (tworzenie i usuwanie). |

Konta zakłada wyłącznie administrator, w aplikacji nie ma samodzielnej rejestracji. Jest to celowe: aplikacja jest przeznaczona dla zamkniętego zespołu lub firmy, a nie dla dowolnych osób z internetu. Pierwsze konto administratora serwer tworzy sam przy starcie, jeśli w bazie nie ma jeszcze żadnego administratora, a w zmiennych środowiskowych podano jego hasło.

### 1.3. Zakres funkcjonalny

**Logowanie i bezpieczeństwo**
- logowanie nazwą użytkownika i hasłem, po którym serwer wydaje token JWT,
- token jest dołączany do każdego zapytania, a po wylogowaniu usuwany z urządzenia,
- dostęp do ekranów i danych ograniczony rolą użytkownika oraz jego przynależnością do projektu.

**Projekty**
- lista projektów, do których należy użytkownik (administrator widzi wszystkie),
- szczegóły projektu: nazwa, opis, kierownik, członkowie zespołu i lista zadań,
- tworzenie projektu i wybór kierownika (administrator),
- edycja nazwy i opisu projektu (kierownik projektu, administrator),
- dodawanie i usuwanie członków zespołu (kierownik projektu, administrator),
- usuwanie projektu, z możliwością przeniesienia niezakończonych zadań do innego projektu (administrator).

**Zadania**
- zadanie ma tytuł, termin wykonania, tagi, przypisaną osobę i status: *Do zrobienia* (TODO), *W trakcie* (IN_PROGRESS) albo *Zakończone* (COMPLETED),
- tworzenie, edycja i usuwanie zadań w projekcie (kierownik, administrator),
- przydzielanie zadania innemu członkowi projektu (kierownik, administrator),
- rozpoczynanie i kończenie zadania przez osobę, do której jest przypisane,
- komentarze do zadań, które pozwalają omówić zadanie bez korzystania z innych narzędzi,
- licznik zadań pozostałych do wykonania oraz lista wszystkich zadań w systemie dla administratora.

**Użytkownicy**
- lista użytkowników podzielona według ról (administrator),
- tworzenie kont z wybraną rolą (administrator),
- usuwanie kont (administrator). Serwer nie pozwala usunąć osoby, która kieruje projektem albo ma przypisane zadania, żeby nie zostawić w systemie zadań bez właściciela.

**Obsługa błędów**
- formularze sprawdzają poprawność danych przed wysłaniem,
- błędy zwracane przez serwer (np. zajęta nazwa użytkownika, brak uprawnień) są pokazywane użytkownikowi w formie zrozumiałego komunikatu.

### 1.4. Poza zakresem

Aplikacja nie ma zastępować pełnych narzędzi w rodzaju Jiry. Świadomie pominięto m.in.:
- tablice Kanban, sprinty, wykresy i raporty postępu,
- powiadomienia (e-mail, push),
- rejestrację użytkowników i odzyskiwanie hasła,
- załączniki do zadań i rejestrowanie czasu pracy,
- edycję danych w trybie offline (PWA przechowuje pliki aplikacji, ale dane są pobierane z serwera na bieżąco).

## 2. Wykorzystane technologie i biblioteki

### 2.1. Ogólna budowa aplikacji

Aplikacja składa się z dwóch części:
- **serwer (backend)**: REST API w Javie i Spring Boot, połączone z bazą danych MySQL. Odpowiada za logikę biznesową, zapis danych i sprawdzanie uprawnień,
- **klient (frontend)**: aplikacja w Angularze, którą użytkownik otwiera w przeglądarce albo instaluje na telefonie jako PWA.

Klient komunikuje się z serwerem wyłącznie przez REST API, wymieniając dane w formacie JSON. Do wdrożenia frontend jest budowany do plików statycznych i kopiowany do katalogu `static` serwera (skrypt `deploy.sh`), więc całość działa jako jedna aplikacja Spring Boot pod jednym adresem.

Backend ma budowę warstwową:
- **kontrolery** (`controller`) przyjmują zapytania HTTP i sprawdzają uprawnienia,
- **serwisy** (`service`) zawierają logikę biznesową,
- **repozytoria** (`repository`) odpowiadają za dostęp do bazy danych,
- **encje** (`model`) odwzorowują tabele bazy, a **obiekty DTO** (`DTO`) określają, jakie dane wchodzą do API i z niego wychodzą. Encje nigdy nie są zwracane bezpośrednio.

Frontend jest podzielony na **komponenty** (ekrany i ich elementy, np. lista projektów, szczegóły zadania) oraz **serwisy**, które pobierają dane z API i przechowują stan aplikacji w sygnałach. Komponenty jedynie wyświetlają stan z serwisów i przekazują do nich akcje użytkownika.

### 2.2. Backend

| Technologia / biblioteka | Wersja | Zastosowanie w projekcie |
|---|---|---|
| **Java** | 21 | Język, w którym napisano serwer. |
| **Spring Boot** | 4.1 | Szkielet aplikacji serwerowej: konfiguracja, wstrzykiwanie zależności, wbudowany serwer HTTP. |
| **Spring Web** | (z Spring Boot) | Kontrolery REST, mapowanie adresów i metod HTTP na metody w Javie. |
| **Spring Data JPA** (Hibernate) | (z Spring Boot) | Zapis i odczyt encji z bazy danych. Repozytoria są interfejsami, a zapytania powstają z nazw metod. Schemat tabel jest tworzony i aktualizowany automatycznie. |
| **Spring Security** | (z Spring Boot) | Uwierzytelnianie i autoryzacja. Uprawnienia są opisane adnotacjami `@PreAuthorize` przy każdym endpoincie, a własne klasy `ProjectSecurity` i `TaskSecurity` sprawdzają, czy użytkownik jest kierownikiem projektu albo osobą przypisaną do zadania. Hasła są szyfrowane algorytmem BCrypt. |
| **Spring Validation** (Bean Validation) | (z Spring Boot) | Sprawdzanie danych przychodzących do API (np. wymagane pola, poprawny e-mail) adnotacjami na obiektach DTO. |
| **JJWT** | 0.13 | Tworzenie i weryfikacja tokenów JWT. Własny filtr `JwtAuthFilter` odczytuje token z nagłówka każdego zapytania. |
| **MySQL** + MySQL Connector/J | — | Relacyjna baza danych przechowująca użytkowników, projekty, zadania, tagi i komentarze. |
| **MapStruct** | 1.7 (beta) | Automatyczne generowanie kodu, który zamienia encje na obiekty DTO i odwrotnie. |
| **Lombok** | (z Spring Boot) | Generowanie powtarzalnego kodu (gettery, settery, konstruktory, wzorzec Builder) przez adnotacje. |
| **Maven** (Maven Wrapper) | — | Budowanie projektu i zarządzanie zależnościami. |

Błędy są obsługiwane centralnie w klasie `GlobalExceptionHandler`. Zamienia ona wyjątki (np. brak obiektu, zajęta nazwa użytkownika, niedozwolona zmiana statusu zadania) na odpowiedzi z właściwym kodem HTTP i czytelnym komunikatem, który frontend pokazuje użytkownikowi.

### 2.3. Frontend

| Technologia / biblioteka | Wersja | Zastosowanie w projekcie |
|---|---|---|
| **Angular** | 22 | Szkielet aplikacji klienckiej. Użyto samodzielnych komponentów (standalone), nowej składni szablonów (`@if`, `@for`) i sygnałów do przechowywania stanu. |
| **TypeScript** | 6.0 | Język frontendu. Typy (np. `Task`, `Project`, `User`) odpowiadają obiektom DTO z backendu. |
| **Angular Router** | (z Angular) | Nawigacja między ekranami. Strażnicy `authGuard` i `roleGuard` nie wpuszczają na ekrany niezalogowanych użytkowników ani osób bez odpowiedniej roli. |
| **Angular HttpClient** | (z Angular) | Zapytania do REST API. Interceptor `authInterceptor` dołącza token JWT do każdego zapytania. |
| **Angular Forms** (Reactive Forms) | (z Angular) | Formularze (logowanie, tworzenie i edycja zadań, projektów i użytkowników) z walidacją po stronie klienta. |
| **Angular Material** + CDK | 22 | Gotowe komponenty interfejsu w stylu Material Design 3: przyciski, pola formularzy, listy rozwijane, okna dialogowe, ikony. Zapewniają spójny wygląd i responsywność na telefonie i komputerze. |
| **Angular Service Worker** | 22 | Zamienia aplikację w PWA: zapisuje pliki aplikacji w pamięci urządzenia i razem z plikiem `manifest.webmanifest` pozwala zainstalować ją na ekranie głównym telefonu. |
| **RxJS** | 7.8 | Obsługa odpowiedzi z serwera, które przychodzą asynchronicznie (strumienie `Observable` zwracane przez `HttpClient`). |
| **Angular CLI** | 22 | Tworzenie, uruchamianie (`ng serve`) i budowanie (`ng build`) aplikacji. |
| **Prettier** | 3 | Automatyczne formatowanie kodu. |

### 2.4. Testy

| Narzędzie | Zastosowanie |
|---|---|
| **JUnit** (Jupiter 6) | Testy jednostkowe serwisów backendu. |
| **Mockito** | Zastępowanie repozytoriów atrapami (mockami), dzięki czemu serwisy są testowane bez prawdziwej bazy danych. |
| **AssertJ** | Czytelne asercje w testach backendu. |
| **JavaFaker** | Generowanie losowych danych testowych (nazwy, opisy). |
| **Vitest** + **jsdom** | Uruchamianie testów frontendu (komponentów, strażników, interceptora) bez otwierania przeglądarki. |

### 2.5. Narzędzia i infrastruktura

| Narzędzie | Zastosowanie |
|---|---|
| **Git** + **GitHub** | Kontrola wersji, historia zmian projektu. |
| **GitHub Actions** | Ciągła integracja (CI): przy każdym wypchnięciu zmian i pull requeście do gałęzi `main` backend jest budowany, uruchamiane są jego testy jednostkowe i budowany jest obraz Dockera. Frontend jest budowany i testowany lokalnie (`ng build`, `ng test`), a gotowe pliki skrypt `deploy.sh` kopiuje do katalogu `static` serwera, skąd trafiają do obrazu razem z backendem. |
| **Docker** | Dwuetapowy `Dockerfile`: pierwszy etap buduje aplikację, drugi uruchamia ją na samym środowisku uruchomieniowym Javy (JRE) jako zwykły użytkownik, nie root. |
| **Zmienne środowiskowe** / plik `.env` | Dane dostępowe do bazy i hasło pierwszego administratora nie są zapisane w kodzie, tylko podawane przy uruchomieniu. |
| **IntelliJ IDEA**, **Visual Studio Code** | Środowiska programistyczne. |

## 3. Wymagania funkcjonalne i niefunkcjonalne

W tym rozdziale każde wymaganie stawiane aplikacji zestawiono ze sposobem, w jaki zostało zrealizowane w projekcie.

### 3.1. Wymagania funkcjonalne

#### Zarządzanie danymi (CRUD)

Aplikacja pozwala dodawać, odczytywać, edytować i usuwać główne obiekty systemu. Każda operacja ma swój endpoint w REST API, a jej dostępność zależy od roli użytkownika.

| Obiekt | Dodawanie | Odczyt | Edycja | Usuwanie |
|---|---|---|---|---|
| **Projekt** | `POST /project` | `GET /project/mine`, `GET /project/{id}` | `PATCH /project/{id}` (nazwa, opis) | `DELETE /project/{id}`, z opcjonalnym przeniesieniem niezakończonych zadań do innego projektu |
| **Zadanie** | `POST /task` | `GET /task/{id}`, `GET /project/{id}/tasks`, `GET /task/all` | `PUT /task/{id}`, zmiana statusu (`/start`, `/complete`), przydzielenie innej osobie (`/reassign`) | `DELETE /task/{id}` |
| **Użytkownik** | `POST /user` | `GET /user?role=…`, `GET /user/{id}` | `PUT /user/{id}` | `DELETE /user/{id}` |
| **Członkowie projektu** | `POST /project/{id}/assignees` | `GET /project/{id}/assignees` | — | `DELETE /project/{id}/assignees/{userId}` |
| **Komentarz** | `POST /task/{id}/comments` | `GET /task/{id}/comments` | — | — |

Wszystkie te operacje, poza edycją danych użytkownika i odczytem pojedynczego użytkownika (`GET /user/{id}`), są dostępne z poziomu interfejsu. Użytkowników administrator przegląda na liście podzielonej według ról. Usunięcie użytkownika i projektu wymaga potwierdzenia w oknie dialogowym, bo tych operacji nie da się cofnąć.

#### Walidacja formularzy

Dane są sprawdzane w dwóch miejscach:
- **w przeglądarce**: formularze Angulara (Reactive Forms) używają walidatorów `required`, `email`, `maxLength` i `min`. Przy najważniejszych polach pojawia się komunikat o błędzie (np. brak tytułu zadania, za długa nazwa projektu, niepoprawny e-mail), a przycisk zapisu działa dopiero wtedy, gdy cały formularz jest poprawny,
- **na serwerze**: obiekty DTO mają adnotacje Bean Validation (`@NotBlank`, `@NotNull`, `@Size`, `@Email`, `@FutureOrPresent` itd.), a kontrolery sprawdzają je adnotacją `@Valid`. Serwer odrzuca błędne dane nawet wtedy, gdy ktoś wyśle zapytanie z pominięciem interfejsu.

Oprócz poprawności formatu serwer sprawdza też reguły biznesowe, np. czy nazwa użytkownika i e-mail nie są już zajęte, czy zadanie nie jest już zakończone albo czy zadanie nie jest przydzielane tej samej osobie.

#### Wieloekranowy interfejs

Aplikacja ma 11 odrębnych ekranów, a do tego okna dialogowe:

| Ekran | Adres | Dostępny dla |
|---|---|---|
| Logowanie | `/login` | wszystkich |
| Lista projektów | `/projects` | zalogowanych |
| Szczegóły projektu (zespół, zadania) | `/projects/:id` | członków projektu, kierownika, administratora |
| Nowy projekt | `/projects/new` | administratora |
| Edycja projektu | `/projects/:id/edit` | kierownika, administratora |
| Szczegóły zadania (komentarze, zmiana statusu, przydzielenie) | `/tasks/:id` | osoby przypisanej, kierownika, administratora |
| Nowe zadanie | `/tasks/new` | kierownika, administratora |
| Edycja zadania | `/tasks/:id/edit` | kierownika, administratora |
| Lista wszystkich zadań | `/tasks` | administratora |
| Lista użytkowników | `/users` | administratora |
| Nowy użytkownik | `/users/new` | administratora |

Okna dialogowe to potwierdzenie usunięcia oraz okno usuwania projektu z wyborem projektu, do którego trafią niezakończone zadania.

#### Nawigacja z zachowaniem stanu

- Nawigację obsługuje Angular Router. Pasek u góry ekranu prowadzi do głównych sekcji, a widoczne w nim odnośniki zależą od roli.
- Stan ekranu jest zapisany w adresie: identyfikator projektu lub zadania jest częścią ścieżki (`/projects/5`), a nowe zadanie dostaje projekt w parametrze (`/tasks/new?projectId=5`). Dzięki temu odświeżenie strony, przycisk „wstecz” albo otwarcie linku przenosi dokładnie w to samo miejsce.
- Po zapisaniu zmian użytkownik wraca do właściwego ekranu, np. po utworzeniu projektu od razu otwierają się jego szczegóły.
- Strażnicy tras (`authGuard`, `roleGuard`) przekierowują niezalogowanego użytkownika do logowania i nie wpuszczają na ekrany niedostępne dla jego roli.
- Dane pobrane z serwera są przechowywane w serwisach (sygnały Angulara), więc przejście między ekranami nie czyści stanu aplikacji.

#### Trwałość danych

- Wszystkie dane (użytkownicy, projekty, zadania, tagi, komentarze) są zapisywane w relacyjnej bazie MySQL przez Spring Data JPA, więc po ponownym uruchomieniu serwera lub aplikacji nic nie ginie.
- Token logowania jest zapisany w `localStorage` przeglądarki. Po zamknięciu i ponownym otwarciu aplikacji użytkownik pozostaje zalogowany, dopóki token jest ważny.
- Service Worker przechowuje pliki aplikacji na urządzeniu, więc zainstalowana PWA uruchamia się szybko, nawet przy słabym połączeniu.

#### Obsługa błędów

- **Backend**: klasa `GlobalExceptionHandler` przechwytuje wyjątki i zamienia je na odpowiedzi z właściwym kodem HTTP i komunikatem, np. 400 (błędne dane, z listą błędnych pól), 401 (złe dane logowania), 403 (brak uprawnień), 404 (brak obiektu), 409 (konflikt, np. zajęta nazwa użytkownika albo próba usunięcia osoby, która ma przypisane zadania). Błędy bazy danych, np. naruszenie ograniczeń, też mają osobną obsługę. Każdy inny, nieprzewidziany wyjątek daje kod 500 z ogólnym komunikatem, a jego szczegóły trafiają tylko do logu serwera.
- **Frontend**: każdy serwis ma sygnał `errorMessage`, a ekran pokazuje jego treść w wyróżnionym polu. Jeśli serwer zwrócił komunikat, wyświetlany jest właśnie on. W pozostałych przypadkach, także przy braku połączenia z siecią, pojawia się ogólny komunikat, np. „Could not load the projects”. Ekran logowania odróżnia błędną nazwę użytkownika lub hasło (kod 401) od braku połączenia z serwerem.
- Gdy serwer odpowie kodem 401 (np. token wygasł), interceptor `authInterceptor` wylogowuje użytkownika i przenosi go do ekranu logowania.

### 3.2. Wymagania niefunkcjonalne

#### Responsywność interfejsu

- Aplikacja była projektowana najpierw z myślą o telefonie (mobile first). Treść jest wyśrodkowana i ma ograniczoną szerokość (`max-width: 600px`), więc na telefonie wypełnia ekran, a na komputerze nie rozciąga się na całą szerokość.
- Układ opiera się na Flexboksie i CSS Grid (z zawijaniem elementów), a pola formularzy zajmują całą dostępną szerokość.
- Przyciski mają co najmniej 44 px wysokości, żeby łatwo było trafić w nie palcem.
- Strona ma znacznik `viewport`, więc przeglądarka mobilna nie pomniejsza jej jak wersji na komputer.

#### Zgodność z Material Design 3

Interfejs jest zbudowany z komponentów Angular Material, które realizują specyfikację Material Design 3. Motyw (kolory, typografia, kształty) jest zdefiniowany w pliku `material-theme.scss` funkcją `mat.theme()`. Zgodnie z zasadami M3 główna akcja formularza to przycisk wypełniony (`mat-flat-button`), a pozostałe to przyciski z obramowaniem (`mat-stroked-button`). Wygląd okien dialogowych jest ujednolicony z kartami w globalnym pliku stylów.

#### Czytelny i modularny kod

- Backend ma budowę warstwową (kontroler, serwis, repozytorium), a dane przechodzą przez API wyłącznie jako obiekty DTO, mapowane przez MapStruct.
- Uprawnienia są opisane deklaratywnie (`@PreAuthorize`) bezpośrednio przy endpointach, a reguły bardziej złożone wydzielono do klas `ProjectSecurity` i `TaskSecurity`.
- Frontend jest podzielony na samodzielne komponenty (osobny folder dla każdego ekranu) i serwisy odpowiedzialne za komunikację z API. Wspólne elementy, np. okno potwierdzenia, są używane na wielu ekranach.
- Kod jest formatowany przez Prettier, a nazwy klas i metod opisują, co robią.

#### Ograniczenie niepotrzebnych operacji w głównym wątku

- Zapytania do serwera są asynchroniczne (`HttpClient` i RxJS), więc interfejs nie blokuje się w czasie oczekiwania na odpowiedź.
- Wszystkie cięższe operacje (filtrowanie danych, sprawdzanie uprawnień, przenoszenie zadań przy usuwaniu projektu) wykonuje serwer, a przeglądarka tylko wyświetla wynik.
- Stan jest przechowywany w sygnałach, więc Angular odświeża tylko te fragmenty ekranu, których dane się zmieniły. Wartości pochodne (`computed`), np. liczba pozostałych zadań, są przeliczane tylko wtedy, gdy zmienią się dane wejściowe.
- Pętle `@for` w szablonach mają klucz `track` (identyfikator obiektu), więc po zmianie listy przebudowywane są tylko zmienione elementy.

#### Odporność na zmianę konfiguracji urządzenia

W aplikacji przeglądarkowej zmiana konfiguracji (obrót ekranu, zmiana rozmiaru okna) nie restartuje aplikacji tak jak w Androidzie. Układ tylko dopasowuje się do nowego rozmiaru dzięki responsywnym stylom, a stan przechowywany w serwisach pozostaje bez zmian. Nawet pełne przeładowanie strony nie powoduje utraty danych: adres zawiera informację, który ekran i który obiekt był otwarty, token logowania jest w `localStorage`, a dane są ponownie pobierane z serwera.

#### Podstawowe mechanizmy ochrony danych

- **Uwierzytelnianie**: logowanie zwraca token JWT podpisany kluczem serwera, a własny filtr `JwtAuthFilter` sprawdza go przy każdym zapytaniu.
- **Autoryzacja**: każdy endpoint ma regułę `@PreAuthorize`. Użytkownik widzi tylko projekty, do których należy, i tylko zadania, do których ma prawo. Interfejs dodatkowo ukrywa przyciski i ekrany niedostępne dla danej roli.
- **Hasła** są zapisywane w bazie wyłącznie jako skrót BCrypt.
- **Brak wycieku danych**: API zwraca obiekty DTO, a nie encje, więc np. hasło użytkownika nigdy nie opuszcza serwera. Przy nieprzewidzianym błędzie serwer odsyła tylko ogólny komunikat, bez szczegółów technicznych (np. treści zapytań SQL czy nazw klas).
- **Konfiguracja**: dane dostępowe do bazy i hasło administratora są podawane w zmiennych środowiskowych, a nie zapisane w kodzie.
- **Kontener Docker** uruchamia aplikację jako zwykły użytkownik, a nie jako root.

#### Zgodność z zasadami dostępności

- Komponenty Angular Material mają wbudowaną obsługę dostępności: role ARIA, obsługę klawiatury i widoczny fokus.
- Przyciski z samą ikoną mają opis `aria-label` (np. „Logout”, „Remove member”, „Delete user …”), który odczytuje czytnik ekranu. Logo ma tekst alternatywny (`alt`).
- Pola formularzy mają etykiety (`mat-label`), a komunikaty o błędach są wyświetlane jako tekst przy polu, a nie tylko kolorem.
- Kolory pochodzą z palety motywu Material Design 3, która jest dobrana pod kątem odpowiedniego kontrastu tekstu i tła.
- Duże obszary dotyku (przyciski o wysokości co najmniej 44 px) ułatwiają obsługę osobom z mniejszą precyzją ruchów.

### 3.3. Możliwość rozbudowy aplikacji

Budowa aplikacji ułatwia dodawanie nowych funkcji:
- nowy obiekt w systemie wymaga dodania encji, repozytorium, serwisu, kontrolera i DTO według tego samego schematu, bez zmian w istniejącym kodzie,
- nowe uprawnienia dopisuje się jako regułę `@PreAuthorize` albo metodę w klasach `ProjectSecurity` i `TaskSecurity`,
- nowy ekran to kolejny samodzielny komponent i wpis w `app.routes.ts`, a gotowe serwisy, strażnicy i okna dialogowe można wykorzystać ponownie,
- oddzielenie frontendu od backendu przez REST API pozwala w przyszłości dodać innego klienta (np. natywną aplikację mobilną) bez zmian na serwerze.

Naturalne kierunki rozbudowy to funkcje wymienione w punkcie 1.4: tablica Kanban, powiadomienia, załączniki, zarządzanie tagami oraz praca offline.

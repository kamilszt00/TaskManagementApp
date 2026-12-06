# Session notes

Where we stopped and how to continue. Update at the end of each session.
The task list itself is in `task-management-checklist.md` (Part 1 = essential for the frontend).

## How we work
- The student writes the code. Claude is the mentor: explains, gives hints, reviews.
- Since 2026-11-28 a faster mode: Claude says what to do step by step (file, what to add, which existing code to copy from), without showing code. For repetitive parts (copying a page or a service method) the student often asks Claude to write it; then Claude writes it and explains what is different from the copied code.
- "check" means: read the diff, compile, run the tests, then say what is right and what to fix.

## Session 2026-12-04: is the project enough for the engineering thesis?
Claude's verdict: a good base, not enough as it is. Strong: full stack (Spring Boot 4 + Angular 22 PWA), JWT, role rules with `@PreAuthorize` + `ProjectSecurity`/`TaskSecurity`, Docker, CI, diagrams and `wstep.tex` (10 pages) reusable in the thesis. Weak: the topic is a common CRUD task manager with no "own" part; PWA has no offline data (`ngsw-config.json` has no `dataGroups`); tests are thin (23 unit, frontend only "should create"); no Flyway (`ddl-auto=update`), no pagination, no OpenAPI; services return `ResponseEntity`; `getReferenceById` without checks (bad id → 500); `createdAt` sent by the client. Update the same day: the thesis will be a plain web app, PWA is dropped (it was only for the mobile course), so offline-first is out. Suggested main extension: real-time team work (WebSocket live updates + in-app/e-mail notifications + task activity history), optionally a Kanban board; plus engineering fixes. Student must ask the supervisor whether a course project may be the thesis base.

## Session 2026-12-03: checked wstep.md against the code
Fixed in `wstep.md`: `@Future` → `@FutureOrPresent`, MapStruct is 1.7 beta, CI builds and tests only the backend (the frontend is built locally and copied to `static` by `deploy.sh`), `GET /user/{id}` is not used by the frontend.
Then, at the student's request, Claude fixed the error-handling gaps in the code, so section 3.1 "Obsługa błędów" in `wstep.md` is now accurate:
- `GlobalExceptionHandler`: the catch-all 500 handler returns a general message and writes the real exception to the server log (`@Slf4j`, `log.error`)
- `GlobalExceptionHandler`: new handler for `InvalidUserRoleException`, returns 400 (e.g. a non-manager chosen as project manager)
- `task.service.ts`: `start()` sets `errorMessage` instead of `console.log`; `start()` and `complete()` use `err.error?.message ?? fallback` and clear the error on success
- The 2 failing specs are fixed: `task-card.spec.ts` and `project-details.spec.ts` got `provideRouter([])`, `provideHttpClient()`, `provideHttpClientTesting()` (like `task-details.spec.ts`); `TaskCard` also needs `fixture.componentRef.setInput('task', …)` because `task` is `input.required`
Backend tests: 23 passed. Frontend: build OK, all 17 tests pass.

### Do this first next time
- Commit the backend fixes (409 for duplicate user and for deleting a user in use, `GET /user/{id}` restricted, `UserServiceTest`, the error-handling fixes) together with `Docs/wstep.md`. `wstep.md` describes them, so they belong in the same commit.

### Later the same day: wstep.md checked again, frontend error messages
- All service `error:` handlers now use `err.error?.message ?? "old text"`, so the user sees the server's reason (e.g. why a reassign was refused)
- Login: 401 shows "Invalid username or password", anything else "Could not log in. Check your connection and try again." (before: the text was doubled in `login.html` and had `| status` at the end)
- Login and task list show errors in the same red box as the other pages (`login-error`, `task-error`)
- `wstep.md`: validation text says messages appear at the main fields only (task forms have a `mat-error` only for the title); added the general 500 message to "Obsługa błędów" and "Brak wycieku danych"
Frontend build OK, 17 tests pass.

### wstep.md → wstep.tex
`Docs/wstep.tex` was generated from `wstep.md` (article class like `opis_projektu.tex`, pdflatex, tables with `xltabular` + `booktabs`, `\RR`/`L` column types, `\texttt` with `\allowbreak` after `/` so paths wrap). It compiles with no errors, 10 pages; `Docs/wstep.pdf` is the build. From now on `wstep.tex` is the source: the student reviews the PDF and says what to change, Claude edits the `.tex` by hand (do not regenerate it from the `.md`). `wstep.md` is now only the old draft.

Section 4 "Diagram architektury" (end of `wstep.tex`, starts on a new page): TikZ figure `fig:architektura` with the client group (Router, Service Worker, `localStorage`, components → services → `HttpClient` + interceptor), the server group (`JwtAuthFilter` → controllers → services → repositories, side boxes `static`, `GlobalExceptionHandler`, MapStruct) and MySQL. Solid arrows = request path, dashed = helpers. Placed at the end only for now; the student will say where it goes.

Section 5 "Diagram przypadków użycia" (after the architecture, new page): TikZ figure `fig:przypadki-uzycia`. Actors Pracownik, Kierownik, Administrator with generalization (Kierownik → Pracownik, Administrator → Kierownik), because the `@PreAuthorize` rules give the manager everything the employee can do in their projects and the admin everything in all projects. 6 employee, 6 manager and 7 admin use cases; "Przenieś niezakończone zadania" is «extend» of "Usuń projekt". Ellipse labels use manual `\\` line breaks (automatic wrapping hyphenated words); actor links are on the background layer so they pass behind the actor names.

Section 6 "Diagram bazy danych" (new page): TikZ ER figure `fig:baza-danych`, drawn from `Docs/task_api_db.png` (IntelliJ export) and checked against the JPA entities (`ddl-auto=update`). 5 tables + 2 link tables with composite PK; marks PK, FK, UQ (email); relations labelled 1/N only (FK names are in the tables). Tables use the `\dbtable{name}{rows}` macro with the `db` style (`rectangle split`, shapes.multipart), defined in the preamble. No database access was needed.

Section 7 "Zrzuty ekranu" (new page): the student's iPhone screenshots (installed PWA) from `Docs/pics/`, 11 images in 4 figures of `subfigure`s (`subcaption`), via the `\shot{file}` macro (height 8.6cm, thin frame). Still missing from the course list: Git repo link.

Section 9 "Testy": backend unit tests table (Task 12, Project 3, User 8 = 23, run again 2026-12-03, all pass), frontend 17 tests in 16 files (honest: only "should create"-level), manual test table with 22 scenarios, bugs found and fixed, summary. The manual table has no result column any more (student's choice): one sentence under it says all scenarios passed, and 9.4 lists the bugs found earlier. The student should still click through any scenario not checked yet (e.g. 11, 19, 22) before handing in.

Style/logic pass over the whole `wstep.tex` (38 fixes): passwords are "skrót BCrypt", never "szyfrowane"; reassign goes to "innej osobie" (backend does not check membership); delete user reason covers projects without a manager; task deletion also has a confirmation dialog; "zarządzanie tagami" is not in 1.4, so it is named separately (no tag endpoints exist); JWT key listed with the secrets; e-mail is unique, password is not; frontend specs cover every screen except project-create. Copy before the pass: scratchpad `wstep.before-style.tex`.

All tables have a thin grey line between rows: `\rowsep` (needs `colortbl`, defined in the preamble). New tables should put `\rowsep` between data rows too.

Section 8 "Instalacja i uruchomienie": requirements, `.env` keys, `deploy.sh`, Docker (network `task-net`, `task-mysql` with `MYSQL_DATABASE`/`MYSQL_USER`, `docker build`, `task-app` with `--env-file .env -e DB_HOST=task-mysql --restart on-failure`), cloudflared quick tunnel, PWA install on iPhone and Android. The Docker steps were tested on throwaway containers (`tm-doctest-*`, removed afterwards): tables and admin created, `/` and `/projects` 200, login 200. Note: the README lists the login endpoint as `/auth/login`, the real one is `POST /authenticate`. `JWT_SECRET` must be at least 32 bytes (`Keys.hmacShaKeyFor`). `Docs/pics/edit_proj` (no extension) is a duplicate of `editproj.jpg` and unused.

## Session 2026-12-02: documentation
Claude wrote `Docs/wstep.md` (in Polish) at the student's request: 1) goal and scope, 2) technologies and libraries, 3) functional and non-functional requirements, each mapped to the project. Weak points it describes carefully: network errors only show a generic message (status 0 is not detected), user edit exists only in the API, accessibility relies mostly on Material plus a few `aria-label`s.

## Session 2026-11-29

### Finished: Part 1 is complete
This session the student asked Claude to write the tasks, then tested each one in the browser.
- **Delete user** (`a973e52`): `UserService.deleteUser` (reloads all three role lists), trash icon per row inside the `sections` loop, `ConfirmDialog`. The button is hidden on your own row: `AuthService.username` reads the `sub` claim of the JWT (decoding moved into a private `payload` computed, shared with `role`)
- **Create project** (`75ed8d8`): `CreateProjectRequest` in `project.model.ts`, `ProjectService.createProject` (POST, opens the new project by the returned id), page `project-create` on `projects/new` (ADMIN, placed before `projects/:id`), manager `mat-select` from `userService.managers()`, `createdAt: new Date().toISOString()` sent by the client. New project button on the list (admin only)
- **Delete / merge project** (not committed yet at the time of writing): new `ProjectDeleteDialog` (like `ConfirmDialog`, but with a project dropdown, closes with the target id or null), `ProjectService.deleteProject` (DELETE with `{params: {projectId}}`, then back to `/projects`), `otherProjects` computed and admin-only button on project details
- **Phone routes** (not committed yet): `/projects`, `/projects/**`, `/users`, `/users/**` in `permitAll()` and `WebController`. Tested with the Spring build

### Things learned this session
- `ng serve` can miss a new file in a new folder ("Could not find template file") if it rebuilt between the `.ts` and the `.html` being created. Restart `ng serve` (or touch the `.ts`).
- Navigating from `/projects/5` to `/projects/3` reuses the same component instance, so the constructor does not run again and `snapshot` keeps the old id. That's why delete project goes back to the list.
- Passing a signal into a dialog (`data: {projects: this.otherProjects}`) lets the dialog update when data that was still loading arrives.
- `[mat-dialog-close]="value"` closes a dialog with any value, not only `true`/`false`. Clicking outside gives `undefined`.

### Then continue with Part 2 of the checklist
Suggested order: the "Must have" backend fixes (start with `createProject` setting `createdAt` on the server, then the `deleteProject` items and `updateUser`), then the 2 failing specs and the behaviour tests (weakest requirements row), then the README.

## Conventions
- Forms: main action is `type="submit" mat-flat-button`; every other button is `type="button" mat-stroked-button` (a button without a type submits the form)
- Buttons at least 44px high, errors in the red box, dialog look set in `styles.css`
- Path id: `paramMap`. After the `?`: `queryParamMap`
- `roleGuard` must be called in the routes: `roleGuard(['ADMIN'])`. Without parentheses it compiles but lets everyone in
- An empty `mat-select` does not open, so use `<mat-option disabled>` inside `@empty`

## Backend limits to remember
- `updateUser` (`PUT /user/{id}`) is fixed, but it is a full replace: every field including the password is required. The frontend does not call it.
- Create/edit task: at least one tag id is required and no endpoint lists tags; `dueDate` cannot be edited
- Reassign: the backend refuses completed tasks and the same user, and does not check that the user is a project member
- Edit project: a multi-line description is rejected, so use a single-line input
- Users list: one request per role, returns only id and username
- `GET /user/{id}`: only ADMIN or the user themselves (403 otherwise). The frontend does not call it
- Create user with a duplicate username or email: 409 with a message, shown in the error box. `updateUser` does not check this yet (a duplicate email there still gives the generic 400)
- Delete user: 409 with a message while they manage a project or have any task (even completed). Memberships are removed automatically. There is no endpoint to change a project's manager, so a manager can only be deleted after their projects are
- Delete project: `projectId` is optional. Without it every task of the project is deleted; with it unfinished tasks move there and completed ones are deleted
- Choosing a non-manager as project manager returns 400 with "User is not a manager"

## Tests
All pass as of 2026-12-03 (frontend 17, backend 23). Most frontend specs only check "should create"; behaviour tests are next on the checklist.

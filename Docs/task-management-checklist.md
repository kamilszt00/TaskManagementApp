# Task Management App: Remaining Work

Part 1 is what the frontend needs to work for all three roles. Part 2 is everything else, grouped by the original priority.

# Part 1: Essential for a functional frontend

### Manager frontend
- [x] "New task" leftover: reset the old error message when the form opens
- [x] Task details: delete (with a confirmation dialog)
- [x] Task details: reassign (dropdown of project members)
- [x] Task details: edit
- [x] Edit project: name and description

### Admin frontend
- [x] Users page: list users (admin only, with a Users link in the toolbar)
- [x] Users page: create user (username, email, password, role)
- [x] Users page: delete user
- [x] Create project: name, description, manager dropdown (`GET /user?role=MANAGER`)
- [x] Delete project, with confirmation
- [x] Merge projects, with confirmation (same endpoint and dialog as delete, so do both together)

### Needed on the phone
- [x] Add `/projects`, `/projects/**`, `/users` and `/users/**` to `permitAll()` (`SecurityConfig.java:41`) and to `WebController`'s `@GetMapping` (`WebController.java:9`). `/tasks/**` is already there and covers `tasks/new` and `tasks/:id/edit`

---

# Part 2: The rest

## A. Must have for the deadline

### Backend
- [x] `createProject`: set `createdAt` on the server (column is `nullable = false`, nothing sets it, so creation fails with 400 unless the client sends it)
- [x] `deleteProject`: decide delete vs. merge (currently `projectId` to reassign is required, so there is no plain delete; make it optional or add a separate merge endpoint)
- [x] `deleteProject`: check that moved incomplete tasks are not deleted along with the rest (`findAllByProject` runs after the reassignment)
- [x] `deleteProject`: return type is `ResponseEntity<ProjectResponse>` but it returns 204 with no body
- [x] Fix `updateUser`: modify the existing entity instead of creating a new one (currently saves the password unencoded and drops task/comment relations)
- [x] `deleteUser`: handle users who manage projects, are project members, or have tasks (currently fails with a generic 400)
- [x] `createUser`: return a clear error for a duplicate email instead of the generic 400
- [x] `GET /user/{id}`: restrict access (any logged-in user can read any user's email and task titles)
- [x] `createProject`: remove the duplicate manager lookup (`getReferenceById` + `findById`)

### Running on the phone
- [ ] Full test on the phone through `deploy.sh` and a tunnel, with all three roles
- [ ] Demo setup:
  - [ ] Test accounts for employee, manager, and admin
  - [ ] Plan for running Spring, the database, and the tunnel on the laptop during the presentation

## Requirements table gaps (checked 2026-11-28)

The course table is written for Kotlin/Android. The professor accepted a Java + Angular PWA version that matches each row.

Already covered: language (Java 21, TypeScript), environment (IntelliJ, Angular CLI, PWA instead of Android), architecture (backend in layers controller → service → repository with DTOs and MapStruct; frontend components = View, services with signals = ViewModel), Material Design 3 (Angular Material M3 theme), database (MySQL), network (REST, `HttpClient` + `authInterceptor` instead of Retrofit), asynchronous code (RxJS `Observable` instead of Flow), state (signals in services), navigation (Angular Router with `authGuard`/`roleGuard`), Git (commit history, GitHub Actions CI).

### Testing (weakest row)
- [x] Fix the 2 failing specs: `task-card.spec.ts` and `project-details.spec.ts` need router and HTTP providers like `task-details.spec.ts`
- [ ] UI tests that check behaviour, not only "should create":
  - [ ] Login form is invalid when empty
  - [ ] `roleGuard` sends an EMPLOYEE away from `/users`
  - [ ] Reassign button is hidden for a completed task
- [ ] Backend unit tests for `UserService` and `AuthService` (`UserServiceTest` started: `createUser`, `updateUser`, `deleteUser`)

### Settings storage
- [ ] One user setting kept in `localStorage`, e.g. a dark/light theme switch in the toolbar (now only the JWT is stored, which is a weak fit for this row)

### Error handling and security
- [x] `GlobalExceptionHandler`: the catch-all `Exception` handler sends `ex.getMessage()` with a 500, which exposes internal details; return a general message instead
- [x] Handler for `InvalidUserRoleException` (assigning a non-manager to a project returns 500)
- [ ] Network errors in the frontend: when the server can't be reached (`err.status === 0`), show "No connection to the server" instead of the fallback text
- [x] `TaskService.start()` only does `console.log` on error, so the user sees nothing; `complete()` reads `err.error.message` without `?.` (empty error box on a network error)

### Documentation
- [ ] Rewrite `README.md`: it describes only the old backend API, the endpoint table is incomplete, nothing about the frontend, and the code blocks are broken (`\`\`\``)
- [ ] Run instructions: environment variables (`DB_HOST`, `DB_USER`, …), building the frontend into `static/`, Docker
- [ ] Architecture description: the layers, the MVVM mapping, how JWT authentication works
- [ ] Functional docs: what EMPLOYEE, MANAGER and ADMIN can see and do
- [ ] Security decisions: token storage in `localStorage`, stateless JWT logout, 401 vs 403
- [ ] Requirements table: each Kotlin requirement next to its Java/PWA equivalent (the "Already covered" list above), for the professor
- [ ] Functional and non-functional requirements (second table), one line each on how the app meets them:
  - CRUD: tasks, projects, users (after Part 1); validation: `Validators` + `mat-error` in forms, `@Valid` on the backend; 11 screens; navigation with ids in the URL; data persisted in MySQL, login kept in `localStorage`
  - Main thread: all HTTP is asynchronous (RxJS), nothing heavy is computed in the browser
  - Configuration change: the state is rebuilt from the URL and `localStorage`, so rotation and refresh keep the user on the same screen (needs the phone routes fix from Part 1)
  - Accessibility: `aria-label` on icon-only buttons, `alt` on the logo, status shown as text next to the icon, M3 theme contrast

## B. Should have

- [ ] Handler for `MethodArgumentTypeMismatchException`, returning 400
- [ ] Visual polish of the project list card
- [ ] Visual polish of the project details card
- [ ] Task details card: remove duplicate rows (Status, Task Title)
- [ ] Task details: show Delete only to the manager of this project (`canManage()` checks the role only; another project's manager sees the button and gets the error box)
- [ ] Format `dueDate` with the `date` pipe
- [ ] Readable statuses ("In progress" instead of `IN_PROGRESS`)
- [ ] Error and success messages as snackbars
- [ ] Footer at the bottom of the screen
- [ ] Check every page in the phone-sized device toolbar
- [ ] Remove debug leftovers ("Logged in" text, `console.log` calls)
- [ ] Commit and push both projects to Git

## C. For the final thesis version

- [ ] Ask the instructor which requirements from the requirements table are mandatory
- [ ] Frontend unit tests for the services (the guard and UI tests are in "Requirements table gaps")
- [ ] Show names instead of ids in details (project name, assignee username)

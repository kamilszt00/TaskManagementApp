# Session notes

Where we stopped and how to continue. Update at the end of each session.
The task list itself is in `task-management-checklist.md` (Part 1 = essential for the frontend).

## How we work
- The student writes the code. Claude is the mentor: explains, gives hints, reviews.
- Since 2026-11-28 a faster mode: Claude says what to do step by step (file, what to add, which existing code to copy from), without showing code. For repetitive parts (copying a page or a service method) the student often asks Claude to write it; then Claude writes it and explains what is different from the copied code.
- "check" means: read the diff, compile, run the tests, then say what is right and what to fix.

## Last session: 2026-11-29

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

### Do this first next time
- Commit Delete/merge project, the phone routes and the `Docs` changes if they are still uncommitted.

### Then continue with Part 2 of the checklist
Suggested order: the "Must have" backend fixes (start with `createProject` setting `createdAt` on the server, then the `deleteProject` items and `updateUser`), then the 2 failing specs and the behaviour tests (weakest requirements row), then the README.

## Conventions
- Forms: main action is `type="submit" mat-flat-button`; every other button is `type="button" mat-stroked-button` (a button without a type submits the form)
- Buttons at least 44px high, errors in the red box, dialog look set in `styles.css`
- Path id: `paramMap`. After the `?`: `queryParamMap`
- `roleGuard` must be called in the routes: `roleGuard(['ADMIN'])`. Without parentheses it compiles but lets everyone in
- An empty `mat-select` does not open, so use `<mat-option disabled>` inside `@empty`

## Backend limits to remember
- `updateUser` (`PUT /user/{id}`) still saves the password unhashed and creates a new entity (Part 2 of the checklist). Create user is fixed (`5b3be26`). The frontend does not call `PUT /user`, so it does not block anything.
- Create/edit task: at least one tag id is required and no endpoint lists tags; `dueDate` cannot be edited
- Reassign: the backend refuses completed tasks and the same user, and does not check that the user is a project member
- Edit project: a multi-line description is rejected, so use a single-line input
- Users list: one request per role, returns only id and username
- Create user with a duplicate email, or delete a user who is still in use: generic 400, so show our own message
- Create project: the client sends `createdAt` in UTC (until fixed on the server); a client clock ahead of the server could fail `@PastOrPresent`
- Delete project: `projectId` is required, so it is really a merge; unfinished tasks move, completed ones are deleted
- Assigning a non-manager to a project returns 500 (`InvalidUserRoleException` has no handler)

## Known test failures (old, not caused by this work)
`task-card.spec.ts` and `project-details.spec.ts`: "No provider found for ActivatedRoute". They need router and HTTP providers like in `task-details.spec.ts`. Last run (2026-11-29): 15 passed, 2 failed.

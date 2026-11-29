# Session notes

Where we stopped and how to continue. Update at the end of each session.
The task list itself is in `task-management-checklist.md` (Part 1 = essential for the frontend).

## How we work
- The student writes the code. Claude is the mentor: explains, gives hints, reviews.
- Since 2026-11-28 a faster mode: Claude says what to do step by step (file, what to add, which existing code to copy from), without showing code. For repetitive parts (copying a page or a service method) the student often asks Claude to write it; then Claude writes it and explains what is different from the copied code.
- "check" means: read the diff, compile, run the tests, then say what is right and what to fix.

## Last session: 2026-11-28

### Finished (6 checklist items)
- **Reassign** (`c8a14ce`): `TaskService.reassignTask` (PATCH with `{params: {userId}}`); on task details a Reassign button (hidden for completed tasks) loads the members on click, then a `mat-select` with the current assignee disabled, Save/Cancel
- **Edit task** (`12fa53e`): `UpdateTaskRequest` (no `dueDate`), `TaskService.updateTask` (PUT), page `task-edit` on `tasks/:id/edit`, form filled by `effect()` from `selectedTask()`, Edit button on task details
- **Edit project** (`ed3b5a8`): `UpdateProjectRequest`, `ProjectService.updateProject` (PATCH), page `project-edit` on `projects/:id/edit`, single-line inputs, `effect()` from `selectedProject()`, Edit project button on project details
- **List users** (`e97cb5f`): `loadManagers`/`loadAdmins` in `userService.ts`, page `user-list` on `/users` (ADMIN only) built from a `sections` array (one card per role), Users link in the toolbar
- **Create user** (not committed yet at the time of writing): `UserRole` and `CreateUserRequest` in `user.model.ts`, `UserService.createUser` (POST, own error message), page `user-create` on `users/new`, New user button on the Users page
- Fixes: `loadTask` error fallback (`err.error?.message ?? ...`), silent error in `loadEmployees`

### Things the student learned this session
- `effect(() => {...})` re-runs when a signal it reads changes; used to fill an edit form once the async data arrives. Guard: `if (!task || task.id !== this.taskId) return;` because the service (and its signal) is shared between pages.
- `patchValue` fills only the listed controls; `join(',')` is the opposite of `split(',')`.
- Query params: `httpClient.patch(url, null, {params: {userId}})` = `@RequestParam` on the client side.
- `err.error?.message ?? "fallback"`: a 403 or a 500 without a handler has no `message`.
- Parallel requests must not clear each other's error: reset `errorMessage` once in the page constructor, not in every `next`.
- Passing a signal without `()` (`users: this.userService.employees`) passes the signal itself, like a `Supplier` in Java.
- A union type (`"EMPLOYEE" | "MANAGER" | "ADMIN"`) is the TS version of an enum that travels as a string.

### Do this first next time
- Commit Create user and the `Docs` changes if they are still uncommitted.

### Then continue with (5 checklist items left in Part 1, 4 pieces of work)
1. **Delete user** on the Users page: one delete button per row (write it once, inside the `sections` loop), `ConfirmDialog` like `onDelete()` in `task-details.ts`, `DELETE /user/{id}`, then reload the lists. A user still in use returns a generic 400, so use our own message.
2. **Create project**: name, description, manager dropdown from `userService.managers()` (`loadManagers()` already exists). The client must send `createdAt`.
3. **Delete / merge project**: one endpoint (`projectId` of the target project is required), one dialog with a project dropdown. Unfinished tasks move, completed ones are deleted.
4. **Phone**: add `/projects`, `/projects/**`, `/users` and `/users/**` to `permitAll()` (`SecurityConfig.java:41`) and `WebController`'s `@GetMapping` (`WebController.java:9`). `/tasks/**` already covers the new task pages. No clash with the API: the API paths are singular (`/project/...`, `/user/...`, `/task/...`), the page paths are plural.

After Part 1: Part 2 of the checklist (polish, and backend fixes like `updateUser`). Deadline for the frontend was end of November 2026.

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
- Create project: the client must send `createdAt` (until fixed on the server)
- Delete project: `projectId` is required, so it is really a merge; unfinished tasks move, completed ones are deleted
- Assigning a non-manager to a project returns 500 (`InvalidUserRoleException` has no handler)

## Known test failures (old, not caused by this work)
`task-card.spec.ts` and `project-details.spec.ts`: "No provider found for ActivatedRoute". They need router and HTTP providers like in `task-details.spec.ts`. Last run (2026-11-28): 15 passed, 2 failed.

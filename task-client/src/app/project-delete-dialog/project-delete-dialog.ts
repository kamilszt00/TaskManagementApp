import {Component, inject, Signal} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogModule} from '@angular/material/dialog';
import {MatButton} from '@angular/material/button';
import {FormControl, ReactiveFormsModule, Validators} from '@angular/forms';
import {MatFormField, MatLabel} from '@angular/material/input';
import {MatOption, MatSelect} from '@angular/material/select';
import {Project} from '../project.model';

export interface ProjectDeleteDialogData {
  projectName: string;
  // A signal, not a plain array: the projects may still be loading when the dialog opens
  projects: Signal<Project[]>;
}

// What Delete closes the dialog with. targetProjectId null: delete the unfinished tasks too
export interface ProjectDeleteDialogResult {
  targetProjectId: number | null;
}

// Option value for "do not move the tasks, delete them"
const DELETE_ALL = 'deleteAll';

// Like ConfirmDialog, but it closes with a ProjectDeleteDialogResult (or null on Cancel)
@Component({
  imports: [MatDialogModule, MatButton, ReactiveFormsModule, MatFormField, MatLabel, MatSelect, MatOption],
  selector: 'app-project-delete-dialog',
  styleUrl: './project-delete-dialog.css',
  templateUrl: './project-delete-dialog.html',
})
export class ProjectDeleteDialog {
  data = inject<ProjectDeleteDialogData>(MAT_DIALOG_DATA);
  readonly deleteAll = DELETE_ALL;
  targetProject = new FormControl<number | typeof DELETE_ALL | null>(null, Validators.required);

  get result(): ProjectDeleteDialogResult {
    const value = this.targetProject.value;
    return {targetProjectId: value === DELETE_ALL ? null : value};
  }
}

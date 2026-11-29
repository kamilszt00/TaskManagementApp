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

// Like ConfirmDialog, but it closes with the id of the chosen target project (or null on Cancel)
@Component({
  imports: [MatDialogModule, MatButton, ReactiveFormsModule, MatFormField, MatLabel, MatSelect, MatOption],
  selector: 'app-project-delete-dialog',
  styleUrl: './project-delete-dialog.css',
  templateUrl: './project-delete-dialog.html',
})
export class ProjectDeleteDialog {
  data = inject<ProjectDeleteDialogData>(MAT_DIALOG_DATA);
  targetProject = new FormControl<number | null>(null, Validators.required);
}

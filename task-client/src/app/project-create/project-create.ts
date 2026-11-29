import {Component, inject} from '@angular/core';
import {FormGroup, FormControl, ReactiveFormsModule, Validators} from '@angular/forms';
import {RouterLink} from '@angular/router';
import {MatButton} from '@angular/material/button';
import {MatInput} from '@angular/material/input';
import {MatFormField, MatError, MatLabel} from '@angular/material/input';
import {MatSelect, MatOption} from '@angular/material/select';
import {MatIcon} from '@angular/material/icon';
import {ProjectService} from '../project.service';
import {UserService} from '../userService';


@Component({
  imports: [ReactiveFormsModule, RouterLink, MatButton, MatInput, MatFormField, MatError, MatLabel, MatSelect, MatOption, MatIcon],
  selector: 'app-project-create',
  styleUrl: './project-create.css',
  templateUrl: './project-create.html',
})
export class ProjectCreate {
  projectService = inject(ProjectService);
  userService = inject(UserService);

  // Same limits as the columns in the backend's Project entity
  readonly maxNameLength = 35;
  readonly maxDescriptionLength = 255;

  projectCreateForm = new FormGroup({
    name: new FormControl('', {nonNullable: true, validators: [Validators.required, Validators.maxLength(this.maxNameLength)]}),
    description: new FormControl('', {nonNullable: true, validators: [Validators.required, Validators.maxLength(this.maxDescriptionLength)]}),
    // null until a manager is picked, so "required" keeps the button disabled
    managerID: new FormControl<number | null>(null, {validators: Validators.required}),
  })

  constructor() {
    this.projectService.errorMessage.set(null);
    this.userService.errorMessage.set(null);
    this.userService.loadManagers();
  }

  onSubmit() {
    const {name, description, managerID} = this.projectCreateForm.getRawValue();
    if (!managerID) return;
    this.projectService.createProject({
      name,
      description,
      managerID,
      // The backend requires createdAt but does not fill it in yet, so we send "now"
      createdAt: new Date().toISOString(),
    });
  }

}

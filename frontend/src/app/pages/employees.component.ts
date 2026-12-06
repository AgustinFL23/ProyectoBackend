import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { errorMessage } from '../core/error-message';
import { AdminEmployee, Role } from '../core/models';
import { FeedbackComponent, PageTitleComponent } from '../shared/feedback.component';

@Component({ selector: 'app-employees', standalone: true, imports: [CommonModule, ReactiveFormsModule, FeedbackComponent, PageTitleComponent], template: `
<app-page-title title="Empleados" description="Administra el personal, sus roles y el acceso al sistema." eyebrow="Equipo"/>
<app-feedback [loading]="loading()" [error]="error()" [success]="success()" (retry)="load()"/>
<section class="panel"><div class="toolbar"><div class="search-wrap"><span>⌕</span><input [value]="search()" (input)="search.set($any($event.target).value)" placeholder="Buscar por nombre o correo"></div><button class="button button-outline button-small" (click)="load()">Actualizar</button><button class="button button-primary" (click)="openNew()">＋ Nuevo empleado</button></div>
@if(!loading()&&!error()){<div class="table-scroll"><table><thead><tr><th>Empleado</th><th>Correo</th><th>Rol</th><th>Estado</th><th>Alta</th><th></th></tr></thead><tbody>@for(e of filtered();track e.idEmpleado){<tr><td><b>{{e.nombre}}</b>@if(isSelf(e)){<small class="mono"> · tú</small>}</td><td>{{e.email}}</td><td><span class="pill">{{e.rol==='GERENTE'?'Gerente':'Dependiente'}}</span></td><td><span class="pill" [class.pill-warn]="!e.activo">{{e.activo?'Activo':'Inactivo'}}</span></td><td>{{e.fechaCreacion|date:'shortDate'}}</td><td class="row-actions"><button class="text-action" (click)="edit(e)">Editar</button></td></tr>}</tbody></table>@if(!filtered().length){<div class="empty-state">No se encontraron empleados.</div>}</div>}</section>
@if(editing()){<div class="modal-backdrop"><section class="modal-card"><div class="modal-heading"><div><p class="eyebrow">Equipo</p><h2>{{editingId()?'Editar empleado':'Nuevo empleado'}}</h2></div><button class="close-button" (click)="editing.set(false)">×</button></div>
<form [formGroup]="form" (ngSubmit)="save()" class="form-grid" novalidate>
<label class="field span-2"><span>Nombre completo</span><input formControlName="nombre" maxlength="100"><small>{{err('nombre','El nombre es obligatorio (máximo 100 caracteres).')}}</small></label>
<label class="field span-2"><span>Correo electrónico</span><input type="email" formControlName="email" maxlength="100"><small>{{err('email','Ingresa un correo válido (máximo 100 caracteres).')}}</small></label>
<label class="field"><span>Rol</span><select formControlName="rol"><option value="">Selecciona un rol</option><option value="GERENTE">Gerente</option><option value="DEPENDIENTE">Dependiente</option></select><small>{{err('rol','Selecciona un rol.')}}</small></label>
<label class="field"><span>Contraseña {{editingId()?'(opcional)':''}}</span><input type="password" formControlName="password" autocomplete="new-password" maxlength="100" [placeholder]="editingId()?'Dejar vacío para conservarla':'Mínimo 8 caracteres'"><small>{{passwordError()}}</small></label>
<label class="field checkbox-field span-2"><input type="checkbox" formControlName="activo"><span>Empleado activo</span></label>
@if(editingId()&&editingSelf()){<p class="form-note span-2">No puedes desactivar tu propio usuario. El backend rechazará esa operación.</p>}
<div class="form-actions span-2"><button type="button" class="button button-outline" (click)="editing.set(false)">Cancelar</button><button class="button button-primary" [disabled]="saving()">{{saving()?'Guardando…':'Guardar empleado'}}</button></div>
</form></section></div>}
` })
export class EmployeesComponent {
  private api = inject(ApiService);
  private fb = inject(FormBuilder);
  auth = inject(AuthService);
  items = signal<AdminEmployee[]>([]);
  loading = signal(true);
  saving = signal(false);
  error = signal('');
  success = signal('');
  search = signal('');
  editing = signal(false);
  editingId = signal<number | null>(null);

  form = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(100)]],
    rol: ['' as Role | '', [Validators.required]],
    password: ['', [Validators.minLength(8), Validators.maxLength(100)]],
    activo: [true],
  });

  constructor() { this.load(); }

  filtered() {
    const q = this.search().trim().toLowerCase();
    return this.items().filter(e => `${e.nombre} ${e.email}`.toLowerCase().includes(q));
  }

  isSelf(employee: AdminEmployee) { return this.auth.user()?.idEmpleado === employee.idEmpleado; }
  editingSelf() { return this.editingId() === this.auth.user()?.idEmpleado; }

  load() {
    this.loading.set(true);
    this.error.set('');
    this.api.get<AdminEmployee[]>('/empleados').subscribe({
      next: data => { this.items.set(data); this.loading.set(false); },
      error: e => { this.error.set(errorMessage(e)); this.loading.set(false); },
    });
  }

  openNew() {
    this.editingId.set(null);
    this.form.controls.activo.enable({ emitEvent: false });
    this.form.controls.password.setValidators([Validators.required, Validators.minLength(8), Validators.maxLength(100)]);
    this.form.reset({ nombre: '', email: '', rol: '', password: '', activo: true });
    this.form.controls.password.updateValueAndValidity();
    this.editing.set(true);
  }

  edit(employee: AdminEmployee) {
    this.error.set('');
    this.api.get<AdminEmployee>(`/empleados/${employee.idEmpleado}`).subscribe({
      next: data => this.openEdit(data),
      error: e => this.error.set(errorMessage(e)),
    });
  }

  private openEdit(employee: AdminEmployee) {
    this.editingId.set(employee.idEmpleado);
    this.form.controls.password.setValidators([Validators.minLength(8), Validators.maxLength(100)]);
    this.form.reset({ nombre: employee.nombre, email: employee.email, rol: employee.rol, password: '', activo: employee.activo });
    this.form.controls.password.updateValueAndValidity();
    if (this.isSelf(employee)) this.form.controls.activo.disable({ emitEvent: false });
    else this.form.controls.activo.enable({ emitEvent: false });
    this.editing.set(true);
  }

  err(name: 'nombre' | 'email' | 'rol', message: string) {
    const control = this.form.controls[name];
    return control.touched && control.invalid ? message : '';
  }

  passwordError() {
    const control = this.form.controls.password;
    if (!control.touched || !control.invalid) return '';
    if (!this.editingId() && !control.value) return 'La contraseña es obligatoria para un empleado nuevo.';
    return 'La contraseña debe tener entre 8 y 100 caracteres.';
  }

  save() {
    this.form.markAllAsTouched();
    if (this.form.invalid) return;
    this.saving.set(true);
    this.error.set('');
    this.success.set('');
    const id = this.editingId();
    const value = this.form.getRawValue();
    const body: Record<string, unknown> = { nombre: value.nombre, email: value.email, rol: value.rol, activo: value.activo };
    if (!id || value.password) body['password'] = value.password;
    const request = id
      ? this.api.put<AdminEmployee>(`/empleados/${id}`, body)
      : this.api.post<AdminEmployee>('/empleados', body);
    request.subscribe({
      next: () => {
        this.saving.set(false);
        this.editing.set(false);
        this.success.set(id ? 'Empleado actualizado.' : 'Empleado creado.');
        this.load();
      },
      error: e => { this.saving.set(false); this.error.set(errorMessage(e)); },
    });
  }
}

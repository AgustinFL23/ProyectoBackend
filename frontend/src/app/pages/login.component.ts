import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { errorMessage } from '../core/error-message';

@Component({ selector: 'app-login', standalone: true, imports: [ReactiveFormsModule, RouterLink], template: `
<main class="auth-layout"><section class="auth-brand"><div class="brand-mark">P</div><p class="eyebrow">Gestión de papelería</p><h1>Todo en orden,<br>cada día.</h1><p>Inventario, ventas y operación de tu tienda en un solo lugar.</p><div class="brand-note">Una herramienta clara para el trabajo de todos los días.</div></section>
<section class="auth-panel"><div class="auth-card"><div class="mobile-brand"><span class="brand-mark">P</span><span>Papelería</span></div><p class="eyebrow">Bienvenido de nuevo</p><h2>Inicia sesión</h2><p class="muted">Ingresa con tu cuenta de empleado.</p>
@if (error()) { <div class="alert alert-error" role="alert">{{ error() }}</div> }
<form [formGroup]="form" (ngSubmit)="submit()" novalidate>
  <label class="field"><span>Correo electrónico</span><input type="email" formControlName="email" placeholder="nombre@papeleria.com" autocomplete="username"><small class="field-error">{{ fieldError('email') }}</small></label>
  <label class="field"><span>Contraseña</span><input type="password" formControlName="password" placeholder="Tu contraseña" autocomplete="current-password"><small class="field-error">{{ fieldError('password') }}</small></label>
  <button class="button button-primary button-wide" [disabled]="busy()">{{ busy() ? 'Validando…' : 'Entrar al sistema' }}</button>
</form><a class="forgot-link" routerLink="/recuperar">¿Olvidaste tu contraseña?</a></div><p class="auth-footer">Sistema de Gestión de Papelería</p></section></main>
` })
export class LoginComponent {
  private fb = inject(FormBuilder); private auth = inject(AuthService); private router = inject(Router);
  busy = signal(false); error = signal('');
  form = this.fb.nonNullable.group({ email: ['', [Validators.required, Validators.email]], password: ['', Validators.required] });
  fieldError(name: 'email' | 'password') { const c = this.form.controls[name]; if (!c.touched || c.valid) return ''; return name === 'email' ? 'Ingresa un correo válido.' : 'La contraseña es obligatoria.'; }
  submit() { this.form.markAllAsTouched(); if (this.form.invalid) return; this.busy.set(true); this.error.set(''); const { email, password } = this.form.getRawValue(); this.auth.login(email, password).subscribe({ next: () => { this.busy.set(false); void this.router.navigateByUrl('/'); }, error: (e: unknown) => { this.busy.set(false); this.error.set(errorMessage(e)); } }); }
}

@Component({ selector: 'app-recover', standalone: true, imports: [ReactiveFormsModule, RouterLink], template: `
<main class="auth-layout"><section class="auth-brand"><div class="brand-mark">P</div><p class="eyebrow">Acceso seguro</p><h1>Recupera el<br>acceso.</h1><p>Te enviaremos una contraseña temporal al correo asociado a tu cuenta.</p></section><section class="auth-panel"><div class="auth-card"><div class="mobile-brand"><span class="brand-mark">P</span><span>Papelería</span></div><p class="eyebrow">Recuperación de acceso</p><h2>Restablecer contraseña</h2><p class="muted">Ingresa el correo de tu cuenta.</p>
@if (error()) { <div class="alert alert-error" role="alert">{{ error() }}</div> } @if (success()) { <div class="alert alert-success" role="status">{{ success() }}</div> }
<form [formGroup]="form" (ngSubmit)="submit()" novalidate><label class="field"><span>Correo electrónico</span><input type="email" formControlName="email" placeholder="nombre@papeleria.com"><small class="field-error">{{ form.controls.email.touched && form.controls.email.invalid ? 'Ingresa un correo válido.' : '' }}</small></label><button class="button button-primary button-wide" [disabled]="busy()">{{ busy() ? 'Enviando…' : 'Solicitar recuperación' }}</button></form><a class="forgot-link" routerLink="/login">Volver al inicio de sesión</a></div><p class="auth-footer">Sistema de Gestión de Papelería</p></section></main>
` })
export class RecoverComponent {
  private fb = inject(FormBuilder); private auth = inject(AuthService);
  busy = signal(false); error = signal(''); success = signal('');
  form = this.fb.nonNullable.group({ email: ['', [Validators.required, Validators.email]] });
  submit() { this.form.markAllAsTouched(); if (this.form.invalid) return; this.busy.set(true); this.error.set(''); this.auth.recover(this.form.controls.email.value).subscribe({ next: (r) => { this.success.set(r.mensaje); this.busy.set(false); }, error: (e: unknown) => { this.error.set(errorMessage(e)); this.busy.set(false); } }); }
}

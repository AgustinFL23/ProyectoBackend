import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/auth.service';

@Component({ selector: 'app-shell', standalone: true, imports: [RouterOutlet, RouterLink, RouterLinkActive], template: `
<div class="app-layout"><aside class="sidebar" [class.sidebar-open]="menuOpen()"><a class="brand" routerLink="/"><span class="brand-mark">P</span><span><b>Papelería</b><small>Gestión diaria</small></span></a><div class="nav-caption">MENÚ PRINCIPAL</div><nav>
@for (item of links; track item.path) { @if (!item.manager || auth.isManager()) { <a class="nav-link" [routerLink]="item.path" routerLinkActive="active" [routerLinkActiveOptions]="{ exact: item.path === '/' }" (click)="menuOpen.set(false)"><span class="nav-icon">{{ item.icon }}</span>{{ item.label }}</a> } }
</nav><div class="sidebar-bottom"><div class="user-card"><span class="avatar">{{ initials() }}</span><span><b>{{ auth.user()?.nombre }}</b><small>{{ auth.isManager() ? 'Gerente' : 'Dependiente' }}</small></span><button class="icon-button logout" title="Cerrar sesión" (click)="logout()">↗</button></div></div></aside>
<main class="main-area"><header class="topbar"><button class="menu-toggle" (click)="menuOpen.set(!menuOpen())" aria-label="Abrir menú">☰</button><div class="breadcrumb">Papelería <span>/</span> <b>{{ currentTitle() }}</b></div><div class="topbar-user"><span class="status-dot"></span>Sistema conectado</div></header><section class="content"><router-outlet/></section></main></div>
@if (menuOpen()) { <button class="mobile-scrim" aria-label="Cerrar menú" (click)="menuOpen.set(false)"></button> }
` })
export class ShellComponent {
  auth = inject(AuthService); private router = inject(Router); menuOpen = signal(false);
  links = [
    { path: '/', label: 'Resumen', icon: '⌂' }, { path: '/productos', label: 'Productos', icon: '▦' },
    { path: '/ventas', label: 'Ventas', icon: '$' }, { path: '/cajas', label: 'Cajas', icon: '▣' },
    { path: '/compras', label: 'Compras', icon: '↙', manager: true }, { path: '/proveedores', label: 'Proveedores', icon: '♧', manager: true },
    { path: '/turnos', label: 'Turnos', icon: '◷', manager: true }, { path: '/empleados', label: 'Empleados', icon: '◉', manager: true },
    { path: '/incidencias', label: 'Incidencias', icon: '⚑', manager: true },
    { path: '/archivos', label: 'Archivos', icon: '▤', manager: true }, { path: '/correos', label: 'Correos', icon: '✉', manager: true },
    { path: '/bitacora', label: 'Bitácora', icon: '≋', manager: true },
  ];
  currentTitle() { const current = this.links.find((l) => l.path === this.router.url); return current?.label || 'Gestión'; }
  initials() { return (this.auth.user()?.nombre || 'U').split(' ').slice(0, 2).map((s) => s[0]).join('').toUpperCase(); }
  logout() { this.auth.logout(); }
}

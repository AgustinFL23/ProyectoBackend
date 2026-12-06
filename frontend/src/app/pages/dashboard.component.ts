import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ApiService } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { errorMessage } from '../core/error-message';
import { CashSession, Product, Sale } from '../core/models';
import { FeedbackComponent, PageTitleComponent } from '../shared/feedback.component';

@Component({ selector: 'app-dashboard', standalone: true, imports: [CommonModule, RouterLink, FeedbackComponent, PageTitleComponent], template: `
<app-page-title title="Hola, {{firstName()}}" description="Este es el estado de tu papelería hoy." eyebrow="Resumen del día"><span class="date-chip">{{now|date:'EEEE, d MMMM':'':'es-MX'}}</span></app-page-title>
<app-feedback [loading]="loading()" [error]="error()" (retry)="load()"/>
<div class="metric-grid"><article class="metric-card"><div class="metric-top"><span>Productos</span><span class="metric-icon lavender">▦</span></div><strong>{{products().length}}</strong><small>en el catálogo</small></article><article class="metric-card"><div class="metric-top"><span>Stock bajo</span><span class="metric-icon amber">!</span></div><strong>{{lowStock().length}}</strong><small>requieren atención</small></article><article class="metric-card"><div class="metric-top"><span>Cajas abiertas</span><span class="metric-icon green">▣</span></div><strong>{{sessions().length}}</strong><small>sesiones activas</small></article><article class="metric-card"><div class="metric-top"><span>Ventas registradas</span><span class="metric-icon blue">↗</span></div><strong>{{sales().length}}</strong><small>operaciones consultadas</small></article></div>
<div class="dashboard-grid"><section class="panel"><div class="toolbar"><div><h2 class="panel-title">Inventario por revisar</h2><p class="muted">Productos en o por debajo del mínimo.</p></div><a class="text-action" routerLink="/productos">Ver inventario →</a></div>@if(!loading()){ @if(lowStock().length){<div class="stock-list">@for(p of lowStock().slice(0,6);track p.idProducto){<div class="stock-item"><span class="product-dot">{{p.nombre.slice(0,1)}}</span><span class="stock-name"><b>{{p.nombre}}</b><small>Código {{p.codigoBarras}}</small></span><span class="stock-count" [class.stock-critical]="p.stockActual===0">{{p.stockActual}} <small>/ mínimo {{p.stockMinimo}}</small></span></div>}</div>}@else{<div class="empty-state">Todo el inventario está por encima del mínimo.</div>} }</section>
<section class="panel"><div class="toolbar"><div><h2 class="panel-title">Sesiones de caja</h2><p class="muted">Cajas disponibles para operar.</p></div><a class="text-action" routerLink="/cajas">Ver cajas →</a></div>@if(!loading()){ @if(sessions().length){<div class="stock-list">@for(s of sessions().slice(0,5);track s.idSesion){<div class="stock-item"><span class="metric-icon green">▣</span><span class="stock-name"><b>{{s.nombreTurno}}</b><small>{{s.fecha}} · sesión #{{s.idSesion}}</small></span><span class="pill pill-open">Abierta</span></div>}</div>}@else{<div class="empty-state">No hay cajas abiertas.</div>} }</section></div>
<section class="quick-actions"><div><p class="eyebrow">Accesos rápidos</p><h2>¿Qué necesitas hacer?</h2></div><div class="quick-links"><a routerLink="/ventas"><span>$</span><b>Registrar venta</b><small>Atender una compra</small></a><a routerLink="/productos"><span>▦</span><b>Ver productos</b><small>Consultar existencias</small></a>@if(auth.isManager()){<a routerLink="/compras"><span>↙</span><b>Registrar compra</b><small>Recibir mercancía</small></a>}<a routerLink="/cajas"><span>▣</span><b>Revisar cajas</b><small>Turnos abiertos</small></a></div></section>
` })
export class DashboardComponent {
 private api=inject(ApiService);auth=inject(AuthService);products=signal<Product[]>([]);sessions=signal<CashSession[]>([]);sales=signal<Sale[]>([]);loading=signal(true);error=signal('');now=new Date();
 firstName(){return this.auth.user()?.nombre.split(' ')[0]||'equipo'}lowStock(){return this.products().filter(p=>p.stockBajo)}constructor(){this.load()}
 load(){this.loading.set(true);this.error.set('');forkJoin({products:this.api.get<Product[]>('/productos'),sessions:this.api.get<CashSession[]>('/cajas/abiertas'),sales:this.api.get<Sale[]>('/ventas')}).subscribe({next:r=>{this.products.set(r.products);this.sessions.set(r.sessions);this.sales.set(r.sales);this.loading.set(false)},error:e=>{this.error.set(errorMessage(e));this.loading.set(false)}})}
}

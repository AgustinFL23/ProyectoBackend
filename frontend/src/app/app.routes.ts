import { Routes } from '@angular/router';
import { authGuard, managerGuard } from './core/guards';
import { LoginComponent, RecoverComponent } from './pages/login.component';
import { ShellComponent } from './shell/shell.component';
import { DashboardComponent } from './pages/dashboard.component';
import { ProductsComponent, SuppliersComponent, ShiftsComponent } from './pages/catalogs.component';
import { CashComponent, PurchasesComponent, SalesComponent } from './pages/operations.component';
import { IncidentsComponent, FilesComponent, EmailComponent, AuditComponent } from './pages/admin.component';
import { EmployeesComponent } from './pages/employees.component';

export const routes: Routes = [
  { path: 'login', component: LoginComponent }, { path: 'recuperar', component: RecoverComponent },
  { path: '', component: ShellComponent, canActivate: [authGuard], children: [
    { path: '', component: DashboardComponent }, { path: 'productos', component: ProductsComponent },
    { path: 'proveedores', component: SuppliersComponent, canActivate: [managerGuard] },
    { path: 'turnos', component: ShiftsComponent, canActivate: [managerGuard] },
    { path: 'empleados', component: EmployeesComponent, canActivate: [managerGuard] },
    { path: 'cajas', component: CashComponent }, { path: 'compras', component: PurchasesComponent, canActivate: [managerGuard] },
    { path: 'ventas', component: SalesComponent }, { path: 'incidencias', component: IncidentsComponent, canActivate: [managerGuard] },
    { path: 'archivos', component: FilesComponent, canActivate: [managerGuard] }, { path: 'correos', component: EmailComponent, canActivate: [managerGuard] },
    { path: 'bitacora', component: AuditComponent, canActivate: [managerGuard] },
  ] }, { path: '**', redirectTo: '' },
];

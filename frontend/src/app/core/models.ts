export type Role = 'GERENTE' | 'DEPENDIENTE';
export interface Employee { idEmpleado: number; nombre: string; email: string; rol: Role; }
export interface AdminEmployee extends Employee { activo: boolean; fechaCreacion: string; }
export interface LoginResponse { token: string; tipo: string; empleado: Employee; }
export interface Product { idProducto: number; codigoBarras: string; nombre: string; precioVentaSugerido: number; stockActual: number; stockMinimo: number; stockBajo: boolean; }
export interface Supplier { idProveedor: number; nombreEmpresa: string; contactoNombre: string | null; telefono: string | null; email: string | null; }
export interface Shift { idTurno: number; nombreTurno: 'Matutino' | 'Vespertino'; horaInicio: string; horaFin: string; }
export interface CashSession { idSesion: number; idTurno: number; nombreTurno: string; fecha: string; montoInicial: number; montoFinal: number | null; estado: 'Abierta' | 'Cerrada'; }
export interface PurchaseDetail { idDetalleCompra: number; idProducto: number; nombreProducto: string; cantidadRecibida: number; precioCompraUnitario: number; subtotal: number; }
export interface Purchase { idCompra: number; idProveedor: number; nombreProveedor: string; fechaCompra: string; totalCompra: number; detalles: PurchaseDetail[]; }
export interface SaleDetail { idDetalleVenta: number; idProducto: number; nombreProducto: string; cantidad: number; costoCompraUnitario: number; precioVentaUnitario: number; subtotal: number; }
export interface Sale { idVenta: number; idSesion: number; fechaHora: string; total: number; detalles: SaleDetail[]; }
export interface Incident { idIncidencia: number; idProveedor: number; nombreProveedor: string; fechaReporte: string; tipoFallo: string; descripcion: string | null; severidad: string | null; }
export interface StoredFile { nombre: string; url: string; tamanio: number; tipoContenido: string | null; }
export interface EmailResult { enviado: boolean; mensaje: string; }
export interface AuditEntry { idBitacora: number; idEmpleado: number | null; emailEmpleado: string | null; accion: string; descripcion: string | null; metodo: string | null; ruta: string | null; estado: number | null; ip: string | null; exito: boolean; fechaHora: string; }
export interface SpringPage<T> { content: T[]; totalElements: number; totalPages: number; number: number; size: number; }
export interface ApiError { timestamp: string; status: number; error: string; mensaje: string; ruta: string; }

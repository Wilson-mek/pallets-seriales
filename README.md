# 📦 Sistema de Gestión de Pallets — Paneles Solares

Sistema completo para almacenamiento y despacho de pallets de paneles solares,
con interfaz para Supervisor (PC) y Auxiliares (PDA), comunicados mediante una API REST en red local.

---

## 🏗️ Arquitectura

```
sistema-pallets/
├── servidor/           → Spring Boot + PostgreSQL  (API REST)
└── cliente/            → JavaFX  (Supervisor en PC + Auxiliar en PDA)
```

- **Servidor**: escucha en `http://0.0.0.0:8080`, accesible desde cualquier dispositivo de la red local.
- **Cliente**: Una sola aplicación JavaFX que detecta si es Supervisor o Auxiliar desde el login.

---

## ⚙️ Requisitos

| Componente | Versión mínima |
|------------|----------------|
| Java JDK   | 17             |
| Maven      | 3.8+           |
| PostgreSQL  | 14+            |
| RAM PDA    | 256 MB         |

---

## 🗄️ Configuración de Base de Datos

```sql
-- Crear base de datos en PostgreSQL
CREATE DATABASE sistema_pallets;
CREATE USER almacen_user WITH PASSWORD 'tu_password';
GRANT ALL PRIVILEGES ON DATABASE sistema_pallets TO almacen_user;
```

Editar `servidor/src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/sistema_pallets
spring.datasource.username=almacen_user
spring.datasource.password=tu_password
```

Las tablas se crean automáticamente al iniciar el servidor (`spring.jpa.hibernate.ddl-auto=update`).

---

## 🚀 Cómo Ejecutar

### 1. Servidor (en el PC principal)
```bash
cd servidor
mvn spring-boot:run
```
El servidor iniciará en `http://0.0.0.0:8080`.
Al arrancar, crea automáticamente los clientes **SUNHOUZ** y **AMARANZERO**.

### 2. Cliente JavaFX (en PC y PDAs)
```bash
cd cliente
mvn javafx:run
```

En la pantalla de login:
- Configura la **URL del servidor** (ej: `http://192.168.1.100:8080`)
- Escribe tu nombre de usuario
- Selecciona **Supervisor** (PC) o **Auxiliar (PDA)**

---

## 📋 Flujo de Trabajo

### Flujo de Ingreso
```
1. Supervisor → Crea número de ingreso y selecciona cliente (SUNHOUZ/AMARANZERO)
2. Auxiliares → Entran al ingreso, registran cada pallet:
     - Digitan/escanean código del pallet
     - Seleccionan referencia del panel
     - Agregan seriales uno a uno (validación en tiempo real)
     - Guardan el pallet (33-36 seriales requeridos)
3. Supervisor → Cierra el ingreso (queda bloqueado para edición)
```

### Flujo de Despacho
```
1. Supervisor → Crea número de despacho, selecciona cliente y asigna pallets del stock
2. Auxiliares → Entran al despacho activo y confirman cada pallet recogido
3. Supervisor → Completa el despacho cuando el picking termina
```

---

## 🔌 API REST — Endpoints Principales

| Método | Ruta | Descripción |
|--------|------|-------------|
| POST   | /api/ingresos | Crear ingreso |
| GET    | /api/ingresos/abiertos | Ingresos disponibles para auxiliares |
| POST   | /api/ingresos/{id}/pallets | Registrar pallet |
| PUT    | /api/ingresos/{id}/cerrar | Cerrar ingreso |
| GET    | /api/ingresos/validar-serial/{serial} | Validar serial (tiempo real) |
| POST   | /api/despachos | Crear despacho con pallets asignados |
| PUT    | /api/despachos/{id}/confirmar-pallet | Auxiliar confirma pallet |
| PUT    | /api/despachos/{id}/completar | Supervisor completa despacho |
| GET    | /api/inventario | Stock disponible |
| GET    | /api/inventario/resumen | Cantidades por referencia con detalle de pallets |
| GET    | /api/inventario/trazabilidad/{serial} | Historial completo de un serial |
| GET    | /api/inventario/exportar/excel | Descargar inventario en Excel |
| GET    | /api/ingresos/{id}/exportar/csv | Descargar ingreso en CSV |
| GET    | /api/referencias | Listar referencias de paneles |
| POST   | /api/referencias | Crear nueva referencia |
| GET    | /api/clientes | Listar clientes (SUNHOUZ, AMARANZERO) |

---

## 🖥️ Módulo Supervisor (PC)

| Pestaña | Funcionalidades |
|---------|----------------|
| 📦 Ingresos | Crear, cerrar, ver pallets, exportar CSV |
| 🚚 Despachos | Crear con asignación de pallets, completar, ver estado del picking |
| 📊 Inventario | Stock disponible por pallet/referencia, exportar Excel |
| 🔍 Trazabilidad | Buscar serial → ver ingreso, pallet, cliente, despacho |

## 📱 Módulo Auxiliar (PDA)

| Pestaña | Funcionalidades |
|---------|----------------|
| 📦 Registrar Pallet | Seleccionar ingreso abierto, ingresar código pallet, agregar seriales con validación |
| 🚚 Picking | Ver despachos activos, confirmar pallets recogidos uno a uno |

---

## 📊 Modelo de Datos

```
Cliente (SUNHOUZ, AMARANZERO)
   └── Ingreso (ING-2024-001) [ABIERTO/CERRADO]
         └── Pallet (ID físico, 1 referencia)
               └── SerialPanel (único global, 33-36 por pallet)

Despacho (DES-2024-001) [PENDIENTE/EN_PROCESO/COMPLETADO]
   ├── Cliente
   └── Pallets Asignados (M:N) → Confirmados por auxiliares
         └── Seriales marcados como despachados
```

---

## 🔧 Agregar Nueva Referencia de Panel

Usar el endpoint POST /api/referencias:
```json
{
  "codigo": "TSM-550DE20-600W",
  "descripcion": "Panel Monocristalino 550W Half-Cell",
  "marca": "Trina Solar",
  "potenciaVatios": 550
}
```

O directamente desde la aplicación (pendiente en próxima versión: UI para referencias).

---

## 🌐 Red Local (WiFi)

1. El PC servidor debe tener **IP estática** en la red local (ej: `192.168.1.100`)
2. El firewall debe permitir el puerto `8080`
3. Las PDAs deben estar en la **misma red WiFi**
4. Al iniciar la app en la PDA, configurar URL: `http://192.168.1.100:8080`

# DebtOS Family PRO

Monorepo inicial para gestionar deudas familiares con arquitectura profesional:

- `apps/web`: Frontend Next.js 14 + TypeScript + Tailwind.
- `apps/api`: Backend NestJS + Prisma + JWT + RBAC.
- `apps/android`: App Android nativa Kotlin + Jetpack Compose (Android Studio).
- `docker-compose.yml`: PostgreSQL + Redis.

## Requisitos

- Node.js 20+
- npm 10+
- Docker Desktop

## Inicio rapido

1. Instalar dependencias:

   ```bash
   npm install
   ```

2. Levantar servicios de infraestructura:

   ```bash
   docker compose up -d
   ```

3. Copiar variables de entorno:

   ```bash
   cp .env.example .env
   cp apps/api/.env.example apps/api/.env
   cp apps/web/.env.example apps/web/.env.local
   ```

4. Preparar base de datos:

   ```bash
   npm run db:push
   npm run db:seed
   ```

5. Ejecutar app y API:

   ```bash
   npm run dev
   ```

## URLs

- Web: http://localhost:3000
- API: http://localhost:4000
- Docs API (Swagger): http://localhost:4000/docs

## Login inicial

Cuentas demo creadas por `npm run db:seed`:

- **Administrador**
  - Email: `admin@debtos.local`
  - Password: `Admin123!`
- **Familiar (solo ve sus deudas)**
  - Email: `mariana@debtos.local`
  - Password: `Mariana123!`

Roles: el **ADMIN** crea deudas / abonos / nuevos familiares desde la web; el **MEMBER** solo ve su listado.

## Varias personas / varios dispositivos en la MISMA red (sin subirlo a internet)

La app corre en tu PC; los demas abren el navegador apuntando a la **IP local** de esa PC. No necesitas GitHub Pages, VPS ni dominio.

1. Averigua la IP de la PC donde corre todo (WiFi/Ethernet):

   ```powershell
   ipconfig
   ```

   Busca **Direccion IPv4** del adaptador activo (ejemplo: `192.168.1.50`).

2. En `apps/web/.env.local`, cambia la API para que los otros dispositivos la alcancen (si no, desde el celular intentarian llamar a `localhost` **del celular**, y fallaria):

   ```
   NEXT_PUBLIC_API_URL=http://192.168.1.50:4000
   ```

   (Sustituye por tu IPv4 real.) Reinicia `npm.cmd run dev` despues de editar `.env.local`.

3. En el firewall de Windows **en esa misma PC**, permite entrar TCP **3000** (web) y **4000** (API). En PowerShell **como administrador**:

   ```powershell
   New-NetFirewallRule -DisplayName "DebtOS Web 3000" -Direction Inbound -LocalPort 3000 -Protocol TCP -Action Allow
   New-NetFirewallRule -DisplayName "DebtOS API 4000" -Direction Inbound -LocalPort 4000 -Protocol TCP -Action Allow
   ```

4. En cada dispositivo (celular, otro laptop), en el navegador abre:

   `http://192.168.1.50:3000`

   Todos pueden usar la app **a la vez** mientras esa PC este encendida y el comando `npm.cmd run dev` siga running.

Seguridad: es accesible solo en tu LAN. No expongas esos puertos al router ni los reenvies a internet salvo que sepas muy bien que haces.

## App Android nativa

Abrir el modulo Gradle desde Android Studio: `apps/android/` (instrucciones: `apps/android/README.md`).

La APK por defecto apunta la API del host en emulador a `http://10.0.2.2:4000`. En telefono real por WiFi, cambia `API_BASE_URL` en `apps/android/app/build.gradle.kts` por la IPv4 de tu PC (ver `apps/android/README.md`).

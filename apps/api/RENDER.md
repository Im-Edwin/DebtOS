# Desplegar la API DebtOS en Render (paso a paso)

Esta guia asume que tenes el codigo en **GitHub / GitLab / Bitbucket** (Render despliega desde Git). Si no usas Git en la nube, primero subi el repo.

---

## 1) Crear la base PostgreSQL en Render

1. Entra a [render.com](https://render.com) y crea cuenta / inicia sesion.
2. **Dashboard → New + → PostgreSQL**.
3. Configura algo asi:
   - **Name**: `debtos-db` (el nombre que quieras).
   - **Region**: la mas cercana a tus usuarios.
   - **Plan**: Free o el que puedas pagar.
4. Crea la base y espera a que est **Available**.
5. En la pagina del PostgreSQL, copia **Internal Database URL** (si la API va en el mismo Render, usa **internal**). Tambien guarda **External** si algun dia conectas desde fuera.

Formato tipico:

`postgresql://USER:PASSWORD@HOST:5432/DATABASE`

---

## 2) Crear el Web Service (API Nest)

1. **New + → Web Service**.
2. Conecta tu repositorio (GitHub etc.) y elegi el repo donde esta este monorepo.
3. Configuracion basica:

| Campo | Valor recomendado |
|--------|-------------------|
| **Name** | `debtos-api` |
| **Region** | La misma que la base PostgreSQL |
| **Branch** | `main` (o la que uses) |
| **Root Directory** | `apps/api` |
| **Runtime** | `Node` |
| **Build Command** | `npm install && npm run build` |
| **Start Command** | `npx prisma db push && npm run start` |

4. **Instance type**: Free (tiene limitaciones: el servicio “duerme” si no hay trafico).

5. Variables de entorno (**Environment**):

| Key | Valor |
|-----|--------|
| `NODE_ENV` | `production` |
| `DATABASE_URL` | Pega el **Internal Database URL** del paso 1 (Render suele ofrecer boton “Sync” o copiar desde PostgreSQL). |
| `JWT_SECRET` | Una cadena larga random (no uses la de ejemplo). Puedes generar una en PowerShell: `[guid]::NewGuid().ToString() + [guid]::NewGuid().ToString()` |
| `PORT` | **No la definas** a mano: Render inyecta `PORT` automaticamente. Nest ya usa `process.env.PORT`. |

No hace falta `HOST`: el codigo ya escucha en `0.0.0.0`.

6. **Create Web Service** y espera el primer deploy (logs en la pestana **Logs**).

Si el build falla, revisa que **Root Directory** sea exactamente `apps/api`.

---

## 3) Semilla de usuarios (admin / familiares)

La primera vez la base esta vacia. Opciones:

### Opcion A — Shell de Render (recomendado)

1. En el **Web Service** → pestana **Shell** (si tu plan lo permite) o usa **SSH** si lo activaste.
2. Ejecuta:

```bash
cd apps/api   # si el shell abre en la raiz del repo
npm run db:seed
```

Si `tsx` no esta (prod sin devDependencies), ejecuta:

```bash
npx tsx prisma/seed.ts
```

### Opcion B — Desde tu PC apuntando a Render

En tu maquina, crea un `.env` temporal con `DATABASE_URL` = **External** URL del Postgres de Render (no subas ese archivo a Git) y:

```bash
cd apps/api
npx prisma db push
npm run db:seed
```

Usuarios demo del seed (si no los cambiaste):

- `admin@debtos.local` / `Admin123!`
- `mariana@debtos.local` / `Mariana123!`

**Importante:** en produccion cambia esas contraseñas o borra esos usuarios y crea otros desde la app web como admin.

---

## 4) Probar que la API vive

Abre en el navegador:

`https://TU-SERVICIO.onrender.com/docs`

Deberias ver Swagger. Si da 404, revisa que la ruta sea `/docs` (esta app usa esa ruta).

Health mental: el **primer request** tras dormir puede tardar ~30–60 s en plan gratuito.

---

## 5) Conectar la web y el APK

### Web (`apps/web/.env.local` o variables en Vercel/Netlify)

```env
NEXT_PUBLIC_API_URL=https://TU-SERVICIO.onrender.com
```

Sin barra final.

### Android (`apps/android/app/build.gradle.kts`)

En **release** (y si queres probar contra Render tambien en debug):

```kotlin
buildConfigField("String", "API_BASE_URL", "\"https://TU-SERVICIO.onrender.com\"")
```

Usa **HTTPS**. Volvé a **Build APK**.

---

## 6) Problemas frecuentes

| Sintoma | Que revisar |
|---------|-------------|
| Build: `prisma: command not found` | Root Directory debe ser `apps/api`; `npm install` debe correr ahi. |
| Runtime: error DB connection | `DATABASE_URL` correcto; PostgreSQL y Web Service en la misma region; usar Internal URL desde el servicio. |
| Login 401 siempre | Seed no ejecutado o `JWT_SECRET` cambio entre deploys (si cambias JWT, todos los tokens anteriores invalidan). |
| Muy lento | Normal en plan free por cold start. |

---

## 7) Siguiente mejora (opcional)

Para produccion serio: reemplazar `prisma db push` en el Start Command por **migraciones** (`prisma migrate deploy`) y versionar migraciones en Git. Para MVP, `db push` suele bastar.

import { Hono } from "hono";

const app = new Hono<{
  Bindings: CloudflareBindings;
  Variables: { userId: number | null };
}>().basePath("/api");

// Prototipo: la app manda el id del usuario actual en esta cabecera (no es seguro)
app.use("*", async (c, next) => {
  const id = Number(c.req.header("X-User-Id"));
  c.set("userId", Number.isInteger(id) && id > 0 ? id : null);
  await next();
});

async function esAdmin(db: D1Database, userId: number) {
  const fila = await db
    .prepare("SELECT es_admin FROM usuarios WHERE id = ?")
    .bind(userId)
    .first<{ es_admin: number }>();
  return fila?.es_admin === 1;
}

app.get("/health", async (c) => {
  await c.env.DB.prepare("SELECT 1").first();
  return c.json({ ok: true });
});

type FilaEvento = {
  id: number;
  nombre: string;
  descripcion: string | null;
  fecha: string;
  id_image: number;
  direccion: string | null;
  latitud: number;
  longitud: number;
  tipo_actividad: string | null;
  organizador_id: number;
  max_participantes: number;
};

async function eventoJson(db: D1Database, e: FilaEvento) {
  return {
    id: e.id,
    nombre: e.nombre,
    descripcion: e.descripcion,
    fecha: e.fecha,
    id_image: e.id_image,
    ubicacion: { direccion: e.direccion, latitud: e.latitud, longitud: e.longitud },
    tipoActividad: e.tipo_actividad,
    organizadorId: e.organizador_id,
    maxParticipantes: e.max_participantes,
    participantes: await idsParticipantes(db, e.id),
  };
}

app.get("/eventos", async (c) => {
  const { results } = await c.env.DB.prepare("SELECT * FROM eventos").all<FilaEvento>();
  return c.json(await Promise.all(results.map((e) => eventoJson(c.env.DB, e))));
});

app.post("/eventos", async (c) => {
  const b = await c.req.json();
  const db = c.env.DB;
  const ev = await db
    .prepare(
      `INSERT INTO eventos (nombre, descripcion, fecha, id_image, direccion, latitud, longitud,
         tipo_actividad, organizador_id, max_participantes)
       VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING *`
    )
    .bind(
      b.nombre, b.descripcion ?? null, b.fecha, b.id_image,
      b.ubicacion.direccion ?? null, b.ubicacion.latitud, b.ubicacion.longitud,
      b.tipoActividad ?? null, b.organizadorId, b.maxParticipantes
    )
    .first<FilaEvento>();

  await db
    .prepare("INSERT INTO participantes (evento_id, usuario_id) VALUES (?, ?)")
    .bind(ev!.id, ev!.organizador_id)
    .run();

  return c.json(await eventoJson(db, ev!), 201);
});

function buscarEvento(db: D1Database, id: string) {
  return db.prepare("SELECT * FROM eventos WHERE id = ?").bind(Number(id)).first<FilaEvento>();
}

app.get("/eventos/:id", async (c) => {
  const ev = await buscarEvento(c.env.DB, c.req.param("id"));
  if (!ev) return c.body(null, 404);
  return c.json(await eventoJson(c.env.DB, ev));
});

// Editar y cancelar: solo el organizador o un administrador
async function comprobarGestion(db: D1Database, ev: FilaEvento | null, userId: number | null) {
  if (!ev) return 404;
  if (userId === null) return 401;
  if (ev.organizador_id !== userId && !(await esAdmin(db, userId))) return 403;
  return null;
}

app.put("/eventos/:id", async (c) => {
  const db = c.env.DB;
  const ev = await buscarEvento(db, c.req.param("id"));
  const error = await comprobarGestion(db, ev, c.get("userId"));
  if (error) return c.body(null, error);

  const b = await c.req.json();
  const editado = await db
    .prepare(
      `UPDATE eventos SET nombre = ?, descripcion = ?, fecha = ?, id_image = ?, direccion = ?,
         latitud = ?, longitud = ?, tipo_actividad = ?, max_participantes = ?
       WHERE id = ? RETURNING *`
    )
    .bind(
      b.nombre, b.descripcion ?? null, b.fecha, b.id_image,
      b.ubicacion.direccion ?? null, b.ubicacion.latitud, b.ubicacion.longitud,
      b.tipoActividad ?? null, b.maxParticipantes, ev!.id
    )
    .first<FilaEvento>();

  return c.json(await eventoJson(db, editado!));
});

app.delete("/eventos/:id", async (c) => {
  const db = c.env.DB;
  const ev = await buscarEvento(db, c.req.param("id"));
  const error = await comprobarGestion(db, ev, c.get("userId"));
  if (error) return c.body(null, error);

  await db.prepare("DELETE FROM eventos WHERE id = ?").bind(ev!.id).run();
  return c.body(null, 204);
});

async function idsParticipantes(db: D1Database, eventoId: number) {
  const { results } = await db
    .prepare("SELECT usuario_id FROM participantes WHERE evento_id = ?")
    .bind(eventoId)
    .all<{ usuario_id: number }>();
  return results.map((r) => r.usuario_id);
}

app.get("/eventos/:id/participantes", async (c) => {
  const ev = await buscarEvento(c.env.DB, c.req.param("id"));
  if (!ev) return c.body(null, 404);
  return c.json(await idsParticipantes(c.env.DB, ev.id));
});

app.post("/eventos/:id/participantes", async (c) => {
  const db = c.env.DB;
  const ev = await buscarEvento(db, c.req.param("id"));
  if (!ev) return c.body(null, 404);

  const { usuarioId } = await c.req.json<{ usuarioId: number }>();
  const apuntados = await idsParticipantes(db, ev.id);
  if (apuntados.includes(usuarioId) || apuntados.length >= ev.max_participantes) {
    return c.body(null, 409);
  }

  await db
    .prepare("INSERT INTO participantes (evento_id, usuario_id) VALUES (?, ?)")
    .bind(ev.id, usuarioId)
    .run();
  return c.body(null, 201);
});

app.delete("/eventos/:id/participantes/:usuarioId", async (c) => {
  const { meta } = await c.env.DB
    .prepare("DELETE FROM participantes WHERE evento_id = ? AND usuario_id = ?")
    .bind(Number(c.req.param("id")), Number(c.req.param("usuarioId")))
    .run();
  return c.body(null, meta.changes > 0 ? 204 : 404);
});

type FilaUsuario = {
  id: number;
  nombre: string;
  imagen_id: number;
  biografia: string;
};

// eventosAsistidos: eventos ya pasados en los que estaba apuntado
async function usuarioJson(db: D1Database, u: FilaUsuario) {
  const { results } = await db
    .prepare(
      `SELECT p.evento_id FROM participantes p JOIN eventos e ON e.id = p.evento_id
       WHERE p.usuario_id = ? AND e.fecha < strftime('%Y-%m-%dT%H:%M:%SZ', 'now')`
    )
    .bind(u.id)
    .all<{ evento_id: number }>();
  return {
    id: u.id,
    nombre: u.nombre,
    imagenId: u.imagen_id,
    biografia: u.biografia,
    eventosAsistidos: results.map((r) => r.evento_id),
  };
}

function buscarUsuario(db: D1Database, id: string) {
  return db.prepare("SELECT * FROM usuarios WHERE id = ?").bind(Number(id)).first<FilaUsuario>();
}

app.get("/usuarios", async (c) => {
  const { results } = await c.env.DB.prepare("SELECT id, nombre FROM usuarios ORDER BY id").all();
  return c.json(results);
});

app.get("/usuarios/me/permisos", async (c) => {
  const userId = c.get("userId");
  if (userId === null) return c.body(null, 401);
  return c.json({ esAdmin: await esAdmin(c.env.DB, userId) });
});

app.get("/usuarios/:id", async (c) => {
  const u = await buscarUsuario(c.env.DB, c.req.param("id"));
  if (!u) return c.body(null, 404);
  return c.json(await usuarioJson(c.env.DB, u));
});

// Editar y borrar: solo sobre uno mismo
function comprobarPropio(u: FilaUsuario | null, userId: number | null) {
  if (!u) return 404;
  if (userId === null) return 401;
  if (u.id !== userId) return 403;
  return null;
}

app.put("/usuarios/:id", async (c) => {
  const db = c.env.DB;
  const u = await buscarUsuario(db, c.req.param("id"));
  const error = comprobarPropio(u, c.get("userId"));
  if (error) return c.body(null, error);

  const b = await c.req.json();
  const nombre = String(b.nombre ?? "").trim();
  if (nombre.length === 0 || nombre.length > 50) return c.body(null, 400);

  const ocupado = await db
    .prepare("SELECT 1 FROM usuarios WHERE nombre = ? AND id != ?")
    .bind(nombre, u!.id)
    .first();
  if (ocupado) return c.body(null, 409);

  const editado = await db
    .prepare("UPDATE usuarios SET nombre = ?, imagen_id = ?, biografia = ? WHERE id = ? RETURNING *")
    .bind(nombre, b.imagenId ?? 0, b.biografia ?? "", u!.id)
    .first<FilaUsuario>();
  return c.json(await usuarioJson(db, editado!));
});

app.delete("/usuarios/:id", async (c) => {
  const db = c.env.DB;
  const u = await buscarUsuario(db, c.req.param("id"));
  const error = comprobarPropio(u, c.get("userId"));
  if (error) return c.body(null, error);

  await db.prepare("DELETE FROM usuarios WHERE id = ?").bind(u!.id).run();
  return c.body(null, 204);
});

// SHA-256 sin sal, igual que Sha256Demo de la app: suficiente para el prototipo, no para producción
async function hashPassword(password: string) {
  const bytes = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(password));
  return [...new Uint8Array(bytes)].map((b) => b.toString(16).padStart(2, "0")).join("");
}

app.post("/auth/register", async (c) => {
  const db = c.env.DB;
  const b = await c.req.json();
  const nombre = String(b.nombre ?? "").trim();
  const biografia = String(b.biografia ?? "").trim();
  const password = String(b.password ?? "");
  if (nombre.length === 0 || nombre.length > 50 || biografia.length > 500 || password.trim().length === 0) {
    return c.body(null, 400);
  }

  const ocupado = await db.prepare("SELECT 1 FROM usuarios WHERE nombre = ?").bind(nombre).first();
  if (ocupado) return c.body(null, 409);

  const nuevo = await db
    .prepare("INSERT INTO usuarios (nombre, biografia, password_hash) VALUES (?, ?, ?) RETURNING *")
    .bind(nombre, biografia, await hashPassword(password))
    .first<FilaUsuario>();
  return c.json(await usuarioJson(db, nuevo!), 201);
});

app.post("/auth/login", async (c) => {
  const db = c.env.DB;
  const b = await c.req.json();
  const u = await db
    .prepare("SELECT * FROM usuarios WHERE nombre = ?")
    .bind(String(b.nombre ?? "").trim())
    .first<FilaUsuario & { password_hash: string }>();
  if (!u || u.password_hash !== (await hashPassword(String(b.password ?? "")))) {
    return c.body(null, 401);
  }
  return c.json(await usuarioJson(db, u));
});

export default app;

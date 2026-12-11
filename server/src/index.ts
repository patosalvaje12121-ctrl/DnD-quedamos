import { Hono } from "hono";
import { cors } from "hono/cors";
import { generarTokenNfc, validarTokenNfc } from "./utils/nfcToken";

const app = new Hono<{
  Bindings: CloudflareBindings;
  Variables: { userId: number | null };
}>().basePath("/api");

// CORS: el navegador bloquea las respuestas de otro origen (dominio/puerto) salvo que el servidor
// lo permita. Solo afecta a la versión web; Android, escritorio y curl lo ignoran.
// "*" acepta cualquier origen: vale para el prototipo, en producción se pondría solo nuestro dominio.
app.use("*", cors());

// Prototipo: la app manda el id del usuario actual en esta cabecera (no es seguro)
app.use("*", async (c, next) => {
  const id = Number(c.req.header("X-User-Id"));
  c.set("userId", Number.isInteger(id) && id > 0 ? id : null);
  await next();
});

// Cuerpo mal formado, campos que faltan o ids que no existen -> 400 en vez de 500
app.onError((err, c) => {
  console.error(err);
  const datosMalos =
    err instanceof SyntaxError || err instanceof TypeError || /constraint failed|D1_TYPE_ERROR/i.test(String(err.message));
  return c.body(null, datosMalos ? 400 : 500);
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
  imagen_link: string | null;
  direccion: string | null;
  latitud: number;
  longitud: number;
  tipo_actividad: string | null;
  organizador_id: number;
  max_participantes: number;
};

// Fila de la base de datos (snake_case) -> JSON que espera la app (camelCase)
async function eventoJson(db: D1Database, e: FilaEvento) {
  return {
    id: e.id,
    nombre: e.nombre,
    descripcion: e.descripcion,
    fecha: e.fecha,
    imagenLink: e.imagen_link,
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
      `INSERT INTO eventos (nombre, descripcion, fecha, imagen_link, direccion, latitud, longitud,
         tipo_actividad, organizador_id, max_participantes)
       VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING *`
    )
    .bind(
      b.nombre, b.descripcion ?? null, b.fecha, b.imagenLink ?? null,
      b.ubicacion.direccion ?? null, b.ubicacion.latitud, b.ubicacion.longitud,
      b.tipoActividad ?? null, b.organizadorId, b.maxParticipantes
    )
    .first<FilaEvento>();

  // El organizador queda apuntado a su propio evento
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
      `UPDATE eventos SET nombre = ?, descripcion = ?, fecha = ?, imagen_link = ?, direccion = ?,
         latitud = ?, longitud = ?, tipo_actividad = ?, max_participantes = ?
       WHERE id = ? RETURNING *`
    )
    .bind(
      b.nombre, b.descripcion ?? null, b.fecha, b.imagenLink ?? null,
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
  // 409: ya está apuntado o no quedan plazas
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

type FilaChat = {
  id: number;
  tipo: "DIRECTO" | "EVENTO";
  evento_id: number | null;
  usuario_a: number | null;
  usuario_b: number | null;
};

type FilaMensaje = {
  id: number;
  chat_id: number;
  autor_id: number;
  autor_nombre: string | null;
  texto: string;
  timestamp: number;
};

const SELECT_MENSAJES = `SELECT m.*, u.nombre AS autor_nombre FROM mensajes m
  LEFT JOIN usuarios u ON u.id = m.autor_id`;

function mensajeJson(m: FilaMensaje) {
  return {
    id: m.id,
    chatId: m.chat_id,
    autorId: m.autor_id,
    autorNombre: m.autor_nombre,
    texto: m.texto,
    timestamp: m.timestamp,
  };
}

// En los chats de evento los participantes son los apuntados al evento
async function participantesChat(db: D1Database, chat: FilaChat) {
  if (chat.tipo === "EVENTO") return idsParticipantes(db, chat.evento_id!);
  return [chat.usuario_a!, chat.usuario_b!];
}

// En los directos el nombre es el del otro usuario, visto desde viewer
async function chatJson(db: D1Database, chat: FilaChat, viewer: number | null) {
  let nombre: string | null | undefined;
  if (chat.tipo === "EVENTO") {
    nombre = (await db.prepare("SELECT nombre FROM eventos WHERE id = ?").bind(chat.evento_id).first<{ nombre: string }>())?.nombre;
  } else {
    const otro = chat.usuario_a !== viewer ? chat.usuario_a : chat.usuario_b;
    nombre = (await db.prepare("SELECT nombre FROM usuarios WHERE id = ?").bind(otro).first<{ nombre: string }>())?.nombre;
  }
  const ultimo = await db
    .prepare(`${SELECT_MENSAJES} WHERE m.chat_id = ? ORDER BY m.id DESC LIMIT 1`)
    .bind(chat.id)
    .first<FilaMensaje>();
  return {
    id: chat.id,
    nombre: nombre ?? "Chat",
    tipo: chat.tipo,
    participantes: await participantesChat(db, chat),
    eventoId: chat.evento_id,
    ultimoMensaje: ultimo ? mensajeJson(ultimo) : null,
  };
}

function buscarChat(db: D1Database, id: string) {
  return db.prepare("SELECT * FROM chats WHERE id = ?").bind(Number(id)).first<FilaChat>();
}

function paramUserId(valor: string | undefined) {
  const id = Number(valor);
  return Number.isInteger(id) && id > 0 ? id : null;
}

app.get("/chats", async (c) => {
  const userId = paramUserId(c.req.query("userId"));
  if (userId === null) return c.body(null, 400);
  const db = c.env.DB;
  const { results } = await db
    .prepare(
      `SELECT * FROM chats
       WHERE (tipo = 'DIRECTO' AND ? IN (usuario_a, usuario_b))
          OR (tipo = 'EVENTO' AND evento_id IN (SELECT evento_id FROM participantes WHERE usuario_id = ?))`
    )
    .bind(userId, userId)
    .all<FilaChat>();
  const chats = await Promise.all(results.map((ch) => chatJson(db, ch, userId)));
  chats.sort((a, b) => (b.ultimoMensaje?.timestamp ?? 0) - (a.ultimoMensaje?.timestamp ?? 0));
  return c.json(chats);
});

app.post("/chats/directo", async (c) => {
  const db = c.env.DB;
  const { userA, userB } = await c.req.json<{ userA: number; userB: number }>();
  if (userA === userB) return c.body(null, 400);
  const existen = await db
    .prepare("SELECT count(*) AS n FROM usuarios WHERE id IN (?, ?)")
    .bind(userA, userB)
    .first<{ n: number }>();
  if (existen?.n !== 2) return c.body(null, 400);

  // Si ya existe un chat entre los dos se reutiliza, sin importar quién lo empezó
  const chat =
    (await db
      .prepare(
        `SELECT * FROM chats WHERE tipo = 'DIRECTO'
         AND ((usuario_a = ? AND usuario_b = ?) OR (usuario_a = ? AND usuario_b = ?))`
      )
      .bind(userA, userB, userB, userA)
      .first<FilaChat>()) ??
    (await db
      .prepare("INSERT INTO chats (tipo, usuario_a, usuario_b) VALUES ('DIRECTO', ?, ?) RETURNING *")
      .bind(userA, userB)
      .first<FilaChat>());
  return c.json(await chatJson(db, chat!, userA));
});

app.get("/chats/:id", async (c) => {
  const chat = await buscarChat(c.env.DB, c.req.param("id"));
  if (!chat) return c.body(null, 404);
  return c.json(await chatJson(c.env.DB, chat, paramUserId(c.req.query("userId"))));
});

app.get("/chats/:id/mensajes", async (c) => {
  const db = c.env.DB;
  const chat = await buscarChat(db, c.req.param("id"));
  if (!chat) return c.body(null, 404);
  // ?desde=id devuelve solo los mensajes posteriores a ese
  const desde = Number(c.req.query("desde")) || 0;
  const { results } = await db
    .prepare(`${SELECT_MENSAJES} WHERE m.chat_id = ? AND m.id > ? ORDER BY m.id`)
    .bind(chat.id, desde)
    .all<FilaMensaje>();
  return c.json(results.map(mensajeJson));
});

app.post("/chats/:id/mensajes", async (c) => {
  const db = c.env.DB;
  const chat = await buscarChat(db, c.req.param("id"));
  if (!chat) return c.body(null, 404);

  const b = await c.req.json<{ autorId: number; texto: string }>();
  const texto = String(b.texto ?? "").trim();
  if (texto.length === 0 || !(await participantesChat(db, chat)).includes(b.autorId)) {
    return c.body(null, 400);
  }

  const { id } = (await db
    .prepare("INSERT INTO mensajes (chat_id, autor_id, texto, timestamp) VALUES (?, ?, ?, ?) RETURNING id")
    .bind(chat.id, b.autorId, texto, Date.now())
    .first<{ id: number }>())!;
  const creado = await db.prepare(`${SELECT_MENSAJES} WHERE m.id = ?`).bind(id).first<FilaMensaje>();
  return c.json(mensajeJson(creado!), 201);
});

// El chat de un evento se crea la primera vez que alguien lo pide
app.get("/eventos/:id/chat", async (c) => {
  const db = c.env.DB;
  const ev = await buscarEvento(db, c.req.param("id"));
  if (!ev) return c.body(null, 404);
  await db.prepare("INSERT OR IGNORE INTO chats (tipo, evento_id) VALUES ('EVENTO', ?)").bind(ev.id).run();
  const chat = await db.prepare("SELECT * FROM chats WHERE evento_id = ?").bind(ev.id).first<FilaChat>();
  return c.json(await chatJson(db, chat!, paramUserId(c.req.query("userId"))));
});

// En producción llega como test.raanmdornes.com/dnd-quedamos/api/...; en local, como /api/...
const PREFIJO = "/dnd-quedamos";

export default {
  fetch(req: Request, env: CloudflareBindings, ctx: ExecutionContext) {
    const url = new URL(req.url);
    if (url.pathname.startsWith(PREFIJO + "/")) {
      url.pathname = url.pathname.slice(PREFIJO.length);
      req = new Request(url, req);
    }
    return app.fetch(req, env, ctx);
  },
};

// Token que se graba en el tag NFC: solo lo obtiene el organizador
app.get("/eventos/:id/nfc-token", async (c) => {
  const eventoId = Number(c.req.param("id"));
  const userId = c.get("userId");
  if (userId === null) return c.json({ error: "No autenticado" }, 401);

  const evento = await c.env.DB.prepare(
    "SELECT id, organizador_id FROM eventos WHERE id = ?"
  ).bind(eventoId).first<{ id: number; organizador_id: number }>();

  if (!evento) return c.json({ error: "Evento no encontrado" }, 404);
  if (evento.organizador_id !== userId) return c.json({ error: "No autorizado" }, 403);

  const token = await generarTokenNfc(evento.id, evento.organizador_id, c.env.NFC_SECRET);
  return c.json({ eventoId: evento.id, token });
});

// Comprueba el token leído por el jugador. La asistencia no se guarda en la base de datos
app.post("/eventos/:id/validar-nfc", async (c) => {
  const eventoId = Number(c.req.param("id"));
  const { token } = await c.req.json<{ token: string }>();

  const evento = await c.env.DB.prepare(
    "SELECT id, organizador_id FROM eventos WHERE id = ?"
  ).bind(eventoId).first<{ id: number; organizador_id: number }>();

  if (!evento) return c.json({ error: "Evento no encontrado" }, 404);

  const esValido = await validarTokenNfc(
    token,
    evento.id,
    evento.organizador_id,
    c.env.NFC_SECRET
  );

  if (!esValido) {
    return c.json({ error: "Tag NFC inválido o falsificado" }, 401);
  }

  return c.json({ validado: true });
});
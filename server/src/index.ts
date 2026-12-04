import { Hono } from "hono";

const app = new Hono<{ Bindings: CloudflareBindings }>().basePath("/api");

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
  const { results } = await db
    .prepare("SELECT usuario_id FROM participantes WHERE evento_id = ?")
    .bind(e.id)
    .all<{ usuario_id: number }>();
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
    participantes: results.map((r) => r.usuario_id),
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

export default app;

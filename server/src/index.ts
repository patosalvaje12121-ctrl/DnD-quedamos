import { Hono } from "hono";

const app = new Hono<{ Bindings: CloudflareBindings }>().basePath("/api");

app.get("/health", async (c) => {
  await c.env.DB.prepare("SELECT 1").first();
  return c.json({ ok: true });
});

export default app;

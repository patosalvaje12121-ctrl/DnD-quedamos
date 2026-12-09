-- Migration number: 0001 	 2026-12-04T14:32:11.502Z

CREATE TABLE usuarios (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  nombre TEXT NOT NULL UNIQUE COLLATE NOCASE,
  imagen_id INTEGER NOT NULL DEFAULT 0,
  biografia TEXT NOT NULL DEFAULT '',
  password_hash TEXT NOT NULL,
  es_admin INTEGER NOT NULL DEFAULT 0,
  token TEXT UNIQUE
);

CREATE TABLE eventos (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  nombre TEXT NOT NULL,
  descripcion TEXT,
  fecha TEXT NOT NULL,
  id_image INTEGER NOT NULL,
  direccion TEXT,
  latitud REAL NOT NULL,
  longitud REAL NOT NULL,
  tipo_actividad TEXT,
  organizador_id INTEGER NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
  max_participantes INTEGER NOT NULL
);

CREATE TABLE participantes (
  evento_id INTEGER NOT NULL REFERENCES eventos(id) ON DELETE CASCADE,
  usuario_id INTEGER NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
  PRIMARY KEY (evento_id, usuario_id)
);

-- DIRECTO usa usuario_a/usuario_b; EVENTO usa evento_id y sus participantes salen de la tabla participantes
CREATE TABLE chats (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  tipo TEXT NOT NULL CHECK (tipo IN ('DIRECTO','EVENTO')),
  evento_id INTEGER UNIQUE REFERENCES eventos(id) ON DELETE CASCADE,
  usuario_a INTEGER REFERENCES usuarios(id) ON DELETE CASCADE,
  usuario_b INTEGER REFERENCES usuarios(id) ON DELETE CASCADE
);

CREATE TABLE mensajes (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  chat_id INTEGER NOT NULL REFERENCES chats(id) ON DELETE CASCADE,
  autor_id INTEGER NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
  texto TEXT NOT NULL,
  timestamp INTEGER NOT NULL
);

CREATE INDEX idx_mensajes_chat ON mensajes(chat_id, id);

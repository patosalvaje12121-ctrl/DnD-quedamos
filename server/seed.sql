-- Datos de ejemplo. Borra todo antes de insertar, así se puede volver a ejecutar.
-- Contraseñas: marco123, ana123, luis123, sara123 (password_hash es su SHA-256).
-- Necesita la migración 0002 (eventos.imagen_link).
-- Las fechas son relativas al momento de cargarlo y no se mueven solas: 4, 8 y del 10 al 17 son pasados.
-- Insignias: Marco todas; Luis sin Veterano ni Explorador; Ana Primera partida, Máster y Explorador; Sara ninguna.

DELETE FROM mensajes;
DELETE FROM chats;
DELETE FROM participantes;
DELETE FROM eventos;
DELETE FROM usuarios;

INSERT INTO usuarios (id, nombre, imagen_id, biografia, password_hash, es_admin) VALUES
  (1, 'Marco', 7, 'Máster de la campaña de los jueves.', '729205b953d3ed92521af557c6384d88964c37c38798772f2e107232a6d1ad7b', 1),
  (2, 'Ana',   4, 'Me encantan los one-shots de terror.', 'e82827b00b2ca8620beb37f879778c082b292a52270390cff35b6fe3157f4e8b', 0),
  (3, 'Luis',  3, 'Jugador de Curse of Strahd.', 'ec7908dc8241f0e4340266990dfe6001b1757084d891c6758bfaac826750009a', 0),
  (4, 'Sara',  6, '', '926b4b8a00cfab44b758450fa6bf188d4bf8541c2fd6b3d9b93d152d43a99f64', 0);

INSERT INTO eventos (id, nombre, descripcion, fecha, imagen_link, direccion, latitud, longitud, tipo_actividad, organizador_id, max_participantes) VALUES
  (1, 'Partida en la biblioteca', 'Sesión 0 de la nueva campaña. Traed fichas de personaje.', date('now', '+10 days') || 'T17:00:00Z', 'https://picsum.photos/id/1/1800/1200', 'Biblioteca María Zambrano, Ciudad Universitaria', 40.4508, -3.7277, 'ROL', 3, 6),
  (2, 'One-shot de terror', 'Aventura corta nivel 3. Plazas limitadas a 3 jugadores.', date('now', '+2 days') || 'T18:00:00Z', 'https://picsum.photos/id/2/1800/1200', 'Parque del Oeste, Madrid', 40.4296, -3.7244, 'ROL', 2, 3),
  (3, 'Taller de pintura de minis', 'Trae tus miniaturas, ponemos pinturas y pinceles.', date('now', '+12 days') || 'T16:00:00Z', 'https://picsum.photos/id/3/1800/1200', 'Calle de Embajadores 35, Lavapiés', 40.4087, -3.7012, 'WARGAME', 3, 10),
  (4, 'Campaña Curse of Strahd', 'Sesión 12. Seguimos en el castillo.', date('now', '-7 days') || 'T17:00:00Z', 'https://picsum.photos/id/4/1800/1200', 'Parque del Retiro, Madrid', 40.4153, -3.6844, 'ROL', 3, 5),
  (5, 'Noche de juegos de mesa', NULL, date('now', '+7 days') || 'T19:00:00Z', 'https://picsum.photos/id/5/1800/1200', NULL, 40.4260, -3.7040, 'JUEGOS_DE_MESA', 1, 8),
  (6, 'Torneo de Magic', 'Formato draft. Inscripción en la tienda.', date('now', '+14 days') || 'T10:00:00Z', 'https://picsum.photos/id/6/1800/1200', 'Calle de Fuencarral 80, Malasaña', 40.4255, -3.7018, 'TORNEO', 2, 32),
  (7, 'Convención de rol de Madrid', 'Mesas abiertas, charlas y tiendas durante todo el día.', date('now', '+30 days') || 'T09:00:00Z', 'https://picsum.photos/id/7/1800/1200', 'IFEMA, Madrid', 40.4637, -3.6164, 'CONVENCION', 3, 500),
  (8, 'Tarde de Catan', 'Partida amistosa con expansión.', date('now', '-1 days') || 'T17:00:00Z', 'https://picsum.photos/id/8/1800/1200', 'Plaza del Dos de Mayo, Madrid', 40.4270, -3.7038, 'JUEGOS_DE_MESA', 1, 4),
  (9, 'Partida rápida de rol', 'Empieza enseguida, ¡no llegues tarde!', strftime('%Y-%m-%dT%H:%M:%SZ', 'now', '+5 hours'), 'https://picsum.photos/id/9/1800/1200', 'Plaza de España, Madrid', 40.4233, -3.7122, 'ROL', 2, 5),
  (10, 'Draft de Magic', 'Draft entre amigos.', date('now', '-15 days') || 'T17:00:00Z', 'https://picsum.photos/id/10/1800/1200', 'Calle de Fuencarral 80, Malasaña', 40.4255, -3.7018, 'CARTAS', 2, 8),
  (11, 'Mazmorra en una tarde', 'Una mazmorra corta de nivel 1.', date('now', '-20 days') || 'T17:00:00Z', 'https://picsum.photos/id/11/1800/1200', 'Parque del Oeste, Madrid', 40.4296, -3.7244, 'ROL', 3, 4),
  (12, 'La campaña de Marco, sesión 6', 'Partida semanal.', date('now', '-10 days') || 'T17:00:00Z', 'https://picsum.photos/id/12/1800/1200', 'Calle de Embajadores 35, Lavapiés', 40.4087, -3.7012, 'ROL', 1, 5),
  (13, 'La campaña de Marco, sesión 5', 'Partida semanal.', date('now', '-17 days') || 'T17:00:00Z', 'https://picsum.photos/id/13/1800/1200', 'Calle de Embajadores 35, Lavapiés', 40.4087, -3.7012, 'ROL', 1, 5),
  (14, 'La campaña de Marco, sesión 4', 'Partida semanal.', date('now', '-24 days') || 'T17:00:00Z', 'https://picsum.photos/id/14/1800/1200', 'Calle de Embajadores 35, Lavapiés', 40.4087, -3.7012, 'ROL', 1, 5),
  (15, 'La campaña de Marco, sesión 3', 'Partida semanal.', date('now', '-31 days') || 'T17:00:00Z', 'https://picsum.photos/id/15/1800/1200', 'Calle de Embajadores 35, Lavapiés', 40.4087, -3.7012, 'ROL', 1, 5),
  (16, 'La campaña de Marco, sesión 2', 'Partida semanal.', date('now', '-38 days') || 'T17:00:00Z', 'https://picsum.photos/id/16/1800/1200', 'Calle de Embajadores 35, Lavapiés', 40.4087, -3.7012, 'ROL', 1, 5),
  (17, 'La campaña de Marco, sesión 1', 'Partida semanal.', date('now', '-45 days') || 'T17:00:00Z', 'https://picsum.photos/id/17/1800/1200', 'Calle de Embajadores 35, Lavapiés', 40.4087, -3.7012, 'ROL', 1, 5);

INSERT INTO participantes (evento_id, usuario_id) VALUES
  (1, 1), (1, 2), (1, 3), (1, 4),
  (2, 2), (2, 3), (2, 4),
  (3, 3), (3, 4),
  (4, 1), (4, 3),
  (5, 1),
  (6, 2), (6, 4),
  (8, 1), (8, 2), (8, 3),
  (9, 1), (9, 2),
  (10, 1), (10, 2),
  (11, 1), (11, 3),
  (12, 1), (12, 2), (12, 3),
  (13, 1), (13, 3),
  (14, 1), (14, 3),
  (15, 1), (15, 3),
  (16, 1), (16, 3),
  (17, 1), (17, 3);

INSERT INTO chats (id, tipo, evento_id, usuario_a, usuario_b) VALUES
  (1, 'DIRECTO', NULL, 1, 2),
  (2, 'DIRECTO', NULL, 1, 3),
  (3, 'EVENTO', 1, NULL, NULL),
  (4, 'EVENTO', 4, NULL, NULL);

INSERT INTO mensajes (chat_id, autor_id, texto, timestamp) VALUES
  (1, 2, '¡Hola Marco! ¿Vienes el viernes?', strftime('%s', 'now', '-30 minutes') * 1000),
  (1, 1, '¡Claro! Llevo los dados.',          strftime('%s', 'now', '-28 minutes') * 1000),
  (1, 2, 'Perfecto, nos vemos allí 🐉',       strftime('%s', 'now', '-27 minutes') * 1000),
  (2, 3, '¿Me prestas el Manual del Jugador?', strftime('%s', 'now', '-120 minutes') * 1000),
  (3, 4, 'Yo llevo snacks 🍕',                strftime('%s', 'now', '-90 minutes') * 1000),
  (3, 3, 'Yo hago de DM esta vez',            strftime('%s', 'now', '-80 minutes') * 1000),
  (3, 2, '¡Genial!',                          strftime('%s', 'now', '-75 minutes') * 1000),
  (4, 3, 'Strahd nos espera… 🧛',             strftime('%s', 'now', '-8 days') * 1000);

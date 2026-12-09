-- Datos de ejemplo. Borra todo antes de insertar, así se puede volver a ejecutar.
-- Contraseñas: marco123, ana123, luis123, sara123 (password_hash es su SHA-256).
-- Las fechas son relativas al momento de cargarlo: el evento 4 queda en el pasado y el resto en el futuro.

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
  (1, 'Partida en la biblioteca', 'Sesión 0 de la nueva campaña. Traed fichas de personaje.', date('now', '+17 days') || 'T17:00:00Z', 'https://picsum.photos/id/1/1800/1200', 'Biblioteca María Zambrano, Ciudad Universitaria', 40.4508, -3.7277, 'ROL', 3, 6),
  (2, 'One-shot de terror', 'Aventura corta nivel 3. Plazas limitadas a 3 jugadores.', date('now', '+15 days') || 'T18:00:00Z', 'https://picsum.photos/id/2/1800/1200', 'Parque del Oeste, Madrid', 40.4296, -3.7244, 'ROL', 2, 3),
  (3, 'Taller de pintura de minis', 'Trae tus miniaturas, ponemos pinturas y pinceles.', date('now', '+21 days') || 'T16:00:00Z', 'https://picsum.photos/id/3/1800/1200', 'Calle de Embajadores 35, Lavapiés', 40.4087, -3.7012, 'WARGAME', 4, 10),
  (4, 'Campaña Curse of Strahd', 'Sesión 12. Seguimos en el castillo.', date('now', '-19 days') || 'T17:00:00Z', 'https://picsum.photos/id/4/1800/1200', 'Parque del Retiro, Madrid', 40.4153, -3.6844, 'ROL', 3, 5),
  (5, 'Noche de juegos de mesa', NULL, date('now', '+60 days') || 'T19:00:00Z', 'https://picsum.photos/id/5/1800/1200', NULL, 40.4260, -3.7040, 'JUEGOS_DE_MESA', 1, 8),
  (6, 'Torneo de Magic', 'Formato draft. Inscripción en la tienda.', date('now', '+14 days') || 'T10:00:00Z', 'https://picsum.photos/id/6/1800/1200', 'Calle de Fuencarral 80, Malasaña', 40.4255, -3.7018, 'TORNEO', 2, 32),
  (7, 'Convención de rol de Madrid', 'Mesas abiertas, charlas y tiendas durante todo el día.', date('now', '+29 days') || 'T09:00:00Z', 'https://picsum.photos/id/7/1800/1200', 'IFEMA, Madrid', 40.4637, -3.6164, 'CONVENCION', 4, 500);

INSERT INTO participantes (evento_id, usuario_id) VALUES
  (1, 1), (1, 2), (1, 3), (1, 4),
  (2, 2), (2, 3), (2, 4),
  (3, 4),
  (4, 1), (4, 3),
  (5, 1),
  (6, 2), (6, 4);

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
  (4, 3, 'Strahd nos espera… 🧛',             strftime('%s', 'now', '-300 minutes') * 1000);

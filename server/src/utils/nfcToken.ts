// HMAC-SHA256 de evento y máster: sin el secreto del servidor no se puede falsificar un tag
export async function generarTokenNfc(
  eventoId: number,
  masterId: number,
  secret: string
): Promise<string> {
  const encoder = new TextEncoder();
  const key = await crypto.subtle.importKey(
    'raw',
    encoder.encode(secret),
    { name: 'HMAC', hash: 'SHA-256' },
    false,
    ['sign']
  );

  const mensaje = `evento:${eventoId}:master:${masterId}`;
  const signature = await crypto.subtle.sign('HMAC', key, encoder.encode(mensaje));

  // Convertir ArrayBuffer a hexadecimal (igual que .hex() en Okio)
  return Array.from(new Uint8Array(signature))
    .map((b) => b.toString(16).padStart(2, '0'))
    .join('');
}

export async function validarTokenNfc(
  tokenRecibido: string,
  eventoId: number,
  masterId: number,
  secret: string
): Promise<boolean> {
  const tokenEsperado = await generarTokenNfc(eventoId, masterId, secret);
  // Comparación en tiempo constante para evitar timing attacks
  if (tokenRecibido.length !== tokenEsperado.length) return false;
  let diff = 0;
  for (let i = 0; i < tokenRecibido.length; i++) {
    diff |= tokenRecibido.charCodeAt(i) ^ tokenEsperado.charCodeAt(i);
  }
  return diff === 0;
}
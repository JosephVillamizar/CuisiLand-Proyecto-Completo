const { cyrb53 } = require('./cyrb53.js');

const clave = process.argv[2];
if (!clave) {
  console.error('Uso: node herramientas/generar-clave-docente.js "tu nueva clave"');
  process.exit(1);
}
console.log('const CLAVE_DOCENTE_HASH=' + cyrb53(clave.trim()) + ';');

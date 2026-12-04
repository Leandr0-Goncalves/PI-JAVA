import { cpSync, existsSync, readdirSync, realpathSync, rmSync } from 'node:fs';
import { dirname, join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

// Resolve as pastas do projeto antes de copiar os arquivos.
const projectRoot = realpathSync(resolve(dirname(fileURLToPath(import.meta.url)), '..'));
const source = join(projectRoot, 'frontend', 'dist');
const destination = join(projectRoot, 'src', 'main', 'resources', 'static');
// Confere a compilação e o destino dos recursos gerados.
if (!existsSync(join(source, 'index.html'))) throw new Error('Compile a interface antes de sincronizar.');
if (realpathSync(destination) !== destination) throw new Error('Destino de recursos inesperado.');
// Substitui somente os arquivos gerados para a interface.
for (const child of readdirSync(destination)) rmSync(join(destination, child), { recursive: true, force: true });
for (const child of readdirSync(source)) cpSync(join(source, child), join(destination, child), { recursive: true });
console.log('Interface atualizada em src/main/resources/static.');

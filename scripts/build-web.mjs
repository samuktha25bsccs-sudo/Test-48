import { cp, mkdir } from 'node:fs/promises';
import { resolve } from 'node:path';

const root = process.cwd();
const output = resolve(root, 'www');

await mkdir(output, { recursive: true });

for (const entry of ['index.html', 'icon.svg', 'manifest.json', 'src']) {
  await cp(resolve(root, entry), resolve(output, entry), {
    recursive: true,
    force: true,
  });
}

console.log(`Prepared offline Android web assets in ${output}`);

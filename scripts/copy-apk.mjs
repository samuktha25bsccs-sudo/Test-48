import { copyFile, mkdir } from 'node:fs/promises';
import { resolve } from 'node:path';

const root = process.cwd();
const source = resolve(root, 'android/app/build/outputs/apk/debug/app-debug.apk');
const outputDirectory = resolve(root, 'apk');
const output = resolve(outputDirectory, 'autiroutine-1.0.0-debug.apk');

await mkdir(outputDirectory, { recursive: true });
await copyFile(source, output);
console.log(`APK copied to ${output}`);

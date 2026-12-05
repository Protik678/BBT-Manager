import path from "node:path";
import { fileURLToPath } from "node:url";

const here = path.dirname(fileURLToPath(import.meta.url));
export default {
  input: path.join(here, "src/webadb-entry.mjs"),
  resolve: {
    modules: [path.resolve(here, "../website/node_modules"), "node_modules"],
  },
  output: {
    file: path.join(here, "assets/webadb-bundle.js"),
    format: "iife",
    name: "BBTWebAdb",
    minify: true,
  },
};

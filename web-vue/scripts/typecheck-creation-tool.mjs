import ts from 'typescript'
import path from 'node:path'
import process from 'node:process'

const configPath = ts.findConfigFile(process.cwd(), ts.sys.fileExists, 'tsconfig.json')
if (!configPath) throw new Error('tsconfig.json not found')

const config = ts.readConfigFile(configPath, ts.sys.readFile)
if (config.error) {
  console.error(ts.formatDiagnosticsWithColorAndContext([config.error], formatHost()))
  process.exit(1)
}

const parsed = ts.parseJsonConfigFileContent(config.config, ts.sys, path.dirname(configPath))
const program = ts.createProgram({ rootNames: parsed.fileNames, options: parsed.options })
const featureSegment = `${path.sep}features${path.sep}creation-tool${path.sep}`
const diagnostics = ts.getPreEmitDiagnostics(program).filter((diagnostic) => (
  diagnostic.file?.fileName.includes(featureSegment)
))

if (diagnostics.length > 0) {
  console.error(ts.formatDiagnosticsWithColorAndContext(diagnostics, formatHost()))
  process.exit(1)
}

console.log('AI creation tool typecheck passed')

function formatHost() {
  return {
    getCanonicalFileName: (fileName) => fileName,
    getCurrentDirectory: () => process.cwd(),
    getNewLine: () => ts.sys.newLine,
  }
}

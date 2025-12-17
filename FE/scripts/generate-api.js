/* eslint-disable no-undef */
import path from 'path'
import { generateApi } from 'swagger-typescript-api'
import { fileURLToPath } from 'url'

const __filename = fileURLToPath(import.meta.url)
const __dirname = path.dirname(__filename)

/*
 * This script generates TypeScript interfaces and API client from the Backend's Swagger Docs.
 * Usage: npm run generate-api
 */

// Configuration
const SWAGGER_URL = 'http://localhost:8080/v3/api-docs' // URL to your API Gateway Swagger/OpenAPI docs
const OUTPUT_PATH = path.resolve(__dirname, '../src/api')
const OUTPUT_FILE = 'generated-types.ts'

console.log(`🚀 Starting API Generation from: ${SWAGGER_URL}`)

generateApi({
  name: OUTPUT_FILE,
  output: OUTPUT_PATH,
  url: SWAGGER_URL,
  httpClientType: 'axios', // We use axios
  generateClient: true, // Generate the API class
  generateResponses: true,
  unwrapResponseData: true, // Unwrap axios response directly
  prettier: {
    // Pretty print the output
    printWidth: 120,
    tabWidth: 2,
    trailingComma: 'all',
    parser: 'typescript',
  },
  // Use hooks to customize the generation if needed
  hooks: {
    // onCreateComponent: (component) => { ... },
  },
})
  .then(({ files }) => {
    files.forEach(({ name }) => {
      console.log(`✅ Generated: ${name} at ${OUTPUT_PATH}`)
    })
    console.log(
      `\n⚠️  IMPORTANT: Now configure the generated client to use your custom Axios Instance.`,
    )
    console.log(`   In your code, initialize the API class like this:`)
    console.log(`   import { Api } from '@/api/generated-types';`)
    console.log(`   import apiClient from '@/services/api';`)
    console.log(`   export const api = new Api({ instance: apiClient });`)
  })
  .catch((e) => {
    console.error('❌ API Generation Failed:', e)
    process.exit(1)
  })

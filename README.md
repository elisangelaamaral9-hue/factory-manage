# Factory Frontend (Vue 3 + Vite + TS)

## Requisitos
- Node.js 18+ (recomendado)
- Backend Spring Boot rodando em http://localhost:8080
- CORS liberado para http://localhost:5173

## Rodar
```bash
npm install
npm run dev
```

Abra: http://localhost:5173

## Ajustar endpoints
Por padrão este front chama:
- GET  http://localhost:8080/products
- POST http://localhost:8080/products

Se suas rotas forem diferentes, altere em:
- `src/App.vue` (paths do load/create)
- ou em `src/api.ts` (BASE_URL)

# Dockerfile pour Service GraphQL Dashboard
FROM node:18-alpine

WORKDIR /app

# 1. Installer les dépendances système nécessaires
RUN apk add --no-cache curl

# 2. Copier les fichiers de configuration
COPY package*.json ./
COPY nest-cli.json ./
COPY tsconfig*.json ./

# 3. Installer TOUTES les dépendances (y compris devDependencies)
RUN npm ci

# 4. Copier le code source et le build
COPY src ./src
COPY .env ./

# 5. Build l'application (nest est maintenant disponible)
RUN npm run build

# 6. Optionnel: Supprimer les devDependencies pour réduire la taille
RUN npm prune --production

# 7. Exposer le port
EXPOSE 8083

# 8. Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=10s --retries=3 \
  CMD curl -f http://localhost:8083/health || exit 1

# 9. Commande de démarrage
CMD ["node", "dist/main.js"]

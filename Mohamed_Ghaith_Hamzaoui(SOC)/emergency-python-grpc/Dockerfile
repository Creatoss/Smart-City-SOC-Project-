# Étape 1: Image de base Python
FROM python:3.11-slim

# Étape 2: Définir le répertoire de travail
WORKDIR /app

# Étape 3: Copier les fichiers de dépendances
COPY requirements.txt .

# Étape 4: Installer les dépendances
RUN pip install --no-cache-dir -r requirements.txt

# Étape 5: Copier le code source
COPY . .

# Étape 6: Générer les fichiers gRPC
RUN python -m grpc_tools.protoc \
    -I. \
    --python_out=. \
    --grpc_python_out=. \
    emergency.proto

# Étape 7: Exposer les ports
EXPOSE 8084 


# Étape 8: Variables d'environnement
ENV PYTHONUNBUFFERED=1
ENV GRPC_PORT=8084
ENV REST_API_URL=http://rest-service:5000/api/emergencies

# Étape 9: Commande par défaut
CMD ["python", "server.py"]

# Mon-PFE Backend

Backend Node.js/Express pour l'application Mon-PFE avec MongoDB.

## Installation

1. Installer les dépendances :
```bash
npm install
```

2. Créer le fichier `.env` (copier depuis `.env.example`) :
```bash
copy .env.example .env
```

3. Démarrer MongoDB localement ou utiliser MongoDB Atlas.

## Configuration

Le fichier `.env` doit contenir :
```
PORT=3000
MONGODB_URI=mongodb://localhost:27017/mon-pfe
JWT_SECRET=mon_pfe_secret_key_change_in_production_2024
NODE_ENV=development
```

Pour MongoDB Atlas, utilisez :
```
MONGODB_URI=mongodb+srv://username:password@cluster.mongodb.net/mon-pfe
```

## Démarrage

```bash
# Mode développement (avec nodemon)
npm run dev

# Mode production
npm start
```

Le serveur démarre sur `http://localhost:3000`

## API Endpoints

### Authentication

- `POST /api/auth/register` - Inscription
- `POST /api/auth/login` - Connexion
- `GET /api/auth/me` - Récupérer l'utilisateur actuel

### Health Check

- `GET /api/health` - Vérifier que le serveur fonctionne

## Structure

```
mon-pfe-backend/
├── models/
│   └── User.js          # Modèle utilisateur
├── routes/
│   ├── auth.js          # Routes d'authentification
│   ├── jobs.js          # Routes des offres
│   ├── applications.js   # Routes des candidatures
│   ├── stats.js         # Routes des statistiques
│   └── savedJobs.js     # Routes des offres sauvegardées
├── server.js            # Point d'entrée
├── package.json
└── .env                 # Variables d'environnement
```


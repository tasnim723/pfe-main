# Guide de Configuration Backend - Mon-PFE

## Prérequis
- Node.js (v14 ou supérieur)
- MongoDB (local ou MongoDB Atlas)
- npm ou yarn

## Installation

### 1. Créer le projet
```bash
mkdir mon-pfe-backend
cd mon-pfe-backend
npm init -y
```

### 2. Installer les dépendances
```bash
npm install express mongoose cors dotenv jsonwebtoken bcryptjs
npm install -D nodemon
```

### 3. Structure du projet
```
mon-pfe-backend/
├── server.js
├── .env
├── config/
│   └── database.js
├── models/
│   ├── User.js
│   ├── Job.js
│   ├── Application.js
│   └── SavedJob.js
├── routes/
│   ├── auth.js
│   ├── jobs.js
│   ├── applications.js
│   └── stats.js
├── controllers/
│   ├── authController.js
│   ├── jobController.js
│   ├── applicationController.js
│   └── statsController.js
└── middleware/
    └── auth.js
```

### 4. Configuration MongoDB

#### Option 1: MongoDB Local
```bash
# Installer MongoDB
# Windows: Télécharger depuis mongodb.com
# Mac: brew install mongodb-community
# Linux: sudo apt-get install mongodb

# Démarrer MongoDB
mongod
```

#### Option 2: MongoDB Atlas (Cloud)
1. Créer un compte sur https://www.mongodb.com/cloud/atlas
2. Créer un cluster gratuit
3. Obtenir la connection string

### 5. Fichier .env
```env
PORT=3000
MONGODB_URI=mongodb://localhost:27017/mon-pfe
# Ou pour MongoDB Atlas:
# MONGODB_URI=mongodb+srv://username:password@cluster.mongodb.net/mon-pfe
JWT_SECRET=votre_secret_jwt_tres_securise
NODE_ENV=development
```

### 6. Exemple server.js
```javascript
const express = require('express');
const mongoose = require('mongoose');
const cors = require('cors');
require('dotenv').config();

const app = express();

// Middleware
app.use(cors());
app.use(express.json());

// Database connection
mongoose.connect(process.env.MONGODB_URI)
  .then(() => console.log('✅ MongoDB connected'))
  .catch(err => console.error('❌ MongoDB connection error:', err));

// Routes
app.use('/api/auth', require('./routes/auth'));
app.use('/api/jobs', require('./routes/jobs'));
app.use('/api/applications', require('./routes/applications'));
app.use('/api/stats', require('./routes/stats'));

const PORT = process.env.PORT || 3000;
app.listen(PORT, () => {
  console.log(`🚀 Server running on port ${PORT}`);
});
```

### 7. Exemple Model User.js
```javascript
const mongoose = require('mongoose');
const bcrypt = require('bcryptjs');

const userSchema = new mongoose.Schema({
  email: { type: String, required: true, unique: true },
  password: { type: String, required: true },
  firstName: String,
  lastName: String,
  role: { type: String, enum: ['student', 'company'], required: true },
  phone: String,
  university: String,
  specialty: String,
  year: Number,
  profileImage: String,
  companyName: String,
  companyDescription: String,
  companyLocation: String
}, { timestamps: true });

userSchema.pre('save', async function(next) {
  if (!this.isModified('password')) return next();
  this.password = await bcrypt.hash(this.password, 10);
  next();
});

module.exports = mongoose.model('User', userSchema);
```

### 8. Démarrer le serveur
```bash
# Development
npm run dev

# Production
node server.js
```

### 9. Mettre à jour l'URL dans l'application Android
Dans `app/src/main/java/com/example/pfe/api/RetrofitClient.java`, changer:
```java
private static final String BASE_URL = "http://your-backend-url.com/api/";
```
Par votre URL réelle, par exemple:
```java
private static final String BASE_URL = "http://192.168.1.100:3000/api/"; // Pour émulateur Android
// ou
private static final String BASE_URL = "http://10.0.2.2:3000/api/"; // Pour émulateur Android Studio
// ou
private static final String BASE_URL = "https://your-domain.com/api/"; // Pour production
```

## Test de l'API

Utiliser Postman ou curl pour tester:

```bash
# Test login
curl -X POST http://localhost:3000/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"password123"}'
```

## Déploiement

### Option 1: Heroku
```bash
heroku create mon-pfe-backend
heroku config:set MONGODB_URI=your_mongodb_uri
git push heroku main
```

### Option 2: Vercel / Netlify
Suivre la documentation de chaque plateforme pour déployer une API Node.js

### Option 3: VPS
Utiliser PM2 pour gérer le processus Node.js en production


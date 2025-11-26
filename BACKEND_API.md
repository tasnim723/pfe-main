# Backend API Documentation - Mon-PFE

## Architecture
- **Database**: MongoDB
- **Backend Framework**: Node.js + Express (recommandé)
- **Authentication**: JWT (JSON Web Tokens)

## Base URL
```
http://your-backend-url.com/api/
```

## Endpoints

### Authentication

#### POST /auth/login
Login utilisateur
```json
Request Body:
{
  "email": "user@example.com",
  "password": "password123"
}

Response:
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "jwt_token_here",
    "user": {
      "_id": "user_id",
      "email": "user@example.com",
      "firstName": "Ahmed",
      "lastName": "Ben Ali",
      "role": "student",
      ...
    }
  }
}
```

#### POST /auth/register
Inscription utilisateur
```json
Request Body:
{
  "email": "user@example.com",
  "password": "password123",
  "firstName": "Ahmed",
  "lastName": "Ben Ali",
  "role": "student",
  "phone": "+216 XX XXX XXX",
  "university": "Université de Tunis El Manar",
  "specialty": "Ingénierie Informatique",
  "year": 3
}
```

#### GET /auth/me
Récupérer l'utilisateur actuel
```
Headers: Authorization: Bearer {token}
```

### Jobs

#### GET /jobs
Récupérer la liste des offres
```
Query Parameters:
- domain: string (optional) - "informatique", "marketing", "finance", "genie"
- location: string (optional)
- search: string (optional)
- page: number (optional, default: 1)
- limit: number (optional, default: 20)
```

#### GET /jobs/:id
Récupérer une offre par ID

#### GET /jobs/featured
Récupérer les offres à la une

#### POST /jobs
Créer une nouvelle offre (nécessite authentification)
```
Headers: Authorization: Bearer {token}
Body: Job object
```

### Applications

#### GET /applications
Récupérer les candidatures
```
Query Parameters:
- studentId: string (optional)
- jobId: string (optional)
- status: string (optional) - "pending", "accepted", "rejected"
```

#### POST /applications
Créer une candidature
```
Headers: Authorization: Bearer {token}
Body: {
  "studentId": "user_id",
  "jobId": "job_id",
  "coverLetter": "optional",
  "cv": "optional"
}
```

### Statistics

#### GET /stats/overview
Récupérer les statistiques générales
```json
Response:
{
  "success": true,
  "data": {
    "activeJobs": 250,
    "companies": 150,
    "students": 2000
  }
}
```

#### GET /stats/domains
Récupérer les statistiques par domaine
```json
Response:
{
  "success": true,
  "data": [
    {"domain": "informatique", "count": 125},
    {"domain": "marketing", "count": 45},
    {"domain": "finance", "count": 38},
    {"domain": "genie", "count": 42}
  ]
}
```

### Saved Jobs (Favorites)

#### GET /users/:userId/saved
Récupérer les offres sauvegardées

#### POST /users/:userId/saved/:jobId
Sauvegarder une offre

#### DELETE /users/:userId/saved/:jobId
Retirer une offre des sauvegardes

## MongoDB Schema

### Users Collection
```javascript
{
  _id: ObjectId,
  email: String (unique, required),
  password: String (hashed, required),
  firstName: String,
  lastName: String,
  role: String (enum: ["student", "company"], required),
  phone: String,
  university: String, // for students
  specialty: String, // for students
  year: Number, // for students
  profileImage: String,
  companyName: String, // for companies
  companyDescription: String, // for companies
  companyLocation: String, // for companies
  createdAt: Date,
  updatedAt: Date
}
```

### Jobs Collection
```javascript
{
  _id: ObjectId,
  title: String (required),
  description: String (required),
  companyId: ObjectId (ref: "users", required),
  domain: String (enum: ["informatique", "marketing", "finance", "genie"], required),
  location: String,
  duration: Number, // in months
  skills: [String],
  requirements: String,
  status: String (enum: ["active", "closed", "pending"], default: "active"),
  createdAt: Date,
  updatedAt: Date
}
```

### Applications Collection
```javascript
{
  _id: ObjectId,
  studentId: ObjectId (ref: "users", required),
  jobId: ObjectId (ref: "jobs", required),
  status: String (enum: ["pending", "accepted", "rejected"], default: "pending"),
  coverLetter: String,
  cv: String,
  appliedAt: Date,
  responseAt: Date
}
```

### SavedJobs Collection
```javascript
{
  _id: ObjectId,
  userId: ObjectId (ref: "users", required),
  jobId: ObjectId (ref: "jobs", required),
  savedAt: Date
}
```

## Backend Setup (Node.js + Express + MongoDB)

### Installation
```bash
npm init -y
npm install express mongoose cors dotenv jsonwebtoken bcryptjs
npm install -D nodemon
```

### Project Structure
```
backend/
├── server.js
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
├── middleware/
│   └── auth.js
└── .env
```

### Environment Variables (.env)
```
PORT=3000
MONGODB_URI=mongodb://localhost:27017/mon-pfe
JWT_SECRET=your_secret_key_here
```

### Example server.js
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
  .then(() => console.log('MongoDB connected'))
  .catch(err => console.error('MongoDB connection error:', err));

// Routes
app.use('/api/auth', require('./routes/auth'));
app.use('/api/jobs', require('./routes/jobs'));
app.use('/api/applications', require('./routes/applications'));
app.use('/api/stats', require('./routes/stats'));

const PORT = process.env.PORT || 3000;
app.listen(PORT, () => {
  console.log(`Server running on port ${PORT}`);
});
```

## Notes
- Tous les endpoints nécessitant une authentification doivent inclure le header `Authorization: Bearer {token}`
- Les mots de passe doivent être hashés avec bcrypt
- Utiliser JWT pour l'authentification
- Implémenter la validation des données côté serveur
- Gérer les erreurs de manière appropriée


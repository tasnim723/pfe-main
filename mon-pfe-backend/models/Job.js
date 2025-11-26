const mongoose = require('mongoose');

const jobSchema = new mongoose.Schema({
  title: {
    type: String,
    required: [true, 'Le titre est requis'],
    trim: true
  },
  description: {
    type: String,
    required: [true, 'La description est requise']
  },
  companyId: {
    type: mongoose.Schema.Types.ObjectId,
    ref: 'User',
    required: true
  },
  domain: {
    type: String,
    required: [true, 'Le domaine est requis'],
    enum: ['informatique', 'marketing', 'finance', 'genie']
  },
  location: {
    type: String,
    default: 'Tunis'
  },
  duration: {
    type: Number, // in months
    default: 6
  },
  skills: [{
    type: String
  }],
  requirements: {
    type: String
  },
  status: {
    type: String,
    enum: ['active', 'closed', 'pending'],
    default: 'active'
  }
}, {
  timestamps: true
});

module.exports = mongoose.model('Job', jobSchema);

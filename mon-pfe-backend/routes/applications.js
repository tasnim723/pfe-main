const express = require('express');
const router = express.Router();
const Application = require('../models/Application');
const Job = require('../models/Job');
const auth = require('../middleware/auth');

// Apply for a job (Student only)
router.post('/', auth, async (req, res) => {
  try {
    if (req.userData.role !== 'student') {
      return res.status(403).json({ success: false, message: 'Seuls les étudiants peuvent postuler' });
    }

    const { jobId, coverLetter, cv } = req.body;

    // Check if job exists and is active
    const job = await Job.findById(jobId);
    if (!job) {
      return res.status(404).json({ success: false, message: 'Offre non trouvée' });
    }
    if (job.status !== 'active') {
      return res.status(400).json({ success: false, message: 'Cette offre n\'est plus active' });
    }

    // Check if already applied
    const existingApplication = await Application.findOne({
      studentId: req.userData.userId,
      jobId: jobId
    });

    if (existingApplication) {
      return res.status(400).json({ success: false, message: 'Vous avez déjà postulé à cette offre' });
    }

    const application = new Application({
      studentId: req.userData.userId,
      jobId,
      coverLetter,
      cv
    });

    await application.save();

    res.status(201).json({
      success: true,
      message: 'Candidature envoyée avec succès',
      data: application
    });
  } catch (error) {
    res.status(400).json({ success: false, message: error.message });
  }
});

// Get applications
router.get('/', auth, async (req, res) => {
  try {
    let query = {};

    if (req.userData.role === 'student') {
      // Students see their own applications
      query.studentId = req.userData.userId;
    } else if (req.userData.role === 'company') {
      // Companies see applications for their jobs
      // First find all jobs by this company
      const jobs = await Job.find({ companyId: req.userData.userId });
      const jobIds = jobs.map(job => job._id);
      query.jobId = { $in: jobIds };
    }

    // Filters
    if (req.query.status) {
      query.status = req.query.status;
    }
    if (req.query.jobId) {
      query.jobId = req.query.jobId;
    }

    const applications = await Application.find(query)
      .populate('jobId', 'title companyId domain location')
      .populate('studentId', 'firstName lastName email phone university specialty year')
      .sort({ appliedAt: -1 });

    res.json({
      success: true,
      data: applications
    });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
});

// Update application status (Company only)
router.put('/:id/status', auth, async (req, res) => {
  try {
    if (req.userData.role !== 'company') {
      return res.status(403).json({ success: false, message: 'Non autorisé' });
    }

    const { status } = req.body;
    if (!['pending', 'accepted', 'rejected'].includes(status)) {
      return res.status(400).json({ success: false, message: 'Statut invalide' });
    }

    const application = await Application.findById(req.params.id).populate('jobId');

    if (!application) {
      return res.status(404).json({ success: false, message: 'Candidature non trouvée' });
    }

    // Verify company owns the job
    const job = await Job.findById(application.jobId._id);
    if (job.companyId.toString() !== req.userData.userId) {
      return res.status(403).json({ success: false, message: 'Non autorisé' });
    }

    application.status = status;
    application.responseAt = Date.now();
    await application.save();

    res.json({
      success: true,
      message: 'Statut mis à jour',
      data: application
    });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
});

module.exports = router;

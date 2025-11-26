const express = require('express');
const router = express.Router();
const Job = require('../models/Job');
const auth = require('../middleware/auth');

// Get all jobs with filters
router.get('/', async (req, res) => {
  try {
    const { domain, location, search, page = 1, limit = 20 } = req.query;
    const query = { status: 'active' };

    if (domain) {
      query.domain = domain;
    }

    if (location) {
      query.location = { $regex: location, $options: 'i' };
    }

    if (search) {
      query.$or = [
        { title: { $regex: search, $options: 'i' } },
        { description: { $regex: search, $options: 'i' } },
        { skills: { $regex: search, $options: 'i' } }
      ];
    }

    const jobs = await Job.find(query)
      .populate('companyId', 'firstName lastName companyName companyLocation email')
      .sort({ createdAt: -1 })
      .limit(limit * 1)
      .skip((page - 1) * limit);

    const count = await Job.countDocuments(query);

    res.json({
      success: true,
      data: jobs,
      totalPages: Math.ceil(count / limit),
      currentPage: page
    });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
});

// Get featured jobs (latest 5 active jobs)
router.get('/featured', async (req, res) => {
  try {
    const jobs = await Job.find({ status: 'active' })
      .populate('companyId', 'firstName lastName companyName companyLocation')
      .sort({ createdAt: -1 })
      .limit(5);

    res.json({
      success: true,
      data: jobs
    });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
});

// Get single job
router.get('/:id', async (req, res) => {
  try {
    const job = await Job.findById(req.params.id)
      .populate('companyId', 'firstName lastName companyName companyLocation email phone');

    if (!job) {
      return res.status(404).json({ success: false, message: 'Offre non trouvée' });
    }

    res.json({
      success: true,
      data: job
    });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
});

// Create job (Company only)
router.post('/', auth, async (req, res) => {
  try {
    if (req.userData.role !== 'company') {
      return res.status(403).json({ success: false, message: 'Seules les entreprises peuvent créer des offres' });
    }

    const job = new Job({
      ...req.body,
      companyId: req.userData.userId
    });

    await job.save();

    res.status(201).json({
      success: true,
      data: job,
      message: 'Offre créée avec succès'
    });
  } catch (error) {
    res.status(400).json({ success: false, message: error.message });
  }
});

// Update job (Owner only)
router.put('/:id', auth, async (req, res) => {
  try {
    const job = await Job.findById(req.params.id);

    if (!job) {
      return res.status(404).json({ success: false, message: 'Offre non trouvée' });
    }

    if (job.companyId.toString() !== req.userData.userId) {
      return res.status(403).json({ success: false, message: 'Non autorisé' });
    }

    const updatedJob = await Job.findByIdAndUpdate(req.params.id, req.body, { new: true });

    res.json({
      success: true,
      data: updatedJob,
      message: 'Offre mise à jour'
    });
  } catch (error) {
    res.status(400).json({ success: false, message: error.message });
  }
});

// Delete job (Owner only)
router.delete('/:id', auth, async (req, res) => {
  try {
    const job = await Job.findById(req.params.id);

    if (!job) {
      return res.status(404).json({ success: false, message: 'Offre non trouvée' });
    }

    if (job.companyId.toString() !== req.userData.userId) {
      return res.status(403).json({ success: false, message: 'Non autorisé' });
    }

    await Job.findByIdAndDelete(req.params.id);

    res.json({
      success: true,
      message: 'Offre supprimée'
    });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
});

module.exports = router;

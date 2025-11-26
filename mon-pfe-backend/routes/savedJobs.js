const express = require('express');
const router = express.Router();
const SavedJob = require('../models/SavedJob');
const auth = require('../middleware/auth');

// Get saved jobs for a user
router.get('/users/:userId/saved', auth, async (req, res) => {
  try {
    if (req.userData.userId !== req.params.userId) {
      return res.status(403).json({ success: false, message: 'Non autorisé' });
    }

    const savedJobs = await SavedJob.find({ userId: req.params.userId })
      .populate({
        path: 'jobId',
        populate: { path: 'companyId', select: 'firstName lastName companyName' }
      })
      .sort({ savedAt: -1 });

    res.json({
      success: true,
      data: savedJobs
    });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
});

// Save a job
router.post('/users/:userId/saved/:jobId', auth, async (req, res) => {
  try {
    if (req.userData.userId !== req.params.userId) {
      return res.status(403).json({ success: false, message: 'Non autorisé' });
    }

    const existingSave = await SavedJob.findOne({
      userId: req.params.userId,
      jobId: req.params.jobId
    });

    if (existingSave) {
      return res.status(400).json({ success: false, message: 'Offre déjà sauvegardée' });
    }

    const savedJob = new SavedJob({
      userId: req.params.userId,
      jobId: req.params.jobId
    });

    await savedJob.save();

    res.status(201).json({
      success: true,
      message: 'Offre sauvegardée',
      data: savedJob
    });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
});

// Remove saved job
router.delete('/users/:userId/saved/:jobId', auth, async (req, res) => {
  try {
    if (req.userData.userId !== req.params.userId) {
      return res.status(403).json({ success: false, message: 'Non autorisé' });
    }

    await SavedJob.findOneAndDelete({
      userId: req.params.userId,
      jobId: req.params.jobId
    });

    res.json({
      success: true,
      message: 'Offre retirée des favoris'
    });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
});

module.exports = router;

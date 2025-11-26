const express = require('express');
const router = express.Router();
const Job = require('../models/Job');
const User = require('../models/User');

// Get overview stats
router.get('/overview', async (req, res) => {
  try {
    const activeJobs = await Job.countDocuments({ status: 'active' });
    const companies = await User.countDocuments({ role: 'company' });
    const students = await User.countDocuments({ role: 'student' });

    res.json({
      success: true,
      data: {
        activeJobs,
        companies,
        students
      }
    });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
});

// Get domain stats
router.get('/domains', async (req, res) => {
  try {
    const stats = await Job.aggregate([
      { $match: { status: 'active' } },
      { $group: { _id: '$domain', count: { $sum: 1 } } },
      { $project: { domain: '$_id', count: 1, _id: 0 } }
    ]);

    res.json({
      success: true,
      data: stats
    });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
});

module.exports = router;

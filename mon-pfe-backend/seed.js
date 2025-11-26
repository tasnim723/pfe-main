const mongoose = require('mongoose');
const bcrypt = require('bcryptjs');
const User = require('./models/User');
const Job = require('./models/Job');
require('dotenv').config();

const seedData = async () => {
    try {
        await mongoose.connect(process.env.MONGODB_URI || 'mongodb://localhost:27017/mon-pfe');
        console.log('✅ Connected to MongoDB');

        // Clear existing data
        await User.deleteMany({});
        await Job.deleteMany({});
        console.log('🗑️ Cleared existing data');

        // Create Company
        const companyPassword = await bcrypt.hash('password123', 10);
        const company = await User.create({
            email: 'company@tech.com',
            password: companyPassword,
            firstName: 'Tech',
            lastName: 'Solutions',
            role: 'company',
            companyName: 'Tech Solutions Inc.',
            companyDescription: 'Leading tech company in Tunis',
            companyLocation: 'Lac 1, Tunis',
            phone: '71123456'
        });
        console.log('🏢 Created company:', company.email);

        // Create Student
        const studentPassword = await bcrypt.hash('password123', 10);
        const student = await User.create({
            email: 'student@esprit.tn',
            password: studentPassword,
            firstName: 'Ahmed',
            lastName: 'Ben Ali',
            role: 'student',
            university: 'ESPRIT',
            specialty: 'Génie Logiciel',
            year: 5,
            phone: '55123456'
        });
        console.log('👨‍🎓 Created student:', student.email);

        // Create Jobs
        const jobs = [
            {
                title: 'Développeur Full Stack JS',
                description: 'Nous cherchons un stagiaire PFE pour travailler sur une application React/Node.js.',
                companyId: company._id,
                domain: 'informatique',
                location: 'Tunis',
                skills: ['React', 'Node.js', 'MongoDB'],
                requirements: 'Bonnes connaissances en JS',
                status: 'active'
            },
            {
                title: 'Ingénieur DevOps',
                description: 'Stage PFE pour mettre en place une pipeline CI/CD.',
                companyId: company._id,
                domain: 'informatique',
                location: 'Remote',
                skills: ['Docker', 'Kubernetes', 'Jenkins'],
                requirements: 'Connaissance de Linux',
                status: 'active'
            },
            {
                title: 'Marketing Digital',
                description: 'Stage en marketing digital et gestion des réseaux sociaux.',
                companyId: company._id,
                domain: 'marketing',
                location: 'Sousse',
                skills: ['SEO', 'Social Media', 'Content Creation'],
                requirements: 'Créativité',
                status: 'active'
            }
        ];

        await Job.insertMany(jobs);
        console.log(`💼 Created ${jobs.length} jobs`);

        console.log('✅ Seeding completed successfully');
        process.exit(0);
    } catch (error) {
        console.error('❌ Seeding error:', error);
        process.exit(1);
    }
};

seedData();

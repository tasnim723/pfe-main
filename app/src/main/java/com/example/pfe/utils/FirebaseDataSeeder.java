package com.example.pfe.utils;

import android.util.Log;

import com.example.pfe.models.Company;
import com.example.pfe.models.Job;
import com.example.pfe.repository.FirebaseJobRepository;

import java.util.Arrays;

/**
 * Utility class to seed initial job data into Firebase Firestore
 */
public class FirebaseDataSeeder {

    private static final String TAG = "FirebaseDataSeeder";
    private FirebaseJobRepository repository;

    public FirebaseDataSeeder() {
        repository = new FirebaseJobRepository();
    }

    /**
     * Add the Eden Team job offer
     */
    public void seedEdenTeamJob(FirebaseJobRepository.SimpleCallback callback) {
        // Create company
        Company edenTeam = new Company();
        edenTeam.setName("Eden Team");
        edenTeam.setDescription("Filiale de WBConcept France");
        edenTeam.setLogo(""); // Add logo URL if available

        // Create job
        Job job = new Job();
        job.setTitle("Stage PFE - Développeur Full Stack");
        job.setCompany(edenTeam);
        job.setDomain("Informatique");
        job.setLocation("Tunis");
        job.setDuration(6);

        // Description
        String description = "Chez \"Eden Team\" filiale de WBConcept France, nous recherchons des « team players », " +
                "des personnes avec un esprit d'équipe très fort. Les personnalités atypiques, les candidats passionnés "
                +
                "et curieux nous intéressent !\n\n" +
                "Si tu souhaites vivre une aventure humaine passionnante, travailler avec des personnes talentueuses " +
                "et progresser tous les jours, viens nous voir :)\n\n" +
                "La motivation, l'autonomie, la curiosité et l'humour sont indispensables ! Pour offrir la meilleure " +
                "qualité de service, nous travaillons avec les meilleures techno et nous évoluons sans cesse.\n\n" +
                "Il n'y a pas de profil type chez \"Eden Team\", nous venons tous d'horizons différents et c'est ce qui "
                +
                "fait notre force !\n\n" +
                "Nous t'invitons à postuler si tu es motivé(e) et intéressé(e) par la mise en place de projets " +
                "informatique et par les Startups de manière générale.\n\n" +
                "Tu seras chargé de :\n" +
                "• Travailler sur des projets réels\n" +
                "• Participer activement aux opérations quotidiennes\n" +
                "• Concevoir, Développer, Tester, Déployer et Mettre en production des applications avancées\n" +
                "• Proposer des idées originales et les intégrer dans des projets réels\n" +
                "• Connaître toutes les techniques de Développement Avancées\n" +
                "• Connaître tous les secrets et astuces du Développement Spécifique";

        job.setDescription(description);

        // Requirements
        String requirements = "La motivation, l'autonomie, la curiosité et l'humour sont indispensables !\n\n" +
                "Technologies :\n" +
                "• Angular\n" +
                "• .Net\n" +
                "• Azure DevOps\n\n" +
                "Méthodologie :\n" +
                "• Agile\n\n" +
                "Date d'expiration : 25/12/2025";

        job.setRequirements(requirements);

        // Skills
        job.setSkills(Arrays.asList("Angular", ".Net", "Azure DevOps", "Agile", "Développement Full Stack"));

        // Status
        job.setStatus("active");

        // Add to Firestore
        repository.addJob(job, new FirebaseJobRepository.SimpleCallback() {
            @Override
            public void onSuccess() {
                Log.d(TAG, "Eden Team job added successfully");
                callback.onSuccess();
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Error adding Eden Team job: " + error);
                callback.onError(error);
            }
        });
    }

    /**
     * Add the TOP TECH TUNISIE Data Scientist / IA job offer
     */
    public void seedTopTechDataScientistJob(FirebaseJobRepository.SimpleCallback callback) {
        // Create company
        Company topTech = new Company();
        topTech.setName("TOP TECH TUNISIE");
        topTech.setDescription(
                "Société spécialisée dans les services informatiques, le développement de solutions digitales et l'accompagnement technologique des entreprises");
        topTech.setLogo("");

        // Create job
        Job job = new Job();
        job.setTitle("Stage – Data Scientist / Intelligence Artificielle");
        job.setCompany(topTech);
        job.setDomain("Informatique");
        job.setLocation("Télétravail");
        job.setDuration(6);

        // Description
        String description = "TOP TECH TUNISIE est une société spécialisée dans les services informatiques, le développement de solutions digitales et l'accompagnement technologique des entreprises.\n\n"
                +
                "Dans le cadre du renforcement de notre équipe Data & Innovation, nous recherchons un(e) Stagiaire – Data Scientist / Intelligence Artificielle\n\n"
                +
                "Missions principales :\n\n" +
                "Le/La stagiaire participera à différents projets Data & IA, notamment :\n\n" +
                "• Collecte, préparation et analyse des données\n" +
                "• Développement de modèles de Machine Learning / Deep Learning\n" +
                "• Mise en place d'algorithmes prédictifs ou de classification\n" +
                "• Participation au développement de solutions IA (NLP, Computer Vision, automatisation…)\n" +
                "• Tests, optimisation et validation des modèles développés\n\n" +
                "Postes vacants : 3 postes ouverts\n" +
                "Type d'emploi : Temps plein, Temps partiel, Freelance / Indépendant\n" +
                "Langue : Français";

        job.setDescription(description);

        // Requirements
        String requirements = "Connaissances requises :\n\n" +
                "• Connaissances en Python et bibliothèques Data/IA : Pandas, NumPy, Scikit-learn, TensorFlow ou PyTorch\n"
                +
                "• Compréhension du Machine Learning, Deep Learning, statistiques et traitement de données\n" +
                "• Connaissance des bases de données (SQL / NoSQL)\n" +
                "• Compréhension des concepts IA : NLP, vision par ordinateur, modèles LLM (un plus)\n" +
                "• Motivation, autonomie, sens d'analyse et volonté d'apprendre\n\n" +
                "Date d'expiration : 19/12/2025";

        job.setRequirements(requirements);

        // Skills
        job.setSkills(Arrays.asList(
                "Python",
                "Pandas",
                "NumPy",
                "Scikit-learn",
                "TensorFlow",
                "PyTorch",
                "Machine Learning",
                "Deep Learning",
                "SQL",
                "NoSQL",
                "NLP",
                "Computer Vision"));

        // Status
        job.setStatus("active");

        // Add to Firestore
        repository.addJob(job, new FirebaseJobRepository.SimpleCallback() {
            @Override
            public void onSuccess() {
                Log.d(TAG, "TOP TECH Data Scientist job added successfully");
                callback.onSuccess();
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Error adding TOP TECH job: " + error);
                callback.onError(error);
            }
        });
    }

    /**
     * Add the RIF Webdesigner job offer
     */
    public void seedRifWebdesignerJob(FirebaseJobRepository.SimpleCallback callback) {
        // Create company
        Company rif = new Company();
        rif.setName("RIF");
        rif.setDescription(
                "Entreprise digitale spécialisée dans la programmation informatique, le conseil et l'étude des systèmes informatiques, ainsi que dans la conception, le développement et la formation");
        rif.setLogo("");

        // Create job
        Job job = new Job();
        job.setTitle("Stage - Webdesigner");
        job.setCompany(rif);
        job.setDomain("Marketing");
        job.setLocation("Tunis, Tunisie");
        job.setDuration(6);

        // Description
        String description = "À propos de l'entreprise :\n\n" +
                "RIF est une entreprise digitale spécialisée dans la programmation informatique, le conseil et l'étude des systèmes informatiques, ainsi que dans la conception, le développement et la formation. RIF se distingue par son approche innovante et son esprit collaboratif. Nous recherchons un stagiaire motivé pour rejoindre notre équipe dynamique et contribuer au développement de projets créatifs.\n\n"
                +
                "Missions :\n\n" +
                "• Concevoir et décliner des maquettes innovantes et ergonomiques pour les projets web en collaboration avec l'équipe technique\n"
                +
                "• Participer à l'élaboration d'éléments graphiques adaptés aux besoins des clients\n" +
                "• Assurer la compatibilité visuelle des designs sur divers supports et appareils\n" +
                "• Contribuer à l'amélioration continue de l'interface utilisateur dans une logique de satisfaction client\n"
                +
                "• Travailler avec l'équipe pour respecter les délais et objectifs fixés sur les projets en cours\n\n" +
                "Avantages du stage :\n\n" +
                "• Encadrement par une équipe de développeurs expérimentés\n" +
                "• Possibilité de travailler sur des projets concrets et innovants\n" +
                "• Possibilité d'embauche à la fin du stage selon les performances\n" +
                "• Ambiance de travail bienveillante et dynamique";

        job.setDescription(description);

        // Requirements
        String requirements = "Profil recherché :\n\n" +
                "• Étudiant(e) en formation dans le domaine du design, multimédia, ou communication visuelle\n" +
                "• Maîtrise des outils de conception graphique (Adobe Creative Suite, Figma, Sketch, ou autres)\n" +
                "• Connaissance des principes de l'UI/UX design et sensibilité artistique\n" +
                "• Capacité à travailler en équipe, rigueur, créativité, et autonomie\n\n" +
                "Date d'expiration : 14/12/2025";

        job.setRequirements(requirements);

        // Skills
        job.setSkills(Arrays.asList(
                "Adobe Creative Suite",
                "Figma",
                "Sketch",
                "UI/UX Design",
                "Design graphique",
                "Maquettage web",
                "Responsive Design"));

        // Status
        job.setStatus("active");

        // Add to Firestore
        repository.addJob(job, new FirebaseJobRepository.SimpleCallback() {
            @Override
            public void onSuccess() {
                Log.d(TAG, "RIF Webdesigner job added successfully");
                callback.onSuccess();
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Error adding RIF job: " + error);
                callback.onError(error);
            }
        });
    }

    /**
     * Add the MedCity Connect Full Stack / IoT / IA job offer
     */
    public void seedMedCityFullStackJob(FirebaseJobRepository.SimpleCallback callback) {
        // Create company
        Company medCity = new Company();
        medCity.setName("MedCity Connect");
        medCity.setDescription("Startup tunisienne spécialisée dans la digitalisation du secteur médical");
        medCity.setLogo("");

        // Create job
        Job job = new Job();
        job.setTitle("Stage pré-embauche Développeur Full Stack / IoT / IA (PFE)");
        job.setCompany(medCity);
        job.setDomain("Informatique");
        job.setLocation("Pépinière des entreprises Innovation 3 Sfax, Tunisie");
        job.setDuration(6);

        // Description
        String description = "Vous souhaitez développer des solutions technologiques à fort impact dans le domaine de la santé ?\n\n"
                +
                "Rejoignez MedCity Connect, startup tunisienne spécialisée dans la digitalisation du secteur médical, pour participer au développement d'applications intelligentes et connectées.\n\n"
                +
                "Vos missions :\n\n" +
                "• Participer au développement d'applications mobile et web\n" +
                "• Intégrer des API et des modules d'intelligence artificielle (analyse de données, assistance au diagnostic, automatisation)\n"
                +
                "• Concevoir et tester des composants embarqués et IoT pour la traçabilité et la connectivité des dispositifs médicaux\n"
                +
                "• Contribuer à la maintenance, aux tests et à l'optimisation des performances\n" +
                "• Collaborer avec les équipes design et produit pour garantir une expérience fluide et performante\n" +
                "• DevOps";

        job.setDescription(description);

        // Requirements
        String requirements = "Profil recherché :\n\n" +
                "• Étudiant(e) en informatique ou génie logiciel\n" +
                "• Bonnes connaissances en GL, API REST\n" +
                "• Curiosité, autonomie et envie d'innover dans la e-santé\n\n" +
                "Date d'expiration : 07/12/2025";

        job.setRequirements(requirements);

        // Skills
        job.setSkills(Arrays.asList(
                "Développement Full Stack",
                "Mobile & Web",
                "API REST",
                "Intelligence Artificielle",
                "IoT",
                "DevOps",
                "Génie Logiciel",
                "E-santé"));

        // Status
        job.setStatus("active");

        // Add to Firestore
        repository.addJob(job, new FirebaseJobRepository.SimpleCallback() {
            @Override
            public void onSuccess() {
                Log.d(TAG, "MedCity Connect job added successfully");
                callback.onSuccess();
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Error adding MedCity job: " + error);
                callback.onError(error);
            }
        });
    }

    /**
     * Seed all initial jobs
     */
    public void seedAllJobs(FirebaseJobRepository.SimpleCallback callback) {
        // Add Eden Team job first
        seedEdenTeamJob(new FirebaseJobRepository.SimpleCallback() {
            @Override
            public void onSuccess() {
                Log.d(TAG, "Eden Team job added, now adding TOP TECH job...");
                // Then add TOP TECH job
                seedTopTechDataScientistJob(new FirebaseJobRepository.SimpleCallback() {
                    @Override
                    public void onSuccess() {
                        Log.d(TAG, "TOP TECH job added, now adding RIF job...");
                        // Then add RIF job
                        seedRifWebdesignerJob(new FirebaseJobRepository.SimpleCallback() {
                            @Override
                            public void onSuccess() {
                                Log.d(TAG, "RIF job added, now adding MedCity job...");
                                // Finally add MedCity job
                                seedMedCityFullStackJob(callback);
                            }

                            @Override
                            public void onError(String error) {
                                Log.e(TAG, "Error adding RIF job: " + error);
                                // Continue with MedCity job even if RIF failed
                                seedMedCityFullStackJob(callback);
                            }
                        });
                    }

                    @Override
                    public void onError(String error) {
                        Log.e(TAG, "Error adding TOP TECH job: " + error);
                        // Continue with RIF job even if TOP TECH failed
                        seedRifWebdesignerJob(new FirebaseJobRepository.SimpleCallback() {
                            @Override
                            public void onSuccess() {
                                seedMedCityFullStackJob(callback);
                            }

                            @Override
                            public void onError(String error2) {
                                seedMedCityFullStackJob(callback);
                            }
                        });
                    }
                });
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Error adding Eden Team job: " + error);
                // Continue with TOP TECH job even if Eden Team failed
                seedTopTechDataScientistJob(new FirebaseJobRepository.SimpleCallback() {
                    @Override
                    public void onSuccess() {
                        seedRifWebdesignerJob(new FirebaseJobRepository.SimpleCallback() {
                            @Override
                            public void onSuccess() {
                                seedMedCityFullStackJob(callback);
                            }

                            @Override
                            public void onError(String error2) {
                                seedMedCityFullStackJob(callback);
                            }
                        });
                    }

                    @Override
                    public void onError(String error2) {
                        seedRifWebdesignerJob(new FirebaseJobRepository.SimpleCallback() {
                            @Override
                            public void onSuccess() {
                                seedMedCityFullStackJob(callback);
                            }

                            @Override
                            public void onError(String error3) {
                                seedMedCityFullStackJob(callback);
                            }
                        });
                    }
                });
            }
        });
    }
}

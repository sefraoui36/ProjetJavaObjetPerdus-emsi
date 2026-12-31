# Objets perdus EMSI — module Gemini de Walid

## Lancer dans IntelliJ IDEA

1. Ouvrir pom.xml comme projet Maven et synchroniser les dépendances. Le projet de l’équipe cible Java 23. Utiliser un JDK 23 ou compatible.
2. Créer une configuration Application pour ma.emsi.objetsperdus.MainApp. Dans les variables d’environnement de cette configuration locale, ajouter GEMINI_API_KEY avec une clé créée dans [Google AI Studio](https://aistudio.google.com/apikey). Garder la configuration privée. Le modèle par défaut est gemini-3.1-flash-lite. GEMINI_MODEL permet de changer son nom.
3. Pour les opérations de stock, vérifier la connexion MySQL de DatabaseConfig et la table objet_trouve de l’équipe. La saisie manuelle reste disponible sans Gemini. L’enregistrement exige toujours une photo et la base.
4. Exécuter `mvn test`. Avec le JDK 17, utiliser `mvn "-Dmaven.compiler.source=17" "-Dmaven.compiler.target=17" test`. Le serveur HTTP des tests tourne sur la machine et ne consomme aucun quota.

## Démonstration en trois minutes

- Agent — choisir une photo JPEG ou PNG de moins de 8 Mo sans visage, document ni information personnelle. Cliquer sur le bouton d’envoi à Gemini. Corriger la couleur proposée et compléter le bac. Si AUTRES est proposé, préciser le nom. L’analyse complète uniquement les champs vides. Vider les anciennes valeurs avant d’analyser un autre objet.
- Étudiant — taper « J’ai perdu mes écouteurs blancs Apple à la cafétéria ». Cliquer sur Interpréter. Montrer la catégorie ECOUTEURS et les mots-clés modifiables. La ligne attendue dans les exemples est OBJ-0042. Le filtrage local ignore les accents.
- Réclamations — sélectionner une ligne et générer trois questions. La catégorie, la couleur, la marque et la description de la fiche correspondante sont envoyées. Sans fiche, seul le libellé de l’objet dans la réclamation est utilisé. Vérifier les questions avant de les poser. L’agent compare les réponses et décide de la remise.
- Relancer sans clé. Montrer que la photo reste jointe, que la recherche classique fonctionne et que les questions de secours restent accessibles.

## À expliquer au jury

« Les contrôleurs JavaFX déclenchent les appels en arrière-plan avec Task. Le service communique avec Gemini par HTTP et Jackson contrôle la structure JSON. La connexion est limitée à 5 secondes et la requête à 25 secondes. En cas d’échec, l’utilisateur garde sa saisie. L’IA propose des indices et l’agent valide la restitution. »

Les écrans Étudiant et Réclamations utilisent encore les listes de démonstration de l’équipe. Un dépôt MySQL ne s’y ajoute donc pas automatiquement. Les résultats du modèle peuvent varier. Les tests automatisés simulent Gemini et ne vérifient ni les droits de la clé ni MySQL.

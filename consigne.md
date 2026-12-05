L'application offre une interface simple qui permet de rechercher et afficher des professionnels en fonction de leurs type d'activité (médecin, coiffeur, plombier,...) et par région ou ville (Nouméa, Koumac,..).

La recherche affiche les résultats avec quelques informations pour chaque élément : Nom, prénom, numéro de téléphone et adresse mail...

En cliquant sur une icône de modification d'un élément, on peut accéder à une fiche plus détaillée (popup) ou on pourra modifier des informations et les enregistrer.

On peut aussi avoir un bouton ajouter qui permet de créer un professionnel en remplissant des champs : Nom, prénom.... et surtout type d'activité et la ville.

Je te laisse le choix de me proposer une interface graphique et de rajouter des informations que tu juges nécessaires. Tu peux t'inspirer de https://rendezvous.nc/ pour l'interface et le fonctionnement

J'aimerais que l'application soit développée avec les technologies Java, SpringBoot et Angular avec une base de données Postgres :

-Utiliser Intellij ultimate pour le développement des deux parties : Front et Back
- Utiliser Hibernate/JPA pour les entités avec les annotations et bien commenter chaque champ stp ( J'aimerais aussi que tu implémentes des champs de type Enum aussi, des dates et des relations avec d'autres tables). Chaque entité doit avoir les champs: date de création, date de mise à jour, l'utilisateur de création et l'utilisateur de mise à jour.
- Utiliser lombok pour générer les getters et setters
- Utiliser liquibase ou flyway pour générer les scripts de livraison de la base de données ( ça peut être fait en 2eme temps)
- Utiliser des DTO pour communiquer avec le Front ( que les informations nécessaires sont envoyées)
- Utiliser Maven pour le packaging -> Toute dépendance dans le POM doit être justifiée et utile
- Bien structurer ton code avec des packages et utiliser des noms de fonctions compréhensibles avec des commentaires pour compréhension.
- Le code doit être disponible sur Github

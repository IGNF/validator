# Principe de fonctionnement du validateur

## 1) Chargement du modèle de document

Le modèle de document (`DocumentModel`) est chargé à partir de son URL renseignée par l'option `--model=<DOCUMENT_MODEL_URL>`.

## 2) Préparation d'un dossier de validation

Le validateur prépare un répertoire de travail pour la validation où il écrira :

* Le rapport de validation (`validation/validation.jsonl`) avec une erreur au format JSON par ligne (voir [JSON Lines](http://jsonlines.org/))
* Les informations sur le document (`validation/document-info.json` : emprise, fichiers, statistiques des tables, métadonnées)
* Un répertoire contenant les fichiers normalisés (`validation/{DOCUMENT}/DATA`, avec l'option `--normalize`)

## 3) Énumération des fichiers avec des extensions supportées

Le validateur liste les fichiers (`DocumentFile`) ayant des extensions connues dans le document à valider (dossier `--input`).

## 4) Recherche des modèles de fichier correspondant aux fichiers

Le validateur recherche le modèle de fichier (`FileModel`) correspondant aux `DocumentFile` trouvés à l'étape précédente.

## 5) Validation des fichiers en fonction des modèles

Le validateur effectue une validation sur chaque `DocumentFile` ayant un `FileModel` associé.

Dans le cas des tables (`FileModel` de type `TableModel`), le validateur valide le contenu en fonction du `FeatureType` décrivant la table.

On soulignera que la validation des types d'attributs repose sur la possibilité de convertir une valeur dans le type décrit. Pour résumer : `false`, `f` et `0` sont des booléens, `tutu` n'est pas un booléen.

La complexité des géométries (nombre de sommets, de parties, d'anneaux et densité de points) est aussi contrôlée si des seuils sont fournis avec l'option `--complexity-tolerance`. Ce contrôle fait partie du cœur du validateur (`validator-core`, auparavant dans le plugin CNIG) : il s'applique à tous les modèles, avec ou sans plugin (voir [seuils de complexité géométrique](cli/document_validator.md#seuils-de-complexité-géométrique)).

## 6) Création d'une base de données de validation

Les tables sont chargées dans une base de validation pour les contrôles d'ensemble sur les données.

## 7) Validation des contraintes d'ensemble à l'aide de la base de validation

Les contraintes d'ensemble (unicité, référence,...) sont validées à l'aide de la base de validation.

## 8) Normalisation des données

Le validateur génère un dossier `validation/{DOCUMENT}/DATA` contenant "à plat" tous les fichiers validés et normalisés : les tables au format CSV (UTF-8, géométries en WKT, `CRS:84` par défaut ; plus de shapefile depuis la 4.6.4) et les fichiers PDF. Les fiches de métadonnées sont copiées dans `validation/{DOCUMENT}/METADATA`.

## Plugins

Les plugins exécutent des traitements métier à différentes étapes de la validation :

* avant la mise en correspondance des fichiers et du modèle (ex : ajout de contraintes métier au modèle) ;
* avant la validation (ex : détection de l'encodage des fichiers à partir des métadonnées) ;
* après la validation (ex : informations sur le document validé, contrôles supplémentaires).

Ils sont activés avec l'option `--plugins` (ex : `--plugins CNIG`) :

| Plugin | Usage                                                                                              |
| ------ | -------------------------------------------------------------------------------------------------- |
| `CNIG` | Standards CNIG (PLU, CC, SCoT, SUP...) du [Géoportail de l'Urbanisme](https://www.geoportail-urbanisme.gouv.fr), voir [plugin-cnig](plugin-cnig/idurba.md) |
| `DGPR` | Données des territoires à risque important d'inondation (TRI, standard COVADIS Directive Inondation) |
| `PCRS` | Plan Corps de Rue Simplifié (GML validé avec son schéma XSD)                                        |

# Validator

[![CI](https://github.com/IGNF/validator/actions/workflows/main.yml/badge.svg)](https://github.com/IGNF/validator/actions/workflows/main.yml)
[![License: CeCILL-B](https://img.shields.io/badge/License-CeCILL--B-blue.svg)](LICENSE)

## Description

> This program validates a dataset (a folder containing geodata files and other documents) according to a schema describing the folder structure and the feature catalog. It outputs a report containing validation errors and warnings, and normalized data ready for database integration.

> It has been originally developed for the [Géoportail de l'Urbanisme](https://www.geoportail-urbanisme.gouv.fr) to check urban planning documents against CNIG standards in order to produce a nationwide database.

Ce programme permet de valider et de normaliser les données présentes dans une arborescence de fichiers. Ces données peuvent être :

* Des tables, géographiques ou non, aux formats CSV, GML, GeoPackage, Shapefile (.dbf) ou MapInfo (.tab)
* Des fiches de métadonnées
* Des fichiers PDF
* Des dossiers (principalement pour contrôle de présence)

Le paramétrage s'effectue à l'aide de [fichiers JSON décrivant des arborescences de fichiers et des tables](validator-core/src/main/resources/schema/README.md).

## Cas d'usage

* [Géoportail de l'Urbanisme](https://www.geoportail-urbanisme.gouv.fr) : Validation des données en fonction des [standards CNIG PLU, POS, CC, PSMV, SUP et SCOT](https://www.geoportail-urbanisme.gouv.fr/standard/) en amont de l'aggrégation dans une base nationale.
* [Validateur](https://demo-validator.ign.fr/) : Validation en ligne de la conformité d'un jeu de données géographiques aux standards des plans de prévention des risques (PPR), de la DGPR et des territoires à risque important d'inondation (TRI, standard COVADIS du thème "Directive Inondation" version 2).

## Principe de fonctionnement

Le schéma suivant illustre le [Principe de fonctionnement du validateur](doc/principe.md) :

![Working principle](doc/img/principe.drawio.png)

## Principales fonctionnalités

* Validation d'une arborescence de fichiers en fonction d'un modèle de document.
* Validation des tables en fonction d'un modèle de table.
* Validation des fiches de métadonnées.
* Production d'un rapport d'erreur au format JSON.
* Production de données normalisées (pour agrégation et diffusion).
* Validation métier à l'aide de [plugins](doc/principe.md#plugins) (CNIG pour GpU, DGPR pour TRI,...) pour les contrôles qui sont pas formalisés dans le modèle de validation.

## Utilisation

Le validateur se présente sous la forme d'un exécutable java (`validator-cli.jar`) utilisable en ligne de commande. Il n'offre pas d'interface graphique car il a vocation à être utilisé pour la mise en œuvre de services web tel le [Géoportail de l'Urbanisme](https://www.geoportail-urbanisme.gouv.fr) offrant ces interfaces.

Les techniciens peuvent se référer à la documentation [utilisation du validateur en ligne de commande](doc/cli.md).

## Dépendances

Les exécutables systèmes ci-après sont requis pour l'exécution du programme :

* [java >= 21](https://docs.geotools.org/latest/userguide/build/install/jdk.html)
* [ogr2ogr >= v2.3.0](doc/dependencies/ogr2ogr.md) (>= v3.2 recommandé : le pilote d'entrée est alors imposé selon l'extension des fichiers) : Utilisé pour lire et convertir les données en entrée dans un format pivot avant validation (CSV)

Les dépendances java telle [GeoTools](doc/dependencies/geotools.md) sont décrites dans les fichiers [pom.xml](pom.xml) et intégrées dans l'exécutable JAVA.

## Documentation technique

Utiliser le validateur :

* [Utilisation en ligne de commande](doc/cli.md) (options, variables d'environnement, commandes)
* [Image Docker](doc/docker.md)
* [Principe de fonctionnement et plugins](doc/principe.md)
* [Liste des codes d'erreurs (JSON)](validator-core/src/main/resources/error-code.json) et [projections supportées (JSON)](validator-core/src/main/resources/projection.json)
* Problématiques particulières : [métadonnées (english)](doc/metadata.md), [encodage et caractères (english)](doc/characters.md), plugin CNIG : [champs IDURBA](doc/plugin-cnig/idurba.md) et [mots clés des métadonnées](doc/plugin-cnig/keywords.md)

Écrire un modèle de document :

* [Guide : écrire un modèle de document](doc/document_model.md)
* [Référence : modélisation des données et des erreurs](validator-core/src/main/resources/schema/README.md)
* [Exemples de modèles de document](validator-core/src/test/resources/config-json/README.md)

Développer :

* [Développement et build](doc/developpement.md)
* [Publication d'une version](doc/release.md)
* [Contribuer (formatage, CI)](CONTRIBUTING.md)


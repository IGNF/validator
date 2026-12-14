
## document_validator - validation d'un document

## Affichage de l'aide de la commande

Exécuter la commande suivante pour récupérer la liste des paramètres disponibles :

```bash
java -jar validator-cli.jar document_validator --help
```

## Options

La liste ci-dessous correspond à la sortie de `--help`, regroupée par usage. Les options sans valeur par défaut indiquée sont facultatives, sauf `--input`, `--srs` et `--model` (ou `--config` et `--version`, dépréciés).

### Entrée

| Option                         | Description                                                                                                  |
| ------------------------------ | ------------------------------------------------------------------------------------------------------------ |
| `-i`, `--input <DIR>`          | **Obligatoire.** Dossier contenant le document à valider.                                                    |
| `-m`, `--model <URL>`          | **Obligatoire.** URL du [modèle de document](../document_model.md) : `https://...` ou `file:///chemin/...` vers un `document.json` ou un `files.json` (un nom seul comme `cnig_PLU_2017` n'est pas accepté). |
| `-v`, `--version <NOM>`        | *[déprécié]* Nom du modèle de document (ex : `cnig_PLU_2013`). Utiliser `--model`.                           |
| `-c`, `--config <DIR>`         | *[déprécié]* Dossier contenant les modèles de document. Utiliser `--model`.                                  |
| `-p`, `--proxy <HOST:PORT>`    | Proxy réseau (ex : `proxy.ign.fr:3128`). Voir aussi les variables d'environnement de [cli.md](../cli.md).    |

### Sortie et rapport

| Option                                  | Description                                                                                                                                  |
| --------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------- |
| `-O`, `--output <DIR>`                  | Dossier de résultat de la validation. Par défaut : dossier `validation` à côté du dossier d'entrée. Il ne peut pas être dans le dossier d'entrée. |
| `--no-overwrite`                        | Arrête la validation si le dossier de sortie existe déjà et n'est pas vide. Sans cette option, le dossier de sortie est **vidé** avant la validation. |
| `--max-errors <N>`                      | Nombre maximum d'erreurs rapportées pour un même code. Un message `VALIDATOR_ERROR_LIMIT_REACHED` (INFO) signale chaque code dont la limite est atteinte. |
| `--error-config <FILE>`                 | Fichier `error-config.json` pour modifier les messages ou niveaux de certains codes d'erreur (la liste est exportée par la commande `error_config`). |
| `--normalize`                           | Produit les données normalisées (CSV) dans le dossier de sortie. Obligatoire pour obtenir `document-info.json`.                              |
| `--output-projection <CRS>`             | Projection des données normalisées. Par défaut `CRS:84`. `same-as-source` désactive la reprojection.                                         |
| `--report-format <FORMAT>`              | *[déprécié]* Seul `jsonl` est supporté.                                                                                                      |

### Contrôles

| Option                             | Description                                                                                                                       |
| ---------------------------------- | --------------------------------------------------------------------------------------------------------------------------------- |
| `-s`, `--srs <CRS>`                | **Obligatoire.** Système de projection des données (ex : `EPSG:2154`).                                                             |
| `-W`, `--encoding <CHARSET>`       | Encodage des données. Par défaut `UTF-8`, remplacé par celui de la fiche de métadonnées si elle en déclare un (voir [characters.md](../characters.md)). |
| `--data-extent <WKT>`              | Géométrie dans laquelle les données doivent se situer (même projection que les données).                                          |
| `--flat`                           | Ignore la hiérarchie de dossiers : les fichiers sont associés aux modèles par leur nom et non par leur chemin.                    |
| `--enable-conditions`              | Active les [conditions SQL](../document_model.md) des modèles de table. Désactivé par défaut (risque d'injection SQL : à réserver aux modèles de confiance). |
| `--plugins <LISTE>`                | Plugins chargés pour la validation, séparés par des virgules (ex : `CNIG`).                                                        |
| `--min-size-tolerance <SEUILS>`  | Seuils de taille minimale des géométries (micro-géométries), quel que soit le plugin (voir [plus bas](#seuils-de-taille-minimale-des-géométries)). |
| `--complexity-tolerance <SEUILS>`  | Seuils de détection des géométries complexes, quel que soit le plugin (voir [plus bas](#seuils-de-complexité-géométrique)). Ancien nom accepté : `--cnig-complexity-tolerance` *[déprécié]*. |

### Correction des chaînes de caractères

| Option                              | Description                                                                              |
| ----------------------------------- | ---------------------------------------------------------------------------------------- |
| `--string-fix-utf8`                 | Corrige le double encodage UTF-8 (cas d'un fichier déclaré à tort en LATIN1).             |
| `--string-simplify-common`          | Remplace des caractères Unicode par des équivalents mieux supportés par les polices.      |
| `--string-simplify-charset <CHARSET>` | Remplace des caractères Unicode par des équivalents du jeu de caractères (ex : `œ` devient `oe` en LATIN1). |
| `--string-escape-charset <CHARSET>` | Échappe en hexadécimal (`\uXXXX`) les caractères non supportés par le jeu de caractères.   |
| `--string-escape-controls`          | Échappe en hexadécimal (`\uXXXX`) les caractères de contrôle.                             |
| `--string-all <CHARSET>`            | Applique `--string-fix-utf8`, `--string-simplify-common` et `--string-simplify-charset` pour le jeu de caractères donné. |

### Plugin CNIG (`--plugins CNIG`)

| Option                                  | Description                                                                                         |
| --------------------------------------- | --------------------------------------------------------------------------------------------------- |
| `--cnig-document-emprise <GEOM>`        | Emprise attendue du document : chemin d'un fichier GeoJSON (extension `.json`) ou géométrie WKT, en EPSG:4326. |

### Plugin DGPR

| Option                       | Description                                                                                          |
| ---------------------------- | ---------------------------------------------------------------------------------------------------- |
| `--dgpr-tolerance <N>`       | Tolérance de comparaison des géométries, dans la projection d'entrée (ex : `1` pour 1 m en EPSG:2154). |
| `--dgpr-simplify <N>`        | Distance de simplification des géométries pour leur comparaison, dans la projection d'entrée.        |
| `--dgpr-skip-graph-topology` | Ignore le contrôle de topologie du graphe (partition des surfaces inondables, `DGPR_ISO_HT_*`).      |
| `--dgpr-skip-inclusion`      | Ignore le contrôle d'inclusion des surfaces inondables entre scénarios (`DGPR_INOND_INCLUSION_*`).   |
| `--dgpr-safe-simplify`       | *[déprécié]* Sans effet (la simplification préserve toujours la topologie).                          |

## Exemple d'utilisation avec les données PCRS

Pour valider le fichier "GeoVendee_LeTallud-StGemme.gml" dans le dossier "document-test" en fonction du modèle [CNIG_PCRS_v2.0](https://ignf.github.io/validator/validator-core/src/test/resources/config-json/CNIG_PCRS_v2.0/document.json), on appellera par exemple la commande suivante :

```bash
java -jar validator-cli.jar document_validator \
    --model https://ignf.github.io/validator/validator-core/src/test/resources/config-json/CNIG_PCRS_v2.0/document.json \
    --input document-test \
    --output validation \
    --srs EPSG:3947 \
    --normalize
```

Les fichiers produits seront les suivants :

| Fichier                                         | Description                                                                             |
| ----------------------------------------------- | --------------------------------------------------------------------------------------- |
| `./validation/`                                 | Le répertoire de résultat de la validation                                              |
| `./validation/validation.jsonl`                 | Le rapport de validation                                                                |
| `./validation/document-info.json`               | Les informations sur le documents validés (comptages, emprises,...)                     |
| `./validation/document_database.db`             | La base de données temporaire de validation (pour contrôle d'unicité, de référence,...), en SQLite, uniquement si `DB_URL` n'est pas défini (sinon : schéma PostgreSQL, voir [cli.md](../cli.md)) |
| `./validation/document-test/DATA/{NomType}.csv` | Les données normalisées pour une éventuelle livraison à un entrepot de diffusion (`--normalize`), avec les copies des autres fichiers (PDF...) |
| `./validation/document-test/METADATA/`          | Les copies des fiches de métadonnées (`--normalize`)                                    |
| `./validator-debug.log`                         | Les logs du validateur java, niveau debug (requêtes SQL incluses). Les chemins absolus du serveur y sont réduits à `.../nom-du-fichier` |

## Normalisation et conversion

Pendant la validation, la conversion des fichiers au format CSV est réalisée sous forme de fichiers "compagnons" avec des extensions dédiées (`.vrows` et `.vtabs`) dans le dossier à valider :

* Pour un fichier `./document-test/TRONCON_ROUTE.shp`, on notera la présence d'un fichier CSV `./document-test/TRONCON_ROUTE.vrows` contenant le résultat de la conversion du Shapefile en CSV.
* Pour un fichier GML `./document-test/GeoVendee_LeTallud-StGemme.gml` contenant plusieurs collections, on notera la présence d'un dossier `./document-test/GeoVendee_LeTallud-StGemme.vtabs` contenant le résultat de la conversion du GML en CSV.

Ces conversions sont réalisées à l'aide de [ogr2ogr de GDAL](../dependencies/ogr2ogr.md). Ces fichiers temporaires sont supprimés à la fin de la validation (et au début d'une nouvelle exécution). Le pilote GDAL est imposé selon l'extension du fichier : un fichier dont le contenu ne correspond pas à l'extension est rejeté.

## Seuils de complexité géométrique

L'option `complexity-tolerance` (ancien nom : `cnig-complexity-tolerance`, toujours accepté) active le contrôle de complexité des géométries, quel que soit le plugin (CNIG, DGPR, PCRS ou aucun). Sans cette option, le contrôle n'est pas réalisé. Elle attend deux groupes de 5 *seuils*, au format `"[[a,b,c,d,e], [a,b,c,d,e]]"` (une virgule **et une espace** entre les deux groupes) :

* *Nombre maximum de sommets*
* *Nombre maximum de parties*
* *Nombre maximum d'anneaux*
* *Densité maximale (nombre de sommets par mètre)*
* *Nombre de sommets d'une ligne ou d'un anneau à partir duquel sa densité est contrôlée*

Le premier groupe lève un avertissement (`ATTRIBUTE_GEOMETRY_COMPLEXITY_WARNING`), le second une erreur (`ATTRIBUTE_GEOMETRY_COMPLEXITY_ERROR`). Un nombre maximum (sommets, parties, anneaux) à `-1` est désactivé.

## Seuils de taille minimale des géométries

L'option `min-size-tolerance` active la détection des micro-géométries, quel que soit le plugin. Sans cette option, le contrôle n'est pas réalisé. Elle attend deux groupes de 3 *seuils*, au format `"[[a,b,c], [a,b,c]]"` (une virgule **et une espace** entre les deux groupes) :

* *Périmètre minimal d'un polygone (m)*
* *Longueur minimale d'un linéaire (m)*
* *Aire minimale d'un polygone (m²)*

Le premier groupe lève un avertissement (`ATTRIBUTE_GEOMETRY_MIN_SIZE_WARNING`), le second une erreur (`ATTRIBUTE_GEOMETRY_MIN_SIZE_ERROR`). Un seuil à `-1` est désactivé. Les mesures sont en mètres quelle que soit la projection des données. Chaque partie d'une géométrie multiple est contrôlée séparément, les points sont ignorés.

Les valeurs doivent être des nombres finis (`NaN` et `Infinity` sont refusés, ainsi que les groupes incomplets ou les valeurs vides) : une valeur invalide arrête la commande avec un message explicite. Il en est de même pour `complexity-tolerance`, dont les seuils de nombre de sommets, de parties, d'anneaux et de sommets par ligne doivent aussi être des entiers (dans l'intervalle d'un entier 32 bits).

Exemples : standard PPR `"[[-1,-1,-1], [1,1,25]]"`, Carto DI `"[[-1,5,100], [-1,1,25]]"`.

## Options par défaut d'un modèle

Un modèle (`files.json`) peut déclarer des valeurs par défaut pour certaines options, dans la propriété `defaultOptions`. Les valeurs sont écrites comme en ligne de commande :

```json
{
  "name": "cnig_PPR_v1.0_geopackage",
  "defaultOptions": {
    "complexity-tolerance": "[[50000, 500, 500, 0.1, 50000], [200000, 1000, 1000, 1, 50000]]",
    "min-size-tolerance": "[[-1, -1, -1], [1, 1, 25]]"
  },
  "files": []
}
```

* Une option donnée en ligne de commande est **prioritaire** : la valeur du modèle n'est utilisée que si l'option est absente.
* Options reconnues : `complexity-tolerance`, `min-size-tolerance`, `plugins`, `encoding`, `string-all`, `dgpr-tolerance`, `dgpr-simplify`, `dgpr-skip-inclusion` et `dgpr-skip-graph-topology` (les deux dernières valent `"true"` ou `"false"`). Une autre option est ignorée avec un avertissement dans les logs (un modèle peut être écrit pour un validateur plus récent).
* Les valeurs sont contrôlées comme sur la ligne de commande : une valeur invalide arrête la validation avec un message qui nomme l'option.
* Chaque option appliquée est indiquée dans le rapport (`VALIDATOR_INFO`, « Option par défaut du modèle : … »).
* `plugins` : noms séparés par des virgules (`"CNIG"`). `--plugins` en ligne de commande **remplace** la valeur du modèle ; `--plugins NONE` (insensible à la casse) désactive les plugins du modèle, `NONE` est refusé avec d'autres noms et dans un modèle. Un plugin inconnu dans le modèle arrête la validation. Le modèle est lu avant la mise en place des plugins.
* Un validateur plus ancien ignore la propriété (les propriétés inconnues d'un modèle sont ignorées) : le modèle reste utilisable, sans ces valeurs.

## Options du plugin CNIG

Les contrôles spécifiques aux plugins sont contrôlés par des paramètres en entrée de validation. Pour la ligne de commande `document_validator` le plugin CNIG utilise les paramètres suivants :
* Option `cnig-document-emprise` attend une *géométrie* au format WKT ou le chemin d'un fichier GeoJSON (extension `.json`), dans le système de projection EPSG:4326

```bash
java -jar validator-cli.jar document_validator \
    --model https://www.geoportail-urbanisme.gouv.fr/standard/cnig_PLU_2017.json \
    --input INSEE_PLU_DATE \
    --output validation \
    --srs EPSG:2154 \
    --normalize \
    --plugins "CNIG" \
    --complexity-tolerance "[[-1,500,500,0.1,50000], [200000,1000,1000,10,50000]]" \
    --cnig-document-emprise "POLYGON((1.186438253 47.90390196, 1.098884284 47.90390196, 1.098884284 47.83421197, 1.186438253 47.83421197, 1.186438253 47.90390196))"
```

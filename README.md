# Adkami Extension

Extension Aniyomi pour le site **hentai.adkami.com** - streaming de hentai en français.

## Informations

| Propriété | Valeur |
|-----------|--------|
| **Nom** | Adkami |
| **Langue** | Français (fr) |
| **Version** | 14.5 |
| **NSFW** | Oui |
| **Base URL** | https://hentai.adkami.com |

## Fonctionnalités

### Navigation
- **Browse (Populaire)** : Tri par popularité (`order=3`)
- **Latest (Récent)** : Tri alphabétique (`order=0`)
- **Recherche** : Par titre avec filtres avancés

### Filtres de recherche
- Genres (Action, Romance, Hentai, Vanilla, NTR, etc.)
- Note (1-10)
- Statut (En cours, Terminé, Abandonné)
- Ordre de tri (Alphabétique, Note, Popularité)
- Nombre d'épisodes (Peu, Normal, Beaucoup)
- Qualité (Non censuré, Blu-ray)

### Paramètres utilisateur
1. **Type de miniature**
   - Banner (grande image) - par défaut
   - Cover (petite image)

2. **Lecteur préféré**
   - Vidmoly (par défaut)
   - Voe
   - StreamTape
   - Dood
   - Sibnet
   - VK
   - Sendvid

### Episodes
- Support multi-saisons (S1, S2, etc.)
- Versions multiples par épisode :
  - VOSTFR (sous-titres français)
  - VOSTA (sous-titres anglais)
  - VF (version française)
- Format d'affichage : `S1 - Episode 001 vostfr`

## Architecture technique

### Décodage des URLs vidéo

Les URLs des lecteurs sont obfusquées sur le site avec le format :
```
https://www.youtube.com/embed/[base64_encodé]
```

L'algorithme de décodage :
1. Supprimer le préfixe YouTube
2. Décoder en Base64
3. Pour chaque octet : `(175 XOR octet) - clé[i]`
4. Clé rotative : `ETEfazefzeaZa13MnZEe`

### Extracteurs vidéo

L'extension utilise les extracteurs suivants :
- `VidMolyExtractor` - vidmoly.net
- `VoeExtractor` - voe.sx
- `StreamTapeExtractor` - streamtape.com
- `DoodExtractor` - dood.stream, vide0.net
- `SibnetExtractor` - sibnet.ru
- `VkExtractor` - vk.com
- `SendvidExtractor` - sendvid.com

### Structure des URLs

| Type | Format |
|------|--------|
| Liste anime | `/video?t=4&order=X&page=Y` |
| Détails anime | `/hentai/{id}` |
| Episode | `/hentai/{id}/{episode}/{season}/{lang}/{quality}/` |

## Dépendances

```groovy
dependencies {
    implementation(project(':lib:vidmoly-extractor'))
    implementation(project(':lib:voe-extractor'))
    implementation(project(':lib:streamtape-extractor'))
    implementation(project(':lib:dood-extractor'))
    implementation(project(':lib:sibnet-extractor'))
    implementation(project(':lib:vk-extractor'))
    implementation(project(':lib:sendvid-extractor'))
}
```

## Build

```bash
# Debug
./gradlew :src:fr:adkami:assembleDebug

# Release (avec signature)
./gradlew :src:fr:adkami:assembleRelease \
  -Pandroid.injected.signing.store.file=signingkey.jks \
  -Pandroid.injected.signing.store.password=PASSWORD \
  -Pandroid.injected.signing.key.alias=ALIAS \
  -Pandroid.injected.signing.key.password=PASSWORD
```

## Fichiers

```
src/fr/adkami/
├── AndroidManifest.xml
├── build.gradle
├── res/mipmap-*/ic_launcher.png
└── src/.../adkami/
    ├── Adkami.kt           # Source principale
    ├── AdkamiFilters.kt    # Filtres de recherche
    └── AdkamiUrlActivity.kt # Deep links
```

## Changelog

### v14.5
- Focus sur le contenu hentai uniquement
- Ajout du paramètre type de miniature
- Ajout du paramètre lecteur préféré
- Support multi-saisons et multi-langues
- Correction du décodage des URLs vidéo (XOR + clé)
- Ajout des extracteurs : Sibnet, VK, Sendvid

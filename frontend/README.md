# Frontend — Airport Management System

Application Angular 21 du projet. La documentation complète (lancement, fonctionnalités, API)
est dans le [README principal](../README.md).

## Commandes

| Commande | Rôle |
|---|---|
| `npm install` | Installer les dépendances (première fois) |
| `ng serve` | Serveur de développement sur http://localhost:4200 |
| `ng build` | Build de production dans `dist/frontend/browser` |
| `ng test --watch=false` | Tests unitaires (Vitest), une seule exécution |
| `npm run format:check` | Vérifier la mise en forme (Prettier) |
| `npm run format` | Corriger la mise en forme (Prettier) |

Le backend doit tourner sur http://localhost:8080 (voir `src/app/core/config/api.config.ts`).

## Organisation

```
src/
├── app/
│   ├── core/       services globaux, intercepteurs HTTP, mise en page (menu, barre du haut)
│   ├── shared/     composants réutilisables : page-header, state-message, skeleton,
│   │               icon, toast, confirm-dialog, departures-board ; pipe stars
│   └── features/   une page = un dossier, chargé à la demande (lazy loading)
│       ├── home/        tableau de bord
│       ├── not-found/   page 404
│       └── passengers/  module passagers : pages/, components/, services/, models/
├── styles.css      charte graphique (variables de couleurs, typographie, composants CSS)
└── index.html
public/             fichiers statiques copiés tels quels (favicon)
```

Angular n'a pas de dossier `/hooks` (notion React) : la logique partagée est dans des services
(`core/services`, `features/passengers/services`).

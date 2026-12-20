import { Component, input } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

export interface TabLink {
  label: string;
  /** Path relative to the parent route: 'portes', 'postes'... */
  path: string;
}

/**
 * Groups several pages of a module under one menu entry, with tabs:
 *
 *   { path: 'infrastructures', component: TabsLayout, data: { tabs: [...] }, children: [...] }
 *
 * The menu stays short; the tabs give access to the related lists.
 */
@Component({
  selector: 'app-tabs-layout',
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    <nav class="tabs" [attr.aria-label]="label()">
      @for (tab of tabs(); track tab.path) {
        <a
          class="tab"
          [routerLink]="tab.path"
          routerLinkActive="active"
          ariaCurrentWhenActive="page"
          >{{ tab.label }}</a
        >
      }
    </nav>
    <router-outlet />
  `,
  styles: `
    .tabs {
      display: flex;
      flex-wrap: wrap;
      gap: var(--space-1);
      margin-bottom: var(--space-4);
      border-bottom: 1px solid var(--line);
    }

    .tab {
      padding: var(--space-2) var(--space-3);
      border-bottom: 2px solid transparent;
      color: var(--ink-muted);
      font-size: var(--text-sm);
      font-weight: 500;
      text-decoration: none;
    }

    .tab:hover {
      color: var(--ink);
    }

    .tab.active {
      border-bottom-color: var(--sky-500);
      color: var(--ink);
    }
  `,
})
export class TabsLayout {
  readonly tabs = input.required<TabLink[]>();
  readonly label = input('Sous-sections');
}

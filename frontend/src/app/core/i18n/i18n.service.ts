import { DOCUMENT } from '@angular/common';
import { Injectable, computed, effect, inject, signal } from '@angular/core';

import { Lang, TRANSLATIONS } from './translations';

const STORAGE_KEY = 'dje_lang';

@Injectable({ providedIn: 'root' })
export class I18nService {
  private readonly document = inject(DOCUMENT);

  readonly lang = signal<Lang>(this.readInitialLang());
  readonly dir = computed<'ltr' | 'rtl'>(() => (this.lang() === 'ar' ? 'rtl' : 'ltr'));

  constructor() {
    effect(() => {
      const current = this.lang();
      const direction = this.dir();
      const root = this.document.documentElement;
      root.lang = current;
      root.dir = direction;
      try {
        localStorage.setItem(STORAGE_KEY, current);
      } catch {
        // Ignore storage errors in restricted environments.
      }
    });
  }

  setLang(lang: Lang): void {
    this.lang.set(lang);
  }

  t(key: string): string {
    const current = this.lang();
    return TRANSLATIONS[current]?.[key] ?? TRANSLATIONS.fr[key] ?? key;
  }

  private readInitialLang(): Lang {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      if (saved === 'fr' || saved === 'en' || saved === 'ar') {
        return saved;
      }
    } catch {
      // Ignore storage errors.
    }
    return 'fr';
  }
}

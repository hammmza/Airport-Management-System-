import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { I18nService } from '../../core/i18n/i18n.service';
import { PublicHome } from './home/public-home';

describe('DJE Public Airport Website', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PublicHome],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
  });

  it('defaults to French LTR and switches to Arabic RTL', () => {
    const i18n = TestBed.inject(I18nService);
    i18n.setLang('fr');
    TestBed.flushEffects();
    expect(i18n.dir()).toBe('ltr');
    expect(i18n.t('hero.title')).toContain('Djerba');

    i18n.setLang('ar');
    TestBed.flushEffects();
    expect(i18n.dir()).toBe('rtl');
    expect(document.documentElement.dir).toBe('rtl');

    // Restore French
    i18n.setLang('fr');
    TestBed.flushEffects();
  });

  it('renders DJE Airport hero headline without login', () => {
    const fixture = TestBed.createComponent(PublicHome);
    fixture.detectChanges();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('h1')?.textContent).toContain('Djerba');
  });
});
